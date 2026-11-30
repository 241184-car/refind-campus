# Base de datos - ReFind Campus

Scripts SQL para MySQL 8. Administrar la base de datos con DBeaver.

## Archivos

- `db.sql`: crea la base de datos `refind_campus` y las tablas
  `usuarios`, `categorias`, `objetos`, `coincidencias` y `reclamaciones`.
- `dbinit.sql`: inserta categorias iniciales y datos de prueba no sensibles.

## Como ejecutar los scripts desde DBeaver

1. Abra DBeaver y cree (o seleccione) una conexion a MySQL 8.
   - Host: localhost (o el host correspondiente).
   - Puerto: 3306.
   - Usuario: root (o un usuario con permisos de administracion).
   - Contrasena: la configurada en su instalacion de MySQL.
2. Asegurese de que el servidor MySQL este en ejecucion.
3. Para ejecutar `db.sql`:
   - En el navegador de bases de datos, haga clic derecho sobre la conexion
     y seleccione "SQL Editor" -> "Open SQL Script" (o use Ctrl+Alt+X).
   - Abra el archivo `db.sql`.
   - Presione Ctrl+Enter o el boton "Execute SQL Script" para ejecutarlo
     completo. El script crea la base de datos y las tablas.
4. Para ejecutar `dbinit.sql`:
   - Repita el paso anterior seleccionando `dbinit.sql`.
   - Ejecutelo completo para insertar las categorias iniciales y los datos
     de prueba.
5. Verifique el resultado:
   - En el navegador de bases de datos, expanda la conexion y luego
     `refind_campus` -> `Tables`.
   - Confirme que existen las 5 tablas y que los datos de prueba estan
     presentes (clic derecho sobre una tabla -> "View Data").

## Notas importantes

- Ejecute primero `db.sql` y luego `dbinit.sql`.
- No ejecute los scripts mas de una vez sin limpiar antes la base de datos,
  ya que pueden generar errores por claves duplicadas.
- Las contrasenas NO se almacenan en la base de datos: la autenticacion
  la gestiona Keycloak. La tabla `usuarios` solo guarda el `keycloak_id`.
- Los datos de prueba no contienen informacion sensible.
- El script no borra ni sobrescribe bases de datos existentes: usa
  `CREATE DATABASE IF NOT EXISTS`.

## Relaciones principales

- `objetos.categoria_id` -> `categorias.id`
- `objetos.usuario_id` -> `usuarios.id`
- `coincidencias.objeto_perdido_id` -> `objetos.id`
- `coincidencias.objeto_encontrado_id` -> `objetos.id`
- `reclamaciones.objeto_id` -> `objetos.id`
- `reclamaciones.usuario_id` -> `usuarios.id`
