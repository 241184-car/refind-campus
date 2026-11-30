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

En el perfil normal, estas rutas quedan bajo la regla general de autenticación de Spring Security. La configuración OpenAPI carece de un esquema Bearer, de modo que el acceso al JSON se comprueba suministrando un JWT mediante la cabecera `Authorization` de un cliente HTTP. Una petición sin token permite comprobar el rechazo esperado; con un token válido se puede contrastar el JSON generado con los Controllers.
