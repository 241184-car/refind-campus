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
- **Facades** coordinan las operaciones y el estado de cada módulo para las páginas. Los **Services** de `src/app/services` delegan en el cliente generado desde el contrato OpenAPI (`src/app/api`, creado con `ng-openapi-gen`), que usa `HttpClient`, `Observable` y modelos TypeScript, y traducen los DTO al modelo de dominio de la aplicación.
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

Springdoc genera el contrato de la API a partir de los Controllers y DTO. `OpenApiConfig` define el título **ReFind Campus API**, la versión **1.0.0**, el esquema `bearerAuth` y el servidor relativo `/` (mismo origen del despliegue). Los controladores declaran `produces = MediaType.APPLICATION_JSON_VALUE` y un `operationId` único por operación, de modo que el contrato resultante es OpenAPI `3.1.0` con **19 rutas, 34 operaciones y 22 esquemas**. Una vez iniciado el backend, las rutas configuradas son:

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

### Consumo desde Angular

El contrato real exportado del despliegue se versiona en [`frontend/openapi/refind-campus.openapi.json`](../frontend/openapi/refind-campus.openapi.json). A partir de él, **`ng-openapi-gen`** genera el cliente Angular según [`frontend/ng-openapi-gen.json`](../frontend/ng-openapi-gen.json):

```powershell
Set-Location frontend
npm ci
npm run generate:api
```

La generación escribe `frontend/src/app/api`: **5 servicios inyectables** (`CategoriasService`, `ObjetosService`, `CoincidenciasService`, `ReclamacionesService` y `UsuariosService`), **22 modelos** y una función por operación que devuelve `Observable`. Los archivos generados se versionan, por lo que el pipeline de TeamCity solo ejecuta `npm ci` y `npm run test`.

`app.config.ts` registra la URL base del backend con `provideApiConfiguration(environment.urlBase)`. El cliente generado arma cada petición con `responseType: 'json'` y `accept: 'application/json'`, y `authInterceptor` adjunta el JWT en las rutas `/api/`. Los servicios de `frontend/src/app/services` envuelven al cliente generado y conservan las firmas, los filtros y el mapeo al modelo de dominio que usan las fachadas y páginas. Por ejemplo, `ObjetoService.getAll` delega en `ObjetosService.listarObjetos`:

```ts
getAll(filtros: ObjetoFiltros = {}): Observable<Objeto[]> {
  const texto = filtros.q?.trim();
  const params = {
    ...(filtros.categoriaId != null ? { categoriaId: filtros.categoriaId } : {}),
    ...(filtros.tipo ? { tipo: filtros.tipo } : {}),
    ...(filtros.estado ? { estado: filtros.estado } : {}),
    ...(texto ? { q: texto } : {})
  };
  return this.api.listarObjetos(params).pipe(map((items) => items.map(mapObjeto)));
}
```

Cuando cambian los controladores o los DTO, se exporta de nuevo el contrato a `frontend/openapi/refind-campus.openapi.json`, se ejecuta `npm run generate:api` y se corren `npm test -- --watch=false` y `npm run build` en `frontend/`. En producción, `/docs` y `/api-docs` devuelven `401` sin un JWT válido.
