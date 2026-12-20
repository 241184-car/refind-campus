# Despliegue en Azure (VM Ubuntu, sin Docker)

Un unico origen publico con HTTPS sirve el frontend Angular y hace de proxy inverso
mediante nginx instalado en la VM:

```
Internet -> :80  nginx  -> reto ACME (Let's Encrypt) y redireccion 301 a HTTPS
         -> :443 nginx
              ├── /            -> frontend Angular (/var/www/refind-campus, rutas SPA)
              ├── /api/        -> backend Spring Boot 127.0.0.1:8080
              ├── /api-docs    -> documentacion OpenAPI del backend
              ├── /docs        -> Swagger UI del backend (requiere JWT en produccion)
              └── /auth/       -> Keycloak 127.0.0.1:8180 (KC_HTTP_RELATIVE_PATH=/auth)
```

Servicios nativos administrados por systemd:

| Servicio | Unidad | Detalle |
| --- | --- | --- |
| MariaDB (paquete `mariadb-server`) | `mariadb.service` | Bases `refind_campus` (esquema `backend/dbscript/db.sql`) y `keycloak`; escucha solo en 127.0.0.1 |
| Keycloak 26.8.2 (`/opt/keycloak`) | `refind-keycloak.service` | JDK 21, `KC_DB=mariadb`, `KC_HOSTNAME=<url>/auth`, `KC_PROXY_HEADERS=xforwarded` |
| Backend Spring Boot (JAR) | `refind-backend.service` | Compilado con Maven + JDK 21; variables en `/etc/refind-campus/app.env` |
| nginx | `nginx.service` | Configuracion TLS en `deploy/azure/nginx.conf` |
| Frontend Angular | `/var/www/refind-campus` | Compilado con `npm run build -- --configuration production` |

Al ser un solo origen, el frontend usa `window.location.origin` (configuracion de
produccion de Angular) y no necesita CORS entre dominios.

HTTPS es necesario para el flujo de acceso: `keycloak-js` usa PKCE `S256`, que requiere
la Web Crypto API (`crypto.subtle`) y el navegador solo la expone en contextos seguros
(HTTPS o `localhost`). El script emite el certificado con Let's Encrypt mediante el reto
HTTP-01 (webroot `/var/www/letsencrypt`), instala el certificado en nginx y deja activa
la renovacion automatica (`certbot.timer` y hook de recarga de nginx).

El tema de acceso de Keycloak (`deploy/keycloak/themes/refind-campus`, basado en
`keycloak.v2`) agrega el enlace **«Volver al inicio»** en la pantalla de inicio de sesion
para regresar a la portada publica. El bootstrap copia el tema a
`/opt/keycloak/themes/refind-campus` y configura `loginTheme=refind-campus` en el realm.
El autorregistro publico esta habilitado (`registrationAllowed=true`) y el rol
`ESTUDIANTE` se agrega al rol compuesto `default-roles-refind-campus`, por lo que toda
cuenta nueva recibe ese rol al registrarse.

## Archivos

| Archivo | Uso |
| --- | --- |
| `vm-bootstrap.sh` | Instala JDK 21, Maven, Node.js 24, MariaDB, Keycloak, nginx y certbot; clona el repo; genera secretos; compila backend y frontend; emite/renueva el certificado TLS; crea los servicios, el realm y las cuentas de demostracion |
| `nginx.conf` | Configuracion final con HTTPS (443), redireccion desde HTTP (80) y reto ACME |
| `nginx-acme.conf` | Configuracion temporal solo HTTP usada mientras se emite el primer certificado |
| `nginx-http.conf` | Variante solo HTTP para despliegues sin dominio (por ejemplo `PUBLIC_BASE_URL=http://<ip>`); el acceso desde navegador con PKCE no funcionara sin HTTPS |
| `maven-settings.xml` | Mirror `https://maven-central.storage-download.googleapis.com/maven2/` para Maven Central |

## Requisitos en Azure

1. VM Ubuntu (24.04) con NSG que permita **TCP 80 y TCP 443** desde Internet. Los
   puertos 8080, 8180 y 3306 no se publican; la regla 8080 del NSG se puede eliminar.
2. Un nombre DNS que resuelva a la IP publica de la VM. Azure permite asignar una
   etiqueta DNS gratuita a la IP publica de la VM:
   `az network public-ip update --ids <id-ip-publica> --dns-name refind-campus`
   (queda `refind-campus.<region>.cloudapp.azure.com`).
3. Acceso como root a la VM (bloque *Ejecutar comando* de la VM en el portal o
   `az vm run-command invoke`).

## Ejecucion en la VM

Desde Azure Portal: VM -> **Ejecutar comando** -> *Run Shell Script*:

```bash
export PUBLIC_BASE_URL=https://refind-campus.chilecentral.cloudapp.azure.com
nohup bash -c 'curl -fsSL "https://raw.githubusercontent.com/241184-car/refind-campus/main/deploy/azure/vm-bootstrap.sh?v=$(date +%s)" -o /tmp/refind-bootstrap.sh && bash /tmp/refind-bootstrap.sh' > /var/log/refind-bootstrap.log 2>&1 < /dev/null &
```

