# Configuración local del backend

Desde PowerShell, carga la URL JDBC y el usuario de MariaDB. Ingresa la contraseña en el cuadro de credenciales de PowerShell.

```powershell
$env:SPRING_DATASOURCE_URL = Read-Host 'URL JDBC de MariaDB'
$db = Get-Credential -Message 'Ingresa las credenciales de MariaDB'
if ($null -eq $db) { throw 'Configuración de MariaDB cancelada' }
$env:SPRING_DATASOURCE_USERNAME = $db.UserName
$env:SPRING_DATASOURCE_PASSWORD = $db.GetNetworkCredential().Password
Remove-Variable db
```

La URL JDBC tiene la forma `jdbc:mariadb://localhost:3306/nombre_base`. Usa la base de datos configurada en tu equipo y deja el usuario y la contraseña fuera de la URL. Las variables se heredan desde esta sesión de PowerShell y la contraseña se introduce sin mostrarla.

Con MariaDB disponible, ejecuta desde la raíz del proyecto:

```powershell
Set-Location .\backend
.\mvnw.cmd test
.\mvnw.cmd compile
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

## Remitente de notificaciones

Si configuraste SMTP y quieres enviar notificaciones, carga la dirección de remitente autorizada por tu servidor de correo en la misma sesión de PowerShell antes de arrancar el backend. PowerShell oculta la dirección mientras la escribes y la guarda en el entorno de esa sesión.

```powershell
$direccion = Read-Host 'Dirección de remitente SMTP' -AsSecureString
$env:MAIL_FROM_ADDRESS = [System.Net.NetworkCredential]::new('', $direccion).Password
Remove-Variable direccion
```

Si la variable está ausente o vacía, el backend sigue funcionando y omite el envío. Con SMTP configurado, registra una advertencia al intentar notificar. Para limpiar la variable, cierra la sesión o ejecuta `Remove-Item Env:MAIL_FROM_ADDRESS -ErrorAction SilentlyContinue`.
