# Evidencias técnicas para la evaluación

Usar `149b0ed` como línea base. Para cada evidencia obtenida, anotar el commit, la fecha, el entorno, el comando o flujo ejecutado y el resultado. Cuando un resultado dependa de un servicio externo, adjuntar el enlace o indicar dónde se conserva. Usar datos de prueba y ocultar tokens, contraseñas y cuentas personales.

| Requisito del docente | Evidencia que se debe preparar | Estado |
| --- | --- | --- |
| Arquitectura de software | Diagrama de componentes, capas y módulos, con referencias al código | [Documentada](arquitectura.md) en esta fase |
| Cobertura superior al 80 % en backend y frontend | Informes de ambas aplicaciones para el mismo commit, con métrica, alcance y porcentaje de cada una | Pendiente |
| SonarQube y Quality Gate | Enlace o captura del análisis con commit, métricas evaluadas y resultado del Quality Gate | Pendiente |
| Rendimiento y estrés con k6 | Scripts, escenario de carga y escenario de estrés, umbrales y resultados con latencia, tasa de errores y carga alcanzada | Pendiente |
| CI/CD para backend y frontend | Configuración del pipeline y enlaces a ejecuciones que muestren pruebas, compilación y despliegue por componente | Pendiente |
| Backend y MariaDB en AWS o Azure | Evidencia del entorno, versión desplegada y una consulta de lectura de la API respaldada por MariaDB | Pendiente |
| Frontend desplegado | URL del frontend, versión publicada y comprobación de una vista pública y un flujo autenticado | Pendiente |
| Documentación y evidencias | README, [guía local](configuracion-local.md), arquitectura y comprobación del contrato OpenAPI | Contrato y consulta con JWT válido verificados en entorno local de pruebas |

## Validación de Swagger y OpenAPI

### Verificación del contrato con Bearer JWT

Con el perfil normal y el acceso anónimo a documentación habilitado para el proceso local, Swagger UI, su configuración y el JSON OpenAPI devolvieron HTTP `200`. El contrato contiene 20 rutas, 35 operaciones, 23 esquemas de DTO y el esquema `bearerAuth`.

En una instancia temporal de Keycloak, una cuenta sintética de estudiante obtuvo un JWT de acceso mediante Authorization Code con PKCE. `GET /api/coincidencias` devolvió `401` sin JWT y `200` con el JWT válido. Con ese mismo JWT, `GET /api/usuarios` devolvió `403`. Las consultas usaron `refind_campus_pruebas` y fueron de solo lectura.

### Línea base `149b0ed`

La validación original se hizo con Spring Boot y MariaDB disponibles.

| Comprobación | Resultado |
| --- | --- |
| Swagger UI con el perfil `test` | `GET /docs` redirigió a `/swagger-ui/index.html` y terminó con HTTP `200`. |
| OpenAPI JSON con el perfil `test` | `GET /api-docs` devolvió HTTP `200`. El contrato **ReFind Campus API 1.0.0** contiene **20 rutas, 35 operaciones y 23 esquemas**. |
| Correspondencia con los Controllers | Las **35 combinaciones de método y ruta** del contrato coinciden con las declaradas en los Controllers, sin faltantes ni adicionales. |
| Acceso con el perfil normal | `/docs`, `/api-docs` y `/api/usuarios/me` devolvieron HTTP `401` tanto sin token como con un token inválido. La consulta pública `GET /api/categorias` devolvió HTTP `200`. |
| Acceso con JWT válido | Pendiente. Keycloak no respondió en el puerto local `8180`, por lo que no se pudo obtener un token válido para la comprobación. |
| Esquema de seguridad | El JSON generado aún no declara un esquema Bearer. |

## Primera revisión de Desarrollo de Software II

Las rutas Java de esta sección son relativas a `backend/src/main/java/pe/edu/unamba/refindcampus/`.

