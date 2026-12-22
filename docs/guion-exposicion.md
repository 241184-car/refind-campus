# Guion de exposición y demostración

**Tercer Trabajo de Unidad · Desarrollo de Software II**

Duración sugerida: **10 a 12 minutos**. Cada bloque indica qué abrir, qué decir y qué demostrar. Las rutas son relativas a `refind-campus/`.

## Antes de empezar

- Abrir en el navegador la portada pública: <https://refind-campus.chilecentral.cloudapp.azure.com/>.
- Tener DBeaver conectado por túnel SSH a `refind_campus` (tabla `objetos`: 2 filas; `categorias`: 4 filas).
- Abrir el proyecto en el editor y dos terminales: una en `backend/` y otra en `frontend/`.
- Para la demo local de Swagger, desde `backend/` con las variables del datasource cargadas:
  `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--refind.openapi.anonymous-access=true"` y abrir `http://localhost:8080/docs`.
- En producción, `/docs` y `/api-docs` devuelven `401` sin JWT; esto es intencional. En Swagger usar **Authorize** con un token de acceso de Keycloak (sin escribir el prefijo `Bearer`).
- No mostrar contraseñas, tokens ni capturas de consola que los incluyan.

## 1. Arquitectura backend · 3 puntos · ~2 min

**Frase de entrada:** «La API sigue una separación en capas Controller → Business → Repository → JPA/MariaDB, con DTO de entrada y salida para no exponer las entidades.»

Archivos a abrir en este orden:

1. [`ObjetoController.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/controller/ObjetoController.java): `getAll(...)` recibe los filtros opcionales (`categoriaId`, `tipo`, `estado`, `q`), delega en `businessObjeto.getAll(...)` y convierte cada `EntityObjeto` a `ResponseObjeto`. `search(...)` hace lo mismo con paginación y devuelve `PageResponseObjeto`. El controlador declara `produces = MediaType.APPLICATION_JSON_VALUE`, `@Operation(operationId = "listarObjetos")` y `@ApiResponse(useReturnTypeSchema = true)`.
2. [`BusinessObjeto.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/business/BusinessObjeto.java): `getAll(...)` delega en `repositoryObjeto.findAllByFilters(..., Pageable.unpaged())` y `search(...)` delega con el `Pageable`. Aquí viven las reglas de negocio y de propiedad para crear, actualizar, aplicar patch o eliminar.
3. [`RepositoryObjeto.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/repository/RepositoryObjeto.java) y [`RepositoryObjetoImpl.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/repository/RepositoryObjetoImpl.java): el repositorio Spring Data extiende el contrato personalizado `ObjetoRepositoryCustom`; la implementación usa `EntityManager` y JPA Criteria.
4. [`EntityObjeto.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/entity/EntityObjeto.java): entidad JPA que mapea la tabla `objetos`.
5. [`ResponseObjeto.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/dto/response/ResponseObjeto.java): DTO que devuelve la API.

**Cierre:** cada capa tiene una responsabilidad; el controlador no contiene consultas, el repositorio no conoce HTTP y el DTO desacopla el contrato de la API del esquema de la base de datos. El mismo patrón se repite para categorías, coincidencias, reclamaciones y usuarios.

## 2. JPA Criteria API · 3 puntos · ~2 min

Abrir [`RepositoryObjetoImpl.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/repository/RepositoryObjetoImpl.java), método `findAllByFilters(...)`:

1. `entityManager.getCriteriaBuilder()` crea el `CriteriaBuilder`.
2. `cb.createQuery(EntityObjeto.class)` crea el `CriteriaQuery` tipado y `contentQuery.from(EntityObjeto.class)` define el `Root<EntityObjeto>`.
3. `ObjetoFilterPredicateBuilder.build(...)` devuelve la lista de `Predicate`.
4. `contentQuery.where(cb.and(predicates.toArray(Predicate[]::new)))` combina todos los filtros con `AND`.
5. `CriteriaQuerySupport.applySorting(...)` y `applyPagination(...)` resuelven orden y paginación.
6. El conteo total se obtiene solo cuando la consulta está paginada, reutilizando los mismos predicados mediante `CriteriaQuerySupport.countBy(...)`.

**Qué destacar:** los filtros son opcionales y dinámicos, el código es type-safe, no se concatena SQL (se evita inyección) y Hibernate genera la sentencia con parámetros enlazados. El mismo esquema está en `RepositoryCoincidenciaImpl`, `RepositoryReclamacionImpl` y `RepositoryUsuarioImpl`.

**Demostración opcional:** desde `backend/`, ejecutar `.\mvnw.cmd "-Dtest=ObjetoRepositoryIntegrationTest" test` para ver las sentencias generadas y las aserciones de integración con H2.

## 3. Predicados Criteria · 3 puntos · ~1.5 min

Abrir [`ObjetoFilterPredicateBuilder.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/helper/ObjetoFilterPredicateBuilder.java):

