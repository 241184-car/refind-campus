#!/usr/bin/env bash
# Despliegue nativo de ReFind Campus en una VM Ubuntu de Azure (sin Docker).
# Instala JDK 21, Maven, Node.js 24, MariaDB, Keycloak y nginx como servicios
# del sistema, compila backend y frontend desde el repositorio y crea el realm
# y las cuentas de demostracion. Ejecutar como root. Es idempotente.
#
# Uso:  bash vm-bootstrap.sh
#       PUBLIC_IP=20.0.0.1 bash vm-bootstrap.sh
#       PUBLIC_BASE_URL=https://mi-dns.chilecentral.cloudapp.azure.com bash vm-bootstrap.sh
# Con PUBLIC_BASE_URL https:// se emite y renueva el certificado con Let's Encrypt
# (HTTP-01 via webroot) y nginx sirve el sitio por TLS en el puerto 443.
set -euo pipefail
export HOME="${HOME:-/root}"
umask 027

NEW_PUBLIC_BASE_URL="${PUBLIC_BASE_URL:-}"
NEW_PUBLIC_BASE_URL="${NEW_PUBLIC_BASE_URL%/}"

REPO_URL="${REPO_URL:-https://github.com/241184-car/refind-campus.git}"
REPO_BRANCH="${REPO_BRANCH:-main}"
APP_DIR="${APP_DIR:-/opt/refind-campus}"
KEYCLOAK_VERSION="${KEYCLOAK_VERSION:-26.8.2}"
KEYCLOAK_DIR="${KEYCLOAK_DIR:-/opt/keycloak}"
WEB_DIR="${WEB_DIR:-/var/www/refind-campus}"
CONF_DIR="/etc/refind-campus"
ENV_FILE="$CONF_DIR/app.env"
CREDENTIALS_FILE="/root/refind-campus-credentials.txt"
REALM="refind-campus"
JAR_FILE="$APP_DIR/backend/target/refindcampus-0.0.1-SNAPSHOT.jar"

log() { echo "[$(date -u +%Y-%m-%dT%H:%M:%SZ)] $*"; }
die() { log "ERROR: $*"; exit 1; }

[ "$(id -u)" -eq 0 ] || die "Ejecutar como root (sudo)"

export DEBIAN_FRONTEND=noninteractive
log "Instalando dependencias base"
apt_update_install() {
  local attempt
  for attempt in 1 2 3 4 5; do
    if apt-get update -qq && apt-get install -y -qq --no-install-recommends "$@"; then
      return 0
    fi
    log "apt-get fallo (intento $attempt), reintentando"
    sleep 20
  done
  return 1
}
apt_update_install ca-certificates curl git openssl gnupg || die "No se pudieron instalar dependencias base"

# Memoria: swap de 4 GB si la VM tiene menos de 3.5 GB de RAM
TOTAL_MB=$(awk '/MemTotal/ {print int($2/1024)}' /proc/meminfo)
if [ "$TOTAL_MB" -lt 3500 ] && ! swapon --show | grep -q .; then
  log "RAM detectada: ${TOTAL_MB} MB. Creando archivo swap de 4 GB"
  fallocate -l 4G /swapfile 2>/dev/null || dd if=/dev/zero of=/swapfile bs=1M count=4096 status=none
  chmod 600 /swapfile
  mkswap /swapfile >/dev/null
  swapon /swapfile
  grep -q '^/swapfile ' /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi
if [ "$TOTAL_MB" -ge 3500 ]; then
  BACKEND_XMX="768m"
  KEYCLOAK_XMX="1024m"
else
  BACKEND_XMX="384m"
  KEYCLOAK_XMX="512m"
fi