Para seguir el avance: `tail -n 50 /var/log/refind-bootstrap.log`.

Tambien se puede ejecutar directamente como root dentro de la VM:

```bash
sudo PUBLIC_BASE_URL=https://refind-campus.chilecentral.cloudapp.azure.com bash /opt/refind-campus/deploy/azure/vm-bootstrap.sh
```

El script es idempotente: al repetirlo actualiza el codigo (`git reset --hard origin/main`),
recompila backend y frontend, reinicia los servicios, conserva los secretos y las bases de
datos, y actualiza en `/etc/refind-campus/app.env` las variables que dependen de la URL
publica (`PUBLIC_BASE_URL`, `JWT_ISSUER_URI`, `CORS_ALLOWED_ORIGINS`, `APP_BASE_URL`,
`KC_HOSTNAME`). Tambien actualiza las URI de redireccion del cliente `refind-frontend` en
Keycloak. Si el certificado aun no existe, emite uno nuevo con `certbot`; si existe,
comprueba la renovacion.

La primera vez que arranca Keycloak con una base vacia puede mostrar avisos
`Unknown column` durante la migracion de esquema; son parte de la creacion inicial y el
arranque termina correctamente.

## Verificacion

Con el DNS de la VM (`PUBLIC_BASE_URL=https://refind-campus.chilecentral.cloudapp.azure.com`):

```bash
curl -s -o /dev/null -w '%{http_code}\n' https://refind-campus.chilecentral.cloudapp.azure.com/api/categorias            # 200
curl -s -o /dev/null -w '%{http_code}\n' https://refind-campus.chilecentral.cloudapp.azure.com/                            # 200 (index.html)
curl -s -o /dev/null -w '%{http_code}\n' https://refind-campus.chilecentral.cloudapp.azure.com/auth/realms/refind-campus  # 200 (JSON del realm)
curl -s -o /dev/null -w '%{http_code} %{redirect_url}\n' http://refind-campus.chilecentral.cloudapp.azure.com/             # 301 -> https://...
```

Las credenciales de demostracion y la contrasena del administrador de Keycloak se
escriben en `/root/refind-campus-credentials.txt` dentro de la VM (permisos 600) y el
script las imprime al finalizar. No se guardan en el repositorio.

## Notas

- El certificado se emite para el nombre DNS indicado en `PUBLIC_BASE_URL`; para renovarlo
  o repetir el script con otro nombre, actualizar primero esa variable.
- Keycloak tiene `sslRequired=NONE` en el realm para permitir las llamadas internas por
  `http://127.0.0.1:8180` (backend y `kcadm`); el trafico publico siempre entra por nginx
  con TLS y `KC_PROXY_HEADERS=xforwarded`.
- `/docs` y `/api-docs` quedan protegidos por Spring Security en el perfil de produccion
  (HTTP 401 sin JWT), igual que en la configuracion local normal.
- Si la VM tiene menos de 3.5 GB de RAM, el script crea un archivo swap de 4 GB para
  compilar y ejecutar los servicios.
- En Azure Run Command el entorno puede llegar sin `HOME`; el script exporta
  `HOME=/root` y usa `git -c safe.directory=<repo>` porque el arbol queda propiedad del
  usuario `refind`.

## Despliegue continuo con TeamCity

El proyecto **ReFind Campus** en TeamCity Cloud (<https://refind-campus.teamcity.com/>)
incluye la configuracion **CD de frontend** (`ReFindCampus_CdDeFrontend`) con tres pasos:

1. `npm ci` en `frontend/` (Node.js, contenedor `node:lts`).
2. `npm run test` en `frontend/` (Node.js).
3. **SSH Exec** «Desplegar en Azure» (`ssh-exec-runner`) que se conecta a
   `%VM_USER%@%VM_HOST%` con la clave subida `carlos71332662.pem` y ejecuta:

   ```bash
   sudo PUBLIC_BASE_URL=https://refind-campus.chilecentral.cloudapp.azure.com bash /opt/refind-campus/deploy/azure/vm-bootstrap.sh
   ```

La clave publica correspondiente esta autorizada en `/home/azureuser/.ssh/authorized_keys`
de la VM; la privada solo existe en TeamCity. El disparador VCS observa la rama `main`
y encola la configuracion ante cambios en `frontend/**`, `backend/**` o `deploy/**`
(`triggerRules` con esas tres reglas, sin periodo de silencio). Cada ejecucion
recompila y reinicia los servicios de la VM con el script idempotente.

Ejecuciones verificadas el 20/12/2026:

- Build [#14](https://refind-campus.teamcity.com/build/34): ejecucion manual de
  verificacion sobre `dacd00f`; `Success`, con los cuatro servicios activos y la web
  publica mostrando `UNAMBA`.
- Build [#15](https://refind-campus.teamcity.com/build/35): disparado automaticamente
  por VCS tras el push de `9e94657`; `Success`, con la insignia
  «Despliegue continuo activo · TeamCity · 20/12/2026» visible en produccion.

La evidencia detallada y las capturas estan en
[`docs/evidencias.md`](../../docs/evidencias.md#despliegue-continuo-con-teamcity).