- Cada filtro independiente agrega un `cb.equal(root.get(...), valor)` solo si el parámetro no es nulo.
- El filtro de texto se omite si está vacío o en blanco; si viene, crea **un solo predicado** con `cb.or(...)`:
  - `cb.like(cb.lower(root.get("titulo")), patron, '!')`
  - `cb.like(cb.lower(root.get("descripcion")), patron, '!')`
- El patrón es `%texto%` normalizado a minúsculas; se escapan `!`, `%` y `_` para que los comodines escritos por el usuario se traten como literales.
- En el repositorio, la lista completa se une con `cb.and(...)`: `categoriaId AND tipo AND estado AND (título OR descripción)`.

**Decir:** «Los predicados se construyen una sola vez y se reutilizan para la consulta de contenido y para el conteo». Están probados en [`ObjetoRepositoryIntegrationTest`](../backend/src/test/java/pe/edu/unamba/refindcampus/repository/ObjetoRepositoryIntegrationTest.java): coincidencia solo por título, solo por descripción, exclusión por categoría, comodines literales y conteo de la página. Existen builders equivalentes en `helper/` para coincidencias, reclamaciones y usuarios.

## 4. OpenAPI para el consumo desde Angular · 3 puntos · ~2.5 min

1. Abrir [`OpenApiConfig.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/config/OpenApiConfig.java): título **ReFind Campus API**, versión `1.0.0`, seguridad `bearerAuth` (HTTP Bearer/JWT) y servidor relativo `/`.
2. Abrir un controlador, por ejemplo [`ObjetoController.java`](../backend/src/main/java/pe/edu/unamba/refindcampus/controller/ObjetoController.java): `produces = MediaType.APPLICATION_JSON_VALUE` y `@Operation(operationId = "...")` único en cada operación. Gracias a eso el contrato declara respuestas `application/json` y evita nombres autogenerados como `getAll_2`.
3. Abrir [`frontend/openapi/refind-campus.openapi.json`](../frontend/openapi/refind-campus.openapi.json) y mostrar: OpenAPI `3.1.0`, **19 rutas**, **34 operaciones**, **22 esquemas**, `bearerAuth` y servidor `/`.
4. En `frontend/`, mostrar [`ng-openapi-gen.json`](../frontend/ng-openapi-gen.json) y ejecutar:

   ```powershell
   npm run generate:api
   ```

   El comando regenera [`frontend/src/app/api`](../frontend/src/app/api): **5 servicios inyectables** (`CategoriasService`, `ObjetosService`, `CoincidenciasService`, `ReclamacionesService`, `UsuariosService`), **22 modelos** y una función por operación que devuelve `Observable` con `responseType: 'json'`. Los archivos generados quedan versionados para que el CI no dependa del generador.
5. Mostrar la integración:
   - [`frontend/src/app/api/services/objetos.service.ts`](../frontend/src/app/api/services/objetos.service.ts): `listarObjetos(params)` devuelve `Observable<Array<ResponseObjeto>>`.
   - [`frontend/src/app/app.config.ts`](../frontend/src/app/app.config.ts): `provideApiConfiguration(environment.urlBase)` registra la URL base.
   - [`frontend/src/app/services/objeto.service.ts`](../frontend/src/app/services/objeto.service.ts): el servicio de la aplicación delega en `ObjetosService`, conserva la firma `getAll(filtros)` que usan las fachadas y páginas, recorta `q` y mapea el DTO al modelo de dominio `Objeto`.
   - [`frontend/src/app/security/auth.interceptor.ts`](../frontend/src/app/security/auth.interceptor.ts): adjunta el JWT a las peticiones `/api/`.
6. **Demo en producción** (build #25, commit `4c03313`): mostrar la portada con los 2 objetos de MariaDB, iniciar sesión con `admin`, abrir **Usuarios** y señalar la tabla con los 4 perfiles cargados por el cliente generado y el interceptor JWT. En **Network** se observa `GET /api/usuarios` con `Authorization: Bearer …` y respuesta JSON.
7. Cierre de verificación: `npm test -- --watch=false` en `frontend/` ejecutó **40 archivos y 182 pruebas en verde**; `npm run build` terminó sin errores; `.\mvnw.cmd test` en `backend/` ejecutó **172 pruebas en verde**. El pipeline **CD de frontend** de TeamCity ([build #25](https://refind-campus.teamcity.com/build/47)) desplegó automáticamente al hacer push.

## 5. Explicación de casos y demo end-to-end · 8 puntos · ~3 min

**Guion de una consulta completa:** «En `/objetos` el usuario escribe o elige filtros; `ObjetoList` llama a `ObjetoService.getAll(filtros)`; este delega en `ObjetosService.listarObjetos(params)` del cliente generado, que envía `GET /api/objetos?...`. El controlador delega en `BusinessObjeto`, este en `RepositoryObjetoImpl`, que arma los predicados con `ObjetoFilterPredicateBuilder` y ejecuta la consulta Criteria sobre `EntityObjeto`. El resultado se mapea a `ResponseObjeto` y el servicio Angular lo traduce al modelo `Objeto` que pinta la tabla».

Casos verificados contra la API pública el **22 de diciembre de 2026** (también se pueden ejecutar en Swagger UI):

| Consulta | Resultado | Qué demuestra |
| --- | --- | --- |
| `GET /api/objetos` | 2 objetos | Listado público sin filtros. |
| `GET /api/objetos?tipo=ENCONTRADO` | id 1, `Celular Samsung azul` | Predicado `tipo = ENCONTRADO`. |
| `GET /api/objetos?tipo=PERDIDO` | id 2, `Mochila negra` | Predicado `tipo = PERDIDO`. |
| `GET /api/objetos?estado=REGISTRADO` | id 1 y id 2 | Predicado `estado`. |
| `GET /api/objetos?categoriaId=1` | id 1 | Predicado `categoriaId` (Electrónica). |
| `GET /api/objetos?categoriaId=3` | id 2 | Predicado `categoriaId` (Mochilas y bolsos). |
| `GET /api/objetos?q=Samsung` | id 1 | Texto encontrado **solo en el título**. |
| `GET /api/objetos?q=cuadernos` | id 2 | Texto encontrado **solo en la descripción** (rama `OR`). |
| `GET /api/objetos?q=inexistente` | `[]` | Texto ausente en ambas columnas. |
| `GET /api/objetos?categoriaId=1&tipo=ENCONTRADO&estado=REGISTRADO&q=Samsung` | id 1 | Todos los filtros combinados con `AND`. |
| `GET /api/objetos/buscar?tipo=PERDIDO&page=0&size=1` | `totalElements: 1`, `content`: id 2 | Paginación y conteo con los mismos predicados. |

**Demostración en la interfaz:** abrir `/objetos`, buscar `Samsung` y luego `cuadernos`, mostrar la tabla y la pestaña **Network** con `GET /api/objetos?q=Samsung` y `GET /api/objetos?q=cuadernos`. Contrastar con DBeaver (`SELECT id, titulo, descripcion, tipo, estado, categoria_id FROM objetos;`) para mostrar que los datos vienen de MariaDB.

**Cierre:** los requisitos de la rúbrica quedan evidenciados en [`docs/evidencias.md`](evidencias.md), la arquitectura y el contrato en [`docs/arquitectura.md`](arquitectura.md), y la verificación desplegada en <https://refind-campus.chilecentral.cloudapp.azure.com/>.

## Preguntas frecuentes

- **¿Por qué JPA Criteria y no JPQL con concatenación?** Los filtros son opcionales; Criteria permite componer predicados tipados, reutilizarlos en el conteo y evita concatenar SQL.
- **¿Por qué generar el cliente Angular?** El contrato OpenAPI es la fuente única de verdad: los parámetros, modelos y rutas quedan tipados y `npm run generate:api` reproduce el cliente. La capa `services/` envuelve al cliente para no romper fachadas, páginas ni pruebas.
- **¿Por qué `/api-docs` devuelve 401 en producción?** La documentación está protegida por Spring Security; en local se habilita con `--refind.openapi.anonymous-access=true` y en Swagger se usa **Authorize** con JWT. Las lecturas públicas (`/api/objetos`, `/api/categorias`) sí responden sin token.
- **¿Cómo se protege la escritura?** Keycloak emite el JWT (Authorization Code + PKCE), Spring Security valida el token y las reglas de rol/propiedad; Angular lo adjunta con `authInterceptor`.
- **¿Se usa Docker?** No. El despliegue es nativo en una VM de Azure con systemd (MariaDB, Keycloak, backend y nginx) y TLS de Let's Encrypt.