log "Sincronizando repositorio en $APP_DIR"
# El arbol quedo propiedad del usuario refind en ejecuciones previas; git corre como root
GIT_SAFE=(-c "safe.directory=$APP_DIR")
SCRIPT_PATH="$(readlink -f "$0")"
SCRIPT_HASH_BEFORE="$(sha256sum "$SCRIPT_PATH" | awk '{print $1}')"
if [ -d "$APP_DIR/.git" ]; then
  git "${GIT_SAFE[@]}" -C "$APP_DIR" fetch origin "$REPO_BRANCH"
  git "${GIT_SAFE[@]}" -C "$APP_DIR" reset --hard "origin/$REPO_BRANCH"
else
  mkdir -p "$(dirname "$APP_DIR")"
  git clone --branch "$REPO_BRANCH" --single-branch "$REPO_URL" "$APP_DIR"
fi
SCRIPT_HASH_AFTER="$(sha256sum "$SCRIPT_PATH" | awk '{print $1}')"
if [ "$SCRIPT_HASH_BEFORE" != "$SCRIPT_HASH_AFTER" ] && [ "${REFIND_BOOTSTRAP_REEXEC:-0}" != "1" ]; then
  log "El script de despliegue se actualizo; reejecutando la version nueva"
  export REFIND_BOOTSTRAP_REEXEC=1
  exec bash "$SCRIPT_PATH"
fi

detect_public_ip() {
  local ip=""
  ip="$(curl -fsS --max-time 5 -H Metadata:true 'http://169.254.169.254/metadata/instance/network/interface/0/ipv4/ipAddress/0/publicIpAddress?api-version=2021-02-01&format=text' 2>/dev/null || true)"
  if [ -z "$ip" ] || echo "$ip" | grep -qi '<'; then
    ip="$(curl -fsS --max-time 5 https://api.ipify.org 2>/dev/null || true)"
  fi
  echo "$ip" | tr -d '\r\n'
}

if [ ! -f "$ENV_FILE" ]; then
  mkdir -p "$CONF_DIR"
  PUBLIC_IP="${PUBLIC_IP:-$(detect_public_ip)}"
  [ -n "$PUBLIC_IP" ] || die "No se pudo detectar la IP publica. Ejecutar con PUBLIC_IP=<ip>"
  PUBLIC_BASE_URL_VALUE="${NEW_PUBLIC_BASE_URL:-http://$PUBLIC_IP}"
  log "Generando $ENV_FILE (URL base $PUBLIC_BASE_URL_VALUE)"
  gen() { openssl rand -hex 24; }
  DB_PASS="$(gen)"
  KC_DB_PASS="$(gen)"
  KC_ADMIN_PASS="$(gen)"
  ADM_PASS="$(gen)"
  EST_PASS="$(gen)"
  cat > "$ENV_FILE" <<EOF
PUBLIC_BASE_URL=$PUBLIC_BASE_URL_VALUE
SPRING_DATASOURCE_URL=jdbc:mariadb://127.0.0.1:3306/refind_campus
SPRING_DATASOURCE_USERNAME=refind
SPRING_DATASOURCE_PASSWORD=$DB_PASS
JWT_ISSUER_URI=$PUBLIC_BASE_URL_VALUE/auth/realms/$REALM
JWT_JWK_SET_URI=http://127.0.0.1:8180/auth/realms/$REALM/protocol/openid-connect/certs
CORS_ALLOWED_ORIGINS=$PUBLIC_BASE_URL_VALUE
JPA_SHOW_SQL=false
APP_BASE_URL=$PUBLIC_BASE_URL_VALUE
MAIL_HOST=${MAIL_HOST:-}
MAIL_PORT=${MAIL_PORT:-587}
MAIL_USERNAME=${MAIL_USERNAME:-}
MAIL_PASSWORD=${MAIL_PASSWORD:-}
MAIL_FROM_ADDRESS=${MAIL_FROM_ADDRESS:-}
KC_DB=mariadb
KC_DB_URL=jdbc:mariadb://127.0.0.1:3306/keycloak
KC_DB_USERNAME=keycloak
KC_DB_PASSWORD=$KC_DB_PASS
KC_HTTP_ENABLED=true
KC_HTTP_PORT=8180
KC_HTTP_RELATIVE_PATH=/auth
KC_HOSTNAME=$PUBLIC_BASE_URL_VALUE/auth
KC_PROXY_HEADERS=xforwarded
KC_CACHE=local
KC_BOOTSTRAP_ADMIN_USERNAME=kcadmin
KC_BOOTSTRAP_ADMIN_PASSWORD=$KC_ADMIN_PASS
DEMO_ADMIN_PASSWORD=$ADM_PASS
DEMO_ESTUDIANTE_PASSWORD=$EST_PASS
EOF
  chmod 600 "$ENV_FILE"