| Criterio | Código que se puede mostrar | Evidencia |
| --- | --- | --- |
| Arquitectura backend · 3 puntos | [Controller](../backend/src/main/java/pe/edu/unamba/refindcampus/controller/ObjetoController.java), [Business](../backend/src/main/java/pe/edu/unamba/refindcampus/business/BusinessObjeto.java), [Repository](../backend/src/main/java/pe/edu/unamba/refindcampus/repository/RepositoryObjeto.java), [Data Access](../backend/src/main/java/pe/edu/unamba/refindcampus/repository/RepositoryObjetoImpl.java), [Entity](../backend/src/main/java/pe/edu/unamba/refindcampus/entity/EntityObjeto.java), [DTO](../backend/src/main/java/pe/edu/unamba/refindcampus/dto/response/ResponseObjeto.java) | `ObjetoController.getAll` recibe parámetros y mapea la respuesta. `BusinessObjeto.getAll` delega la consulta. `RepositoryObjeto` extiende el contrato personalizado y `RepositoryObjetoImpl` ejecuta Criteria. `EntityObjeto` mapea `objetos`. |
| Criteria API · 3 puntos | `RepositoryObjetoImpl.findAllByFilters` y `countByFilters` | `EntityManager` crea el `CriteriaBuilder`, `CriteriaQuery` define la consulta y `Root<EntityObjeto>` identifica la entidad. El listado y el conteo paginado se ejecutaron en MariaDB. |
| Predicados · 3 puntos | [`ObjetoFilterPredicateBuilder.build`](../backend/src/main/java/pe/edu/unamba/refindcampus/repository/criteria/ObjetoFilterPredicateBuilder.java) y [`ObjetoRepositoryIntegrationTest`](../backend/src/test/java/pe/edu/unamba/refindcampus/repository/ObjetoRepositoryIntegrationTest.java) | Los filtros independientes se unen con `AND`; el texto busca en título `OR` descripción. La prueba de integración verifica ambas ramas, la exclusión por categoría, comodines literales y el conteo de la página. |
| OpenAPI y Angular · 3 puntos | [`OpenApiConfig`](../backend/src/main/java/pe/edu/unamba/refindcampus/config/OpenApiConfig.java), `ObjetoController.getAll/search`, [`ObjetoService.getAll`](../frontend/src/app/services/objeto.service.ts), [`authInterceptor`](../frontend/src/app/interceptors/auth.interceptor.ts) | Swagger UI y JSON devolvieron 200 y el contrato enumera 20 rutas, 35 operaciones, los filtros y `bearerAuth`. Angular utiliza un cliente escrito a mano con `HttpClient` y modelos TypeScript. Se ejecutó el servicio real contra la API con transporte HTTP en Node y leyó un resultado de MariaDB. |
| Explicación de casos · 8 puntos | [`ObjetoList.cargar/buscar`](../frontend/src/app/page/objeto/objeto-list/objeto-list.ts), `ObjetoService.getAll` y las capas anteriores | Con una fila sintética existente, cada filtro independiente devolvió una fila. La combinación con texto solo en el título y luego solo en la descripción devolvió una fila en ambos casos. Un texto ausente devolvió un arreglo vacío. La consulta paginada devolvió un elemento y `totalElements: 1`. |

La consulta se construye en dos puntos del repositorio.

```java
CriteriaBuilder cb = entityManager.getCriteriaBuilder();
CriteriaQuery<EntityObjeto> contentQuery = cb.createQuery(EntityObjeto.class);
Root<EntityObjeto> contentRoot = contentQuery.from(EntityObjeto.class);
List<Predicate> predicates = ObjetoFilterPredicateBuilder.build(cb, contentRoot, categoriaId, tipo, estado, texto);
contentQuery.where(cb.and(predicates.toArray(Predicate[]::new)));
```

El predicado de texto contiene dos alternativas.

```java
predicates.add(cb.or(
        cb.like(cb.lower(root.<String>get("titulo")), patron, '!'),
        cb.like(cb.lower(root.<String>get("descripcion")), patron, '!')));
```

### Reproducción

- Desde `backend`, ejecutar `.\mvnw.cmd clean verify` para la suite y el JAR, o `.\mvnw.cmd "-Dtest=ObjetoRepositoryIntegrationTest" test` para ver las sentencias generadas en la integración con H2.
- Desde `frontend`, ejecutar `npm test -- --watch=false` y `npm run build`. La prueba de `ObjetoService` verifica los cuatro parámetros HTTP y el contrato de salida como arreglo.
- Arrancar con el perfil normal y la configuración de [desarrollo local](configuracion-local.md), seleccionar `refind_campus_pruebas` y habilitar la documentación únicamente en el proceso local. Desde `backend`, ejecutar `java -jar target/refindcampus-0.0.1-SNAPSHOT.jar --server.address=127.0.0.1 --refind.openapi.anonymous-access=true --spring.mail.host=`. Abrir `/docs` y comprobar el JSON en `/api-docs`. Estos comandos de PowerShell consultan la API sin escribir en MariaDB.

```powershell
$baseApi = 'http://localhost:8080'
$filas = Invoke-RestMethod "$baseApi/api/objetos"
$filas | Select-Object id, categoriaId, tipo, estado, titulo, descripcion
curl.exe "$baseApi/api/objetos?tipo=PERDIDO"
curl.exe "$baseApi/api/objetos?categoriaId=1"
curl.exe "$baseApi/api/objetos?estado=REGISTRADO"
curl.exe "$baseApi/api/objetos?categoriaId=1&tipo=PERDIDO&estado=REGISTRADO"
curl.exe -G "$baseApi/api/objetos" --data-urlencode 'categoriaId=1' --data-urlencode 'tipo=PERDIDO' --data-urlencode 'estado=REGISTRADO' --data-urlencode 'q=refind_no_existe_a6f9'
curl.exe "$baseApi/api/objetos/buscar?categoriaId=1&tipo=PERDIDO&estado=REGISTRADO&page=0&size=1"
curl.exe -s -o NUL -w '%{http_code}' "$baseApi/api/usuarios/me"
```

En `/objetos`, repetir los filtros y usar **Network** de las herramientas del navegador para mostrar la URL y el arreglo JSON. Elegir una palabra que solo aparezca en el título de un objeto sintético y después una que solo aparezca en su descripción. En MariaDB se puede contrastar la fila mediante `SELECT id, categoria_id, tipo, estado FROM refind_campus_pruebas.objetos;`.

La ejecución del 3 de diciembre de 2026 pasó **75 pruebas de backend y 64 de frontend**. Ambos builds terminaron correctamente. `/api/usuarios/me` y `/api/reclamaciones` devolvieron 401 sin token y con token inválido. La comprobación autenticada previa se recoge en la sección de Bearer JWT. En esta ejecución, el servicio Angular se verificó mediante HTTP desde Node. La captura del navegador queda para la exposición.
