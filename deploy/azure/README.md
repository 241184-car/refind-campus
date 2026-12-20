# Despliegue en Azure (VM Ubuntu, sin Docker)

Un unico origen publico (puerto 80) sirve el frontend Angular y hace de proxy inverso
mediante nginx instalado en la VM:

```
Internet -> :80 nginx
              ├── /            -> frontend Angular (/var/www/refind-campus, rutas SPA)
              ├── /api/        -> backend Spring Boot 127.0.0.1:8080
              ├── /docs        -> Swagger UI del backend
              └── /auth/       -> Keycloak 127.0.0.1:8180 (KC_HTTP_RELATIVE_PATH=/auth)
```

Servicios nativos administrados por systemd:

| Servicio | Unidad | Detalle |
| --- | --- | --- |
| MariaDB (paquete `mariadb-server`) | `mariadb.service` | Bases `refind_campus` (esquema `backend/dbscript/db.sql`) y `keycloak`; escucha solo en 127.0.0.1 |
| Keycloak 26.8.2 (`/opt/keycloak`) | `refind-keycloak.service` | JDK 21, `KC_DB=mariadb`, `KC_HOSTNAME=<url>/auth`, `KC_PROXY_HEADERS=xforwarded` |
| Backend Spring Boot (JAR) | `refind-backend.service` | Compilado con Maven + JDK 21; variables en `/etc/refind-campus/app.env` |
| nginx | `nginx.service` | Configuracion `deploy/azure/nginx.conf` |
| Frontend Angular | `/var/www/refind-campus` | Compilado con `npm run build -- --configuration production` |

Al ser un solo origen, el frontend usa `window.location.origin` (configuracion de
produccion de Angular) y no necesita CORS entre dominios.

## Archivos

| Archivo | Uso |
| --- | --- |
| `vm-bootstrap.sh` | Instala JDK 21, Maven, Node.js 24, MariaDB, Keycloak y nginx; clona el repo; genera secretos; compila backend y frontend; crea los servicios, el realm y las cuentas de demostracion |
| `nginx.conf` | Proxy inverso `/api`, `/api-docs`, `/docs`, `/auth` y fallback SPA |
| `maven-settings.xml` | Mirror `https://maven-central.storage-download.googleapis.com/maven2/` para Maven Central |

## Requisitos en Azure

1. VM Ubuntu (24.04) con NSG que permita **TCP 80** desde Internet. Los puertos 8080,
   8180 y 3306 no se publican; la regla 8080 del NSG se puede eliminar.
2. Acceso como root a la VM (bloque *Ejecutar comando* de la VM en el portal o
   `az vm run-command invoke`).
3. Opcional: etiqueta DNS en la IP publica de la VM para usar
   `http://<etiqueta>.chilecentral.cloudapp.azure.com` en lugar de la IP.

## Ejecucion en la VM

Desde Azure Portal: VM -> **Ejecutar comando** -> *Run Shell Script*:

```bash
curl -fsSL https://raw.githubusercontent.com/241184-car/refind-campus/main/deploy/azure/vm-bootstrap.sh -o /tmp/refind-bootstrap.sh
nohup bash /tmp/refind-bootstrap.sh > /var/log/refind-bootstrap.log 2>&1 < /dev/null &
```

Para seguir el avance: `tail -n 50 /var/log/refind-bootstrap.log`.

Tambien se puede ejecutar directamente como root dentro de la VM:

```bash
sudo PUBLIC_BASE_URL=http://68.211.178.1 bash /opt/refind-campus/deploy/azure/vm-bootstrap.sh
```

El script es idempotente: al repetirlo actualiza el codigo (`git reset --hard origin/main`),
recompila backend y frontend, reinicia los servicios y conserva `/etc/refind-campus/app.env`
(secretos) y las bases de datos.

## Verificacion

Con la IP publica o el DNS de la VM (`PUBLIC_BASE_URL`):

```bash
curl -s -o /dev/null -w '%{http_code}\n' http://IP_PUBLICA/api/categorias        # 200
curl -s -o /dev/null -w '%{http_code}\n' http://IP_PUBLICA/                      # 200 (index.html)
curl -s -o /dev/null -w '%{http_code}\n' http://IP_PUBLICA/auth/realms/refind-campus  # 200 (JSON del realm)
```

Las credenciales de demostracion y la contrasena del administrador de Keycloak se
escriben en `/root/refind-campus-credentials.txt` dentro de la VM (permisos 600) y el
script las imprime al finalizar.

## Notas

- El despliegue usa HTTP (puerto 80) porque la VM se publica por IP o por el DNS de
  Azure sin certificado propio. Para HTTPS: apuntar un dominio (o el DNS de Azure) a
  la VM, emitir certificado con Let's Encrypt (por ejemplo con certbot o Caddy) y
  actualizar `PUBLIC_BASE_URL` en `/etc/refind-campus/app.env`; luego repetir el script.
- Keycloak tiene `sslRequired=NONE` en el realm solo para permitir el acceso HTTP de
  demostracion.
- Si la VM tiene menos de 3.5 GB de RAM, el script crea un archivo swap de 4 GB para
  compilar y ejecutar los servicios.