fi
set -a
# shellcheck disable=SC1090
. "$ENV_FILE"
set +a
if [ -n "$NEW_PUBLIC_BASE_URL" ] && [ "$NEW_PUBLIC_BASE_URL" != "$PUBLIC_BASE_URL" ]; then
  log "Actualizando URL publica en $ENV_FILE: $PUBLIC_BASE_URL -> $NEW_PUBLIC_BASE_URL"
  sed -i -E \
    -e "s#^PUBLIC_BASE_URL=.*#PUBLIC_BASE_URL=$NEW_PUBLIC_BASE_URL#" \
    -e "s#^JWT_ISSUER_URI=.*#JWT_ISSUER_URI=$NEW_PUBLIC_BASE_URL/auth/realms/$REALM#" \
    -e "s#^CORS_ALLOWED_ORIGINS=.*#CORS_ALLOWED_ORIGINS=$NEW_PUBLIC_BASE_URL#" \
    -e "s#^APP_BASE_URL=.*#APP_BASE_URL=$NEW_PUBLIC_BASE_URL#" \
    -e "s#^KC_HOSTNAME=.*#KC_HOSTNAME=$NEW_PUBLIC_BASE_URL/auth#" \
    "$ENV_FILE"
  set -a
  # shellcheck disable=SC1090
  . "$ENV_FILE"
  set +a
fi
PUBLIC_HOST="$(echo "$PUBLIC_BASE_URL" | sed -E 's#^https?://([^/]+).*#\1#')"
PUBLIC_SCHEME="$(echo "$PUBLIC_BASE_URL" | sed -E 's#^(https?)://.*#\1#')"
PUBLIC_PORT=80
[ "$PUBLIC_SCHEME" = "https" ] && PUBLIC_PORT=443

log "Instalando JDK 21, Maven, MariaDB y nginx"
apt_update_install openjdk-21-jdk-headless maven mariadb-server nginx || die "No se instalaron JDK 21, Maven, MariaDB y nginx"
if [ "$PUBLIC_SCHEME" = "https" ]; then
  apt_update_install certbot || die "No se instalo certbot"
fi

if ! command -v node >/dev/null 2>&1 || [ "$(node -v | sed 's/^v//' | cut -d. -f1)" -lt 20 ]; then
  log "Instalando Node.js 24 (NodeSource)"
  curl -fsSL https://deb.nodesource.com/setup_24.x -o /tmp/nodesource_setup.sh
  bash /tmp/nodesource_setup.sh
  apt_update_install nodejs || die "No se instalo Node.js 24"
fi
log "Versiones: $(java -version 2>&1 | head -n1) | $(mvn -version 2>/dev/null | head -n1) | node $(node -v) | $(nginx -v 2>&1)"

USER_OK="$(id -u refind >/dev/null 2>&1 && echo yes || echo no)"
if [ "$USER_OK" = "no" ]; then
  useradd --system --create-home --shell /usr/sbin/nologin refind
fi

