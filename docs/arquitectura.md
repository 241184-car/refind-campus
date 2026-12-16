# Arquitectura y API

```mermaid
flowchart LR
    A["Navegador · Angular"] -->|"Inicio de sesión con PKCE"| K["Keycloak"]
    A -->|"HTTP /api · JWT cuando corresponde"| B["Spring Boot"]
    B -->|"Validación de emisor y claves públicas"| K
    B -->|"JPA / JDBC"| D["MariaDB"]
```

## Backend

- **Controllers** reciben las peticiones REST, validan los DTO de entrada donde se aplica `@Valid` y devuelven DTO de respuesta y estados HTTP.
- **Business** aplica las reglas de cada módulo y coordina el acceso a los repositorios. Los objetos perdidos también pueden dar lugar a notificaciones mediante el servicio de correo.
- **Repository** usa Spring Data JPA para persistir las entidades. Las implementaciones personalizadas de objetos, coincidencias, reclamaciones y usuarios usan JPA Criteria para construir filtros y, según la consulta, ordenar y contar registros.
- **DTO** separa los cuerpos de creación, actualización y operaciones específicas de los datos devueltos por la API.

## Frontend

- **Pages** son componentes asociados a rutas, por ejemplo las pantallas de objetos, reclamaciones y administración.
- **Facades** coordinan las operaciones y el estado de cada módulo para las páginas. Los **Services** usan `HttpClient` y los modelos TypeScript para comunicarse con la API.
- **Interceptors** gestionan el token Bearer, el indicador de carga y los errores HTTP. Los **Guards** condicionan la navegación a la sesión y, donde se requiere, al rol.

Angular inicia Keycloak con `check-sso` y PKCE `S256`. Spring Security valida el JWT y aplica los permisos de la API. El endpoint `GET /api/usuarios/me` permite consultar o crear el perfil local asociado al token. La configuración CORS admite `http://localhost:4200`.

## Módulos

| Módulo | Alcance en la línea base | Ruta API |
| --- | --- | --- |
| Objetos | Consulta pública, listado y detalle; formulario para registrar y editar con sesión | `/api/objetos` |
| Categorías | Lectura pública en la API y pantalla de administración protegida en Angular | `/api/categorias` |
| Coincidencias | Consulta de relaciones entre objetos perdidos y encontrados | `/api/coincidencias` |
| Reclamaciones | Listado y detalle, con operaciones de registro y resolución en la API | `/api/reclamaciones` |
| Usuarios | Perfil local asociado a Keycloak y administración de usuarios | `/api/usuarios` |

El guard de `perfil/:id` exige sesión, mientras que la página consulta `GET /api/usuarios/{id}`, que exige `ADMIN` en el backend. Por tanto, la navegación a esa ruta puede estar disponible para un usuario que reciba `403` al solicitar el perfil.

## OpenAPI y Swagger

Springdoc genera el contrato de la API a partir de los Controllers y DTO. `OpenApiConfig` define el título **ReFind Campus API** y la versión **1.0.0**. Una vez iniciado el backend, las rutas configuradas son:

| Recurso | Ruta local |
| --- | --- |
| Interfaz Swagger UI | `http://localhost:8080/docs` |
| Documento OpenAPI | `http://localhost:8080/api-docs` |

Por defecto, Spring Security exige autenticación para acceder a la documentación. Para una demostración local, habilita el acceso anónimo a las rutas de documentación en el proceso de Spring Boot. Por ejemplo, desde `backend/`, con las variables del datasource ya cargadas:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--refind.openapi.anonymous-access=true"
```

Con esa opción activa, abre `http://localhost:8080/docs`. Swagger muestra **Authorize** para pegar un token de acceso de Keycloak, sin escribir el prefijo `Bearer`. Para una demostración de solo lectura, ejecuta **GET /api/coincidencias**. Sin token debe devolver `401`; con un token vigente del realm de ReFind Campus debe devolver `200`. Las operaciones administrativas siguen exigiendo `ADMIN`, y los cambios de objetos siguen sujetos a las reglas de propiedad.

El contrato declara `bearerAuth` en las operaciones protegidas y deja como públicas las lecturas de categorías y objetos. Springdoc deriva los esquemas y los tipos de parámetros de los DTO y las firmas de los controladores. Para volver a la política predeterminada, reinicia el backend sin el argumento de acceso anónimo.
