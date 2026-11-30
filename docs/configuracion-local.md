# Instalación y ejecución local

## Requisitos

- JDK 25 y Maven Wrapper del proyecto. En el primer uso, el wrapper necesita descargar Maven si la distribución aún no está en la caché.
- Node.js 24 para este entorno y npm. `package.json` declara npm 11.16.0.
- MariaDB accesible desde el backend y un servidor Keycloak. Los valores locales esperados son MariaDB en el puerto 3306 y Keycloak en `http://localhost:8180`.

## Preparar MariaDB y Keycloak

1. En una instancia local de MariaDB, ejecuta [el esquema SQL](../backend/dbscript/db.sql) desde un cliente SQL, por ejemplo DBeaver, con permisos para crear la base y las tablas. El script crea `refind_campus`. La aplicación requiere el esquema antes de arrancar porque JPA tiene desactivada la creación automática de tablas. El usuario del datasource debe tener permisos para leer y escribir en esa base.
2. En Keycloak, crea el realm `refind-campus` y el cliente OpenID Connect público `refind-frontend`. Habilita el flujo estándar, usa PKCE `S256` y registra `http://localhost:4200/*` como URI de redirección local y `http://localhost:4200` como origen web. La aplicación espera ese realm y ese cliente en su configuración actual. Para comprobar pantallas administrativas, asigna el rol de realm `ADMIN` a una cuenta de prueba.

El repositorio no incluye un export de Keycloak. `dbinit.sql` está excluido del repositorio y la instalación local parte del esquema versionado.

## Arrancar el backend

Desde PowerShell, carga la URL JDBC y el usuario de MariaDB. Ingresa la contraseña en el cuadro de credenciales de PowerShell.

```powershell
$env:SPRING_DATASOURCE_URL = Read-Host 'URL JDBC de MariaDB'
$db = Get-Credential -Message 'Ingresa las credenciales de MariaDB'
if ($null -eq $db) { throw 'Configuración de MariaDB cancelada' }
$env:SPRING_DATASOURCE_USERNAME = $db.UserName
$env:SPRING_DATASOURCE_PASSWORD = $db.GetNetworkCredential().Password
Remove-Variable db
```

Para el esquema del proyecto, la URL es `jdbc:mariadb://localhost:3306/refind_campus`. Si el servidor usa otro host o puerto, ajusta la URL. Deja el usuario y la contraseña fuera de ella. Las variables se heredan desde esta sesión de PowerShell y la contraseña se introduce sin mostrarla.

Con MariaDB disponible, ejecuta desde la raíz del proyecto:

```powershell
Set-Location .\backend
.\mvnw.cmd spring-boot:run
```

Si el wrapper devuelve `Cannot start maven from wrapper` y Maven 3.9.14 ya está en la caché local, puedes usar esa misma distribución directamente desde `backend`:

```powershell
$maven = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.14" -Filter mvn.cmd -Recurse |
    Select-Object -First 1 -ExpandProperty FullName
if (-not $maven) { throw 'Maven 3.9.14 no está en la caché del wrapper' }
$repo = "-Dmaven.repo.local=$env:USERPROFILE\.m2\repository"
& $maven $repo spring-boot:run
```

Al terminar, cierra la sesión de PowerShell o elimina las variables del entorno de esa sesión:

```powershell
Remove-Item Env:SPRING_DATASOURCE_URL, Env:SPRING_DATASOURCE_USERNAME, Env:SPRING_DATASOURCE_PASSWORD
```

## Arrancar el frontend

Abre otra terminal PowerShell desde la raíz del proyecto y ejecuta:

```powershell
Set-Location .\frontend
npm ci
npm start
```

Abre `http://localhost:4200`. La configuración de Angular apunta a la API en `http://localhost:8080`. Comprueba que una lectura pública de `http://localhost:8080/api/categorias` devuelve JSON y que la pantalla de objetos carga. Después inicia sesión con la cuenta de prueba y comprueba una pantalla protegida. Consulta las [rutas y restricciones de OpenAPI](arquitectura.md#openapi-y-swagger) para revisar el contrato.

## Pruebas y compilación

Ejecuta cada bloque desde el directorio correspondiente.

```powershell
# backend/
.\mvnw.cmd test
.\mvnw.cmd compile

# frontend/
npm test -- --watch=false
npm run test:coverage -- --watch=false
npm run build
```

## Remitente de notificaciones

Si configuraste SMTP y quieres enviar notificaciones, carga la dirección de remitente autorizada por tu servidor de correo en la misma sesión de PowerShell antes de arrancar el backend. PowerShell oculta la dirección mientras la escribes y la guarda en el entorno de esa sesión.

```powershell
$direccion = Read-Host 'Dirección de remitente SMTP' -AsSecureString
$env:MAIL_FROM_ADDRESS = [System.Net.NetworkCredential]::new('', $direccion).Password
Remove-Variable direccion
```

Si la variable está ausente o vacía, el backend sigue funcionando y omite el envío. Con SMTP configurado, registra una advertencia al intentar notificar. Para limpiar la variable, cierra la sesión o ejecuta `Remove-Item Env:MAIL_FROM_ADDRESS -ErrorAction SilentlyContinue`.