log "Configurando MariaDB"
systemctl enable --now mariadb
mariadb <<EOF
CREATE DATABASE IF NOT EXISTS \`refind_campus\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS \`keycloak\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'refind'@'localhost' IDENTIFIED BY '${SPRING_DATASOURCE_PASSWORD}';
CREATE USER IF NOT EXISTS 'refind'@'127.0.0.1' IDENTIFIED BY '${SPRING_DATASOURCE_PASSWORD}';
ALTER USER 'refind'@'localhost' IDENTIFIED BY '${SPRING_DATASOURCE_PASSWORD}';
ALTER USER 'refind'@'127.0.0.1' IDENTIFIED BY '${SPRING_DATASOURCE_PASSWORD}';
GRANT ALL PRIVILEGES ON \`refind_campus\`.* TO 'refind'@'localhost';
GRANT ALL PRIVILEGES ON \`refind_campus\`.* TO 'refind'@'127.0.0.1';
CREATE USER IF NOT EXISTS 'keycloak'@'localhost' IDENTIFIED BY '${KC_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'keycloak'@'127.0.0.1' IDENTIFIED BY '${KC_DB_PASSWORD}';
ALTER USER 'keycloak'@'localhost' IDENTIFIED BY '${KC_DB_PASSWORD}';
ALTER USER 'keycloak'@'127.0.0.1' IDENTIFIED BY '${KC_DB_PASSWORD}';
GRANT ALL PRIVILEGES ON \`keycloak\`.* TO 'keycloak'@'localhost';
GRANT ALL PRIVILEGES ON \`keycloak\`.* TO 'keycloak'@'127.0.0.1';
FLUSH PRIVILEGES;
EOF
TABLE_COUNT="$(mariadb -N -B -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='refind_campus';")"
if [ "${TABLE_COUNT:-0}" = "0" ]; then
  log "Importando esquema backend/dbscript/db.sql"
  mariadb < "$APP_DIR/backend/dbscript/db.sql"
fi
chown -R refind:refind "$APP_DIR"
chmod 600 "$ENV_FILE"

log "Compilando backend con Maven (JDK 21, mirror de Maven Central)"
(
  cd "$APP_DIR/backend"
  mvn -B -q -s "$APP_DIR/deploy/azure/maven-settings.xml" -Dmaven.test.skip=true clean package
)
[ -f "$JAR_FILE" ] || die "No se genero el JAR del backend en $JAR_FILE"

log "Compilando frontend Angular (puede tardar varios minutos)"
if [ "$TOTAL_MB" -lt 3500 ]; then
  export NODE_OPTIONS="--max-old-space-size=1024"
fi
(
  cd "$APP_DIR/frontend"
  npm ci --no-audit --no-fund
  npm run build -- --configuration production
)
rm -rf "$WEB_DIR"
mkdir -p "$WEB_DIR"
cp -r "$APP_DIR/frontend/dist/refind-campus-frontend/browser/." "$WEB_DIR/"

KEYCLOAK_VERSION_FILE="$KEYCLOAK_DIR/.refind-version"
if [ ! -x "$KEYCLOAK_DIR/bin/kc.sh" ] || [ "$(cat "$KEYCLOAK_VERSION_FILE" 2>/dev/null || true)" != "$KEYCLOAK_VERSION" ]; then
  log "Descargando Keycloak $KEYCLOAK_VERSION"
  KC_TGZ="/tmp/keycloak-${KEYCLOAK_VERSION}.tar.gz"
  curl -fsSL "https://github.com/keycloak/keycloak/releases/download/${KEYCLOAK_VERSION}/keycloak-${KEYCLOAK_VERSION}.tar.gz" -o "$KC_TGZ"
  rm -rf "$KEYCLOAK_DIR"
  mkdir -p "$KEYCLOAK_DIR"
  tar -xzf "$KC_TGZ" -C "$KEYCLOAK_DIR" --strip-components=1
  rm -f "$KC_TGZ"
  echo "$KEYCLOAK_VERSION" > "$KEYCLOAK_VERSION_FILE"
fi

log "Instalando tema de acceso de ReFind Campus"
THEME_DIR="$APP_DIR/deploy/keycloak/themes/refind-campus"
[ -f "$THEME_DIR/login/login.ftl" ] || die "No se encontro el tema de Keycloak en $THEME_DIR"
rm -rf "$KEYCLOAK_DIR/themes/refind-campus"
install -d -m 755 "$KEYCLOAK_DIR/themes/refind-campus"
cp -R "$THEME_DIR/." "$KEYCLOAK_DIR/themes/refind-campus/"

log "Configurando nginx"
SITE_AVAIL=/etc/nginx/sites-available/refind-campus
SITE_ENABLED=/etc/nginx/sites-enabled/refind-campus
install -d -m 755 /var/www/letsencrypt /var/www/letsencrypt/.well-known/acme-challenge
rm -f /etc/nginx/sites-enabled/default
if [ "$PUBLIC_SCHEME" = "https" ]; then
  case "$PUBLIC_HOST" in
    *[!0-9.]*) ;;
    *) die "HTTPS requiere un nombre DNS en PUBLIC_BASE_URL, no una IP: $PUBLIC_HOST" ;;
  esac
  CERT_DIR="/etc/letsencrypt/live/$PUBLIC_HOST"
  if [ ! -f "$CERT_DIR/fullchain.pem" ]; then
    log "Emitiendo certificado Let's Encrypt para $PUBLIC_HOST (HTTP-01 webroot)"
    sed "s#__PUBLIC_HOST__#$PUBLIC_HOST#g" "$APP_DIR/deploy/azure/nginx-acme.conf" > "$SITE_AVAIL"
    ln -sfn "$SITE_AVAIL" "$SITE_ENABLED"
    nginx -t
    systemctl enable nginx
    systemctl restart nginx
    CERTBOT_ARGS=(certonly --webroot -w /var/www/letsencrypt -d "$PUBLIC_HOST" --non-interactive --agree-tos --keep-until-expiring)
    if [ -n "${CERTBOT_EMAIL:-}" ]; then
      CERTBOT_ARGS+=(--email "$CERTBOT_EMAIL")
    else
      CERTBOT_ARGS+=(--register-unsafely-without-email)
    fi
    certbot "${CERTBOT_ARGS[@]}" || die "No se pudo emitir el certificado TLS para $PUBLIC_HOST"
  else
    log "Certificado TLS existente para $PUBLIC_HOST; comprobando renovacion"
    certbot certonly --webroot -w /var/www/letsencrypt -d "$PUBLIC_HOST" --non-interactive --agree-tos \
      --keep-until-expiring --register-unsafely-without-email >/dev/null 2>&1 || true
  fi
  [ -f "$CERT_DIR/fullchain.pem" ] || die "No se encontro el certificado TLS en $CERT_DIR"
  mkdir -p /etc/letsencrypt/renewal-hooks/deploy
  printf '#!/bin/sh\nsystemctl reload nginx\n' > /etc/letsencrypt/renewal-hooks/deploy/reload-nginx.sh
  chmod 755 /etc/letsencrypt/renewal-hooks/deploy/reload-nginx.sh
  systemctl enable --now certbot.timer >/dev/null 2>&1 || true
  sed -e "s#__PUBLIC_HOST__#$PUBLIC_HOST#g" \
      -e "s#__SSL_CERT__#$CERT_DIR/fullchain.pem#g" \
      -e "s#__SSL_KEY__#$CERT_DIR/privkey.pem#g" \
      "$APP_DIR/deploy/azure/nginx.conf" > "$SITE_AVAIL"
else
  install -m 644 "$APP_DIR/deploy/azure/nginx-http.conf" "$SITE_AVAIL"
fi
ln -sfn "$SITE_AVAIL" "$SITE_ENABLED"
nginx -t
systemctl enable nginx
systemctl restart nginx

log "Creando servicios systemd"
cat > /etc/systemd/system/refind-keycloak.service <<EOF
[Unit]
Description=ReFind Campus Keycloak
After=network-online.target mariadb.service
Wants=network-online.target

[Service]
Type=simple
User=refind
Group=refind
WorkingDirectory=$KEYCLOAK_DIR
EnvironmentFile=$ENV_FILE
Environment="JAVA_OPTS_APPEND=-Xms64m -Xmx${KEYCLOAK_XMX}"
ExecStart=$KEYCLOAK_DIR/bin/kc.sh start
Restart=always
RestartSec=15
TimeoutStartSec=300
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

cat > /etc/systemd/system/refind-backend.service <<EOF
[Unit]
Description=ReFind Campus Backend (Spring Boot)
After=network-online.target mariadb.service refind-keycloak.service
Wants=network-online.target

[Service]
Type=simple
User=refind
Group=refind
WorkingDirectory=$APP_DIR/backend
EnvironmentFile=$ENV_FILE
ExecStart=/usr/bin/java -Xms128m -Xmx${BACKEND_XMX} -jar $JAR_FILE
SuccessExitStatus=143
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

chown -R refind:refind "$APP_DIR" "$KEYCLOAK_DIR" "$WEB_DIR" "$CONF_DIR"
chmod 600 "$ENV_FILE"
# nginx (www-data) debe poder leer los archivos estaticos del frontend
chmod -R a+rX "$WEB_DIR"
systemctl daemon-reload
systemctl enable refind-keycloak refind-backend

wait_http() {
  local name="$1" url="$2" tries="${3:-120}"
  local i code
  for i in $(seq 1 "$tries"); do
    code="$(curl -s -o /dev/null -w '%{http_code}' --max-time 6 \
      --resolve "$PUBLIC_HOST:$PUBLIC_PORT:127.0.0.1" "$url" || true)"
    if [ "$code" = "200" ]; then
      log "$name listo ($url)"
      return 0
    fi
    sleep 5
  done
  return 1
}

log "Iniciando Keycloak"
systemctl restart refind-keycloak
if ! wait_http "Keycloak" "$PUBLIC_BASE_URL/auth/realms/master" 120; then
  journalctl -u refind-keycloak -n 80 --no-pager || true
  die "Keycloak no respondio"
fi

log "Iniciando backend"
systemctl restart refind-backend
if ! wait_http "Backend" "$PUBLIC_BASE_URL/api/categorias" 90; then
  journalctl -u refind-backend -n 80 --no-pager || true
  die "Backend no respondio"
fi

log "Configurando realm $REALM via kcadm"
KCADM=(/opt/keycloak/bin/kcadm.sh)
KC_CFG=/tmp/kcadm.config
"${KCADM[@]}" config credentials --config "$KC_CFG" --server "http://127.0.0.1:8180/auth" --realm master \
  --user "$KC_BOOTSTRAP_ADMIN_USERNAME" --password "$KC_BOOTSTRAP_ADMIN_PASSWORD" >/dev/null

if ! "${KCADM[@]}" get "realms/$REALM" --config "$KC_CFG" >/dev/null 2>&1; then
  "${KCADM[@]}" create realms --config "$KC_CFG" -s realm="$REALM" -s enabled=true -s "displayName=ReFind Campus" >/dev/null
fi
"${KCADM[@]}" update "realms/$REALM" --config "$KC_CFG" \
  -s sslRequired=NONE -s registrationAllowed=true -s loginWithEmailAllowed=true \
  -s duplicateEmailsAllowed=false -s resetPasswordAllowed=false \
  -s loginTheme=refind-campus >/dev/null

for role in ADMIN ESTUDIANTE; do
  if ! "${KCADM[@]}" get "roles/$role" -r "$REALM" --config "$KC_CFG" >/dev/null 2>&1; then
    "${KCADM[@]}" create roles -r "$REALM" --config "$KC_CFG" -s name="$role" >/dev/null
  fi
done
if ! "${KCADM[@]}" get "roles/default-roles-$REALM/composites" -r "$REALM" --config "$KC_CFG" --fields name 2>/dev/null | grep -q '"ESTUDIANTE"'; then
  "${KCADM[@]}" add-roles -r "$REALM" --config "$KC_CFG" --rname "default-roles-$REALM" --rolename ESTUDIANTE >/dev/null
fi

cat > /tmp/refind-client.json <<EOF
{
  "clientId": "refind-frontend",
  "name": "ReFind Campus Frontend",
  "enabled": true,
  "protocol": "openid-connect",
  "publicClient": true,
  "standardFlowEnabled": true,
  "implicitFlowEnabled": false,
  "directAccessGrantsEnabled": false,
  "serviceAccountsEnabled": false,
  "fullScopeAllowed": true,
  "redirectUris": ["${PUBLIC_BASE_URL}/*", "${PUBLIC_BASE_URL}"],
  "webOrigins": ["${PUBLIC_BASE_URL}"],
  "attributes": {
    "pkce.code.challenge.method": "S256",
    "post.logout.redirect.uris": "${PUBLIC_BASE_URL}/*##${PUBLIC_BASE_URL}"
  }
}
EOF
CLIENT_UUID="$("${KCADM[@]}" get clients -r "$REALM" --config "$KC_CFG" -q clientId=refind-frontend --fields id 2>/dev/null \
  | grep -oE '[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}' | head -n1 || true)"
if [ -z "$CLIENT_UUID" ]; then
  "${KCADM[@]}" create clients -r "$REALM" --config "$KC_CFG" -f /tmp/refind-client.json >/dev/null
  log "Cliente refind-frontend creado"
else
  "${KCADM[@]}" update "clients/$CLIENT_UUID" -r "$REALM" --config "$KC_CFG" -f /tmp/refind-client.json >/dev/null
  log "Cliente refind-frontend actualizado para $PUBLIC_BASE_URL"
fi
rm -f /tmp/refind-client.json

ensure_user() {
  local username="$1" email="$2" first="$3" last="$4" role="$5" password="$6"
  if ! "${KCADM[@]}" get users -r "$REALM" --config "$KC_CFG" -q "username=$username" --fields username | grep -q "\"$username\""; then
    "${KCADM[@]}" create users -r "$REALM" --config "$KC_CFG" \
      -s username="$username" -s email="$email" -s firstName="$first" -s lastName="$last" \
      -s enabled=true -s emailVerified=true >/dev/null
  fi
  "${KCADM[@]}" set-password -r "$REALM" --config "$KC_CFG" --username "$username" --new-password "$password" >/dev/null
  "${KCADM[@]}" add-roles -r "$REALM" --config "$KC_CFG" --uusername "$username" --rolename "$role" >/dev/null
}

ensure_user admin admin@refind.local Admin ReFind ADMIN "$DEMO_ADMIN_PASSWORD"
ensure_user estudiante estudiante@refind.local Estudiante Demo ESTUDIANTE "$DEMO_ESTUDIANTE_PASSWORD"
rm -f "$KC_CFG"

cat > "$CREDENTIALS_FILE" <<EOF
ReFind Campus - credenciales de demostracion
URL publica: ${PUBLIC_BASE_URL}
Swagger (requiere JWT): ${PUBLIC_BASE_URL}/docs
Keycloak (realm $REALM): ${PUBLIC_BASE_URL}/auth
Cuenta ADMIN: admin / ${DEMO_ADMIN_PASSWORD}
Cuenta ESTUDIANTE: estudiante / ${DEMO_ESTUDIANTE_PASSWORD}
Consola Keycloak (master): ${KC_BOOTSTRAP_ADMIN_USERNAME} / ${KC_BOOTSTRAP_ADMIN_PASSWORD}
Variables: ${ENV_FILE}
EOF
chmod 600 "$CREDENTIALS_FILE"

log "Despliegue completado"
systemctl is-active --quiet mariadb && echo "mariadb: activo"
systemctl is-active --quiet refind-keycloak && echo "keycloak: activo"
systemctl is-active --quiet refind-backend && echo "backend: activo"
systemctl is-active --quiet nginx && echo "nginx: activo"
cat "$CREDENTIALS_FILE"
