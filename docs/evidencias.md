# Evidencias técnicas para la evaluación

Usar `149b0ed` como línea base. Para cada evidencia obtenida, anotar el commit, la fecha, el entorno, el comando o flujo ejecutado y el resultado. Cuando un resultado dependa de un servicio externo, adjuntar el enlace o indicar dónde se conserva. Usar datos de prueba y ocultar tokens, contraseñas y cuentas personales.

Guion sugerido para la exposición: [guion-exposicion.md](guion-exposicion.md).

| Requisito del docente | Evidencia que se debe preparar | Estado |
| --- | --- | --- |
| Arquitectura de software | Diagrama de componentes, capas y módulos, con referencias al código | [Documentada](arquitectura.md) en esta fase |
| Cobertura superior al 80 % en backend y frontend | Informes de ambas aplicaciones para el mismo commit, con métrica, alcance y porcentaje de cada una | [métricas locales superan 80 %](#cobertura-local); SonarQube: análisis listo (`sonar-project.properties` actualizado con exclusión `**/src/app/api/**`, ver cobertura) |
| SonarQube y Quality Gate | Enlace o captura del análisis con commit, métricas evaluadas y resultado del Quality Gate | Pendiente |
| Rendimiento y estrés con k6 | Scripts, escenario de carga y escenario de estrés, umbrales y resultados con latencia, tasa de errores y carga alcanzada | [k6 ejecutado (build #25, commit `4c03313`)](#k6-carga-y-estr%C3%A9s); scripts en `pruebas-carga/k6/`; latencia p95 ≤ 3 s (máx 849 ms en 220 VUs); 0 % errores HTTP; coberturas: humo 93 % / carga 175 VUs 90 % / estrés 89 % |
| CI/CD para backend y frontend | Configuración del pipeline y enlaces a ejecuciones que muestren pruebas, compilación y despliegue por componente | [CD de frontend con TeamCity verificado (build #25 sobre `4c03313`)](#despliegue-continuo-con-teamcity); Backend CD con 172 pruebas en verde (#15, id 37) |
| Backend y MariaDB en AWS o Azure | Evidencia del entorno, versión desplegada y una consulta de lectura de la API respaldada por MariaDB | [Documentada](#backend-y-mariadb-en-azure) |
| Frontend desplegado | URL del frontend, versión publicada y comprobación de una vista pública y un flujo autenticado | [Documentada](#frontend-desplegado-en-azure) |
| Documentación y evidencias | README, [guía local](configuracion-local.md), arquitectura y comprobación del contrato OpenAPI | Contrato OpenAPI 3.1 exportado de producción, cliente Angular generado con ng-openapi-gen y pruebas de ambos proyectos verificados |

## Validación de Swagger y OpenAPI

### Contrato OpenAPI actual y cliente Angular generado

El **21 de diciembre de 2026** se exportó el contrato real del despliegue (`GET https://refind-campus.chilecentral.cloudapp.azure.com/api-docs` con JWT de la cuenta `admin`, usando un cliente temporal de Keycloak eliminado al terminar) y se guardó en [`frontend/openapi/refind-campus.openapi.json`](../frontend/openapi/refind-campus.openapi.json).

| Comprobación | Resultado |
| --- | --- |
| Documento | OpenAPI `3.1.0`, **ReFind Campus API** `1.0.0`, servidor `/` (mismo origen del despliegue). |
| Rutas y operaciones | **19 rutas y 34 operaciones**; todas tienen `operationId` único (`listarCategorias`, `listarObjetos`, `buscarObjetos`, `crearObjeto`, etc.). |
| Esquemas | **22 esquemas** de DTO y paginación. |
| Seguridad | Esquema `bearerAuth` (`HTTP bearer`, JWT) referenciado por las operaciones protegidas. |
| Medios de respuesta | Las respuestas exitosas declaran `application/json`; los controladores usan `produces = MediaType.APPLICATION_JSON_VALUE`. |
| Acceso en producción | `GET /docs` y `GET /api-docs` sin JWT devuelven `401`. |
| API pública | `GET /api/categorias` devuelve `200` con las 4 categorías y `GET /api/objetos` devuelve `200` con los 2 objetos cargados en MariaDB. |

El cliente Angular se genera desde ese contrato con **`ng-openapi-gen`** (configuración en [`frontend/ng-openapi-gen.json`](../frontend/ng-openapi-gen.json), comando `npm run generate:api` desde `frontend/`). El código generado se versiona en [`frontend/src/app/api`](../frontend/src/app/api): **5 servicios inyectables** (`CategoriasService`, `ObjetosService`, `CoincidenciasService`, `ReclamacionesService`, `UsuariosService`), **22 modelos TypeScript** y una función por operación que devuelve `Observable` y envía `responseType: 'json'`.

`provideApiConfiguration(environment.urlBase)` registra la URL base en [`app.config.ts`](../frontend/src/app/app.config.ts). Los servicios de [`frontend/src/app/services`](../frontend/src/app/services) delegan en los servicios generados, mapean los DTO al modelo de dominio y conservan las firmas que usan las fachadas y páginas. [`authInterceptor`](../frontend/src/app/security/auth.interceptor.ts) sigue adjuntando el JWT a las peticiones `/api/`.

Verificación del **21 de diciembre de 2026** con Java 21, Node 24 y Angular 21: `.\mvnw.cmd test` en `backend/` ejecutó **172 pruebas** sin fallos; `npm test -- --watch=false` en `frontend/` ejecutó **182 pruebas en 40 archivos**, todas en verde, y `npm run build` generó el bundle de producción sin errores. Las pruebas de servicios verifican URL, método HTTP, query params (incluido `q` recortado), cuerpos y mapeo de respuesta.

### Línea base `149b0ed`

La validación original se hizo con Spring Boot y MariaDB disponibles y se conserva como referencia histórica.

| Comprobación | Resultado |
| --- | --- |
| Swagger UI con el perfil `test` | `GET /docs` redirigió a `/swagger-ui/index.html` y terminó con HTTP `200`. |
| OpenAPI JSON con el perfil `test` | `GET /api-docs` devolvió HTTP `200`. El contrato **ReFind Campus API 1.0.0** contiene **20 rutas, 35 operaciones y 23 esquemas**. |
| Correspondencia con los Controllers | Las **35 combinaciones de método y ruta** del contrato coinciden con las declaradas en los Controllers, sin faltantes ni adicionales. |
| Acceso con el perfil normal | `/docs`, `/api-docs` y `/api/usuarios/me` devolvieron HTTP `401` tanto sin token como con un token inválido. La consulta pública `GET /api/categorias` devolvió HTTP `200`. |
| Esquema de seguridad | En la línea base el JSON generado aún no declaraba un esquema Bearer; la versión actual sí lo declara (`bearerAuth`). |

## Primera revisión de Desarrollo de Software II

Las rutas Java de esta sección son relativas a `backend/src/main/java/pe/edu/unamba/refindcampus/`.

| Criterio | Código que se puede mostrar | Evidencia |
| --- | --- | --- |
| Arquitectura backend · 3 puntos | [Controller](../backend/src/main/java/pe/edu/unamba/refindcampus/controller/ObjetoController.java), [Business](../backend/src/main/java/pe/edu/unamba/refindcampus/business/BusinessObjeto.java), [Repository](../backend/src/main/java/pe/edu/unamba/refindcampus/repository/RepositoryObjeto.java), [Data Access](../backend/src/main/java/pe/edu/unamba/refindcampus/repository/RepositoryObjetoImpl.java), [Entity](../backend/src/main/java/pe/edu/unamba/refindcampus/entity/EntityObjeto.java), [DTO](../backend/src/main/java/pe/edu/unamba/refindcampus/dto/response/ResponseObjeto.java) | `ObjetoController.getAll` recibe parámetros y mapea la respuesta. `BusinessObjeto.getAll` delega la consulta. `RepositoryObjeto` extiende el contrato personalizado y `RepositoryObjetoImpl` ejecuta Criteria. `EntityObjeto` mapea `objetos`. |
| Criteria API · 3 puntos | `RepositoryObjetoImpl.findAllByFilters` y `countByFilters` | `EntityManager` crea el `CriteriaBuilder`, `CriteriaQuery` define la consulta y `Root<EntityObjeto>` identifica la entidad. El listado y el conteo paginado se ejecutaron en MariaDB. |
| Predicados · 3 puntos | [`ObjetoFilterPredicateBuilder.build`](../backend/src/main/java/pe/edu/unamba/refindcampus/helper/ObjetoFilterPredicateBuilder.java) y [`ObjetoRepositoryIntegrationTest`](../backend/src/test/java/pe/edu/unamba/refindcampus/repository/ObjetoRepositoryIntegrationTest.java) | Los filtros independientes se unen con `AND`; el texto busca en título `OR` descripción. La prueba de integración verifica ambas ramas, la exclusión por categoría, comodines literales y el conteo de la página. Los mismos predicate builders existen en `helper/` para coincidencias, reclamaciones y usuarios. |
| OpenAPI y Angular · 3 puntos | [`OpenApiConfig`](../backend/src/main/java/pe/edu/unamba/refindcampus/config/OpenApiConfig.java), [`ObjetoController`](../backend/src/main/java/pe/edu/unamba/refindcampus/controller/ObjetoController.java), [`refind-campus.openapi.json`](../frontend/openapi/refind-campus.openapi.json), [`ng-openapi-gen.json`](../frontend/ng-openapi-gen.json), [`ObjetosService`](../frontend/src/app/api/services/objetos.service.ts), [`ObjetoService.getAll`](../frontend/src/app/services/objeto.service.ts), [`app.config.ts`](../frontend/src/app/app.config.ts), [`authInterceptor`](../frontend/src/app/security/auth.interceptor.ts) | Springdoc publica OpenAPI 3.1.0 con 19 rutas, 34 operaciones con `operationId` único, 22 esquemas, respuestas `application/json` y `bearerAuth`. `ng-openapi-gen` genera el cliente Angular tipado en `src/app/api`; `ObjetoService` delega en `ObjetosService`, mapea al modelo de dominio y conserva los filtros. `provideApiConfiguration(environment.urlBase)` fija la URL base y el interceptor adjunta el JWT. |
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
- Desde `frontend`, si cambia el contrato OpenAPI, ejecutar `npm run generate:api` para regenerar `src/app/api` con `ng-openapi-gen`; después ejecutar `npm test -- --watch=false` y `npm run build`. Las pruebas de `ObjetoService` verifican los cuatro parámetros HTTP, el recorte de `q`, los métodos y cuerpos y el contrato de salida como arreglo.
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

La ejecución del **21 de diciembre de 2026** pasó **172 pruebas de backend y 182 de frontend** (40 archivos) con `npm run build` correcto; el cliente Angular ya consume los servicios generados desde el contrato OpenAPI.

## Backend y MariaDB en Azure

El **20 de diciembre de 2026** se desplegó ReFind Campus en Azure for Students **sin Docker**, de forma nativa sobre una VM Ubuntu 24.04. La versión desplegada corresponde a la rama `main` en el commit `ce732b2` (código de aplicación y despliegue).

| Elemento | Valor |
| --- | --- |
| URL pública (HTTPS) | <https://refind-campus.chilecentral.cloudapp.azure.com/> |
| DNS de Azure | `refind-campus.chilecentral.cloudapp.azure.com` (IP pública estática `68.211.178.1`) |
| Máquina virtual | `vm-refind-campus`, Standard_B2as_v2 (2 vCPU, 8 GB), región Chile Central, grupo de recursos `rg-refind-campus` |
| Red | NSG `vm-refind-campus-nsg` con entrada TCP 80 y 443; los puertos 8080, 8180 y 3306 no se exponen a Internet |
| Servicios nativos (systemd) | MariaDB, Keycloak 26.8.2 (`/opt/keycloak`), backend Spring Boot con JDK 21 (`refind-backend.service`) y nginx |
| TLS | Certificado Let's Encrypt emitido por HTTP-01 para el DNS de Azure; renovación automática con `certbot.timer`; HTTP redirige a HTTPS |
| Proxy inverso | nginx en 443: `/` frontend Angular, `/api/`, `/api-docs` y `/docs` al backend `127.0.0.1:8080`, `/auth/` a Keycloak `127.0.0.1:8180` |
| Automatización | [`deploy/azure/vm-bootstrap.sh`](../deploy/azure/vm-bootstrap.sh) y [`deploy/azure/README.md`](../deploy/azure/README.md) |

Comprobaciones ejecutadas contra la URL pública:

| Comprobación | Resultado |
| --- | --- |
| `GET https://.../api/categorias` | HTTP `200` con `Content-Type: application/json` y cuerpo `[]`; consulta de lectura a MariaDB a través de Spring Boot (tabla `categorias` vacía). |
| `GET https://.../api/usuarios/me` sin token | HTTP `401`, coherente con la seguridad del backend. |
| `GET https://.../docs` sin token | HTTP `401`; la documentación mantiene la protección configurada para el perfil de producción. |
| `GET https://.../auth/realms/refind-campus` y `/.well-known/openid-configuration` | HTTP `200`; el emisor OIDC público es `https://refind-campus.chilecentral.cloudapp.azure.com/auth/realms/refind-campus`. |
| `http://.../` | HTTP `301` hacia `https://.../`. |
| Flujo Authorization Code + PKCE S256 con el cliente público `refind-frontend` | La cuenta `estudiante` (rol `ESTUDIANTE`) obtuvo JWT y `GET /api/usuarios/me` devolvió `200` con su perfil local en MariaDB; `/api/objetos` y `/api/coincidencias` devolvieron `200`; `/api/usuarios` devolvió `403`. |
| Flujo con la cuenta `admin` (rol `ADMIN`) | `GET /api/usuarios` devolvió `200` con los dos perfiles locales creados desde los claims de Keycloak (`estudiante` y `admin`). |

Las contraseñas de demostración y del administrador de Keycloak no se guardan en el repositorio: el script las genera en la VM y las escribe en `/root/refind-campus-credentials.txt` (permisos `600`) y en `/etc/refind-campus/app.env` (permisos `600`).

## Frontend desplegado en Azure

El frontend Angular se compiló con `npm run build -- --configuration production` y se publica en <https://refind-campus.chilecentral.cloudapp.azure.com/> con la configuración de producción (`window.__REFIND_CONFIG__` y reemplazo de entorno por `environments.prod.ts`), usando el mismo origen para la API (`/api`) y Keycloak (`/auth`).

El **20 de diciembre de 2026** se verificó en un navegador real (Chrome controlado con `agent-browser`) sobre la URL pública:

| Paso | Resultado |
| --- | --- |
| Carga de `https://refind-campus.chilecentral.cloudapp.azure.com/` | La SPA renderiza la vista pública: encabezado, enlaces Inicio/Objetos, botones Ingresar/Registrarse, sección «¿Perdiste algo en la universidad?» y «Objetos recientes». Sin errores de consola. |
| Clic en **Ingresar** | Redirige a Keycloak en `https://.../auth/realms/refind-campus/protocol/openid-connect/auth` con `client_id=refind-frontend`, `response_type=code`, `code_challenge_method=S256` y `redirect_uri=https://refind-campus.chilecentral.cloudapp.azure.com/`. |
| Inicio de sesión con la cuenta de demostración `estudiante` | Keycloak autentica y devuelve el flujo al origen público; la barra de navegación muestra el usuario `estudiante`, los enlaces autenticados (Categorías, Coincidencias, Reclamaciones, Registrar) y el botón Salir. Sin errores de consola. |

El **22 de diciembre de 2026**, tras el despliegue automático del commit `4c03313` (build #25), se repitió la comprobación en navegador sobre el nuevo bundle `main-4CC52HHY.js`:

| Paso | Resultado |
| --- | --- |
| Portada pública | Muestra los 2 objetos recientes de MariaDB (`Celular Samsung azul` y `Mochila negra`), los contadores 1 perdido / 1 encontrado y la insignia de TeamCity; sin errores de consola. |
| Inicio de sesión con `admin` | Keycloak autentica y la barra de navegación muestra `Dashboard`, `Usuarios`, `Categorías`, `Coincidencias`, `Reclamaciones` y `Registrar`. |
| Ruta protegida `/usuarios` | Lista los 4 perfiles locales registrados en MariaDB usando el cliente Angular generado desde OpenAPI y el JWT adjuntado por `authInterceptor`; sin errores de consola. |

Capturas de la verificación (el formulario de acceso se capturó vacío y no se muestran contraseñas):

- [Vista pública del frontend desplegado](evidencias/azure-frontend-publico.png)
- [Redirección a Keycloak para iniciar sesión](evidencias/azure-keycloak-login.png)
- [Sesión autenticada como estudiante en la URL pública](evidencias/azure-frontend-autenticado.png)

Nota técnica: la primera publicación se intentó solo por HTTP y el frontend no inicializaba porque `keycloak-js` requiere la Web Crypto API (`crypto.subtle`) para PKCE S256, disponible únicamente en contextos seguros (HTTPS o `localhost`). Por eso el despliegue definitivo habilita TLS con Let's Encrypt sobre el DNS gratuito de Azure.

## Despliegue continuo con TeamCity

El **20 de diciembre de 2026** se configuró el despliegue continuo en TeamCity Cloud (<https://refind-campus.teamcity.com/>), proyecto **ReFind Campus**, configuración **CD de frontend** (`ReFindCampus_CdDeFrontend`). No se usan GitHub Actions ni Docker en la VM.

| Elemento | Configuración |
| --- | --- |
| Disparador VCS | Rama `main`; reglas `+:frontend/**`, `+:backend/**`, `+:deploy/**`; sin período de silencio |
| Pasos | 1) Node.js (contenedor `node:lts`, directorio `frontend`): `npm ci`; 2) Node.js: `npm run test`; 3) **SSH Exec** «Desplegar en Azure» |
| Paso SSH Exec | Runner `ssh-exec-runner`; destino `%VM_HOST%` (68.211.178.1); usuario `%VM_USER%` (`azureuser`); autenticación con clave subida al proyecto (`carlos71332662.pem`); comando `sudo PUBLIC_BASE_URL=https://refind-campus.chilecentral.cloudapp.azure.com bash /opt/refind-campus/deploy/azure/vm-bootstrap.sh` |
| Despliegue | El bootstrap actualiza `/opt/refind-campus` a `origin/main`, recompila backend y frontend, renueva/verifica TLS y reinicia MariaDB, Keycloak, backend y nginx |

Ejecuciones registradas:

| Build | Fecha (UTC) | Disparo | Resultado |
| --- | --- | --- | --- |
| [#14](https://refind-campus.teamcity.com/build/34) | 2026-12-20 21:26–21:28 | Manual (verificación del paso SSH Exec) sobre `dacd00f` | **Success**; la web pública mostró `UNAMBA` y la insignia «Despliegue continuo activo · 20/12/2026» |
| [#15](https://refind-campus.teamcity.com/build/35) | 2026-12-20 21:33–21:35 | **VCS automático** por el push de `9e94657` (`chore(cd): mostrar TeamCity en la insignia de despliegue continuo`) | **Success**; la web pública mostró la insignia «Despliegue continuo activo · TeamCity · 20/12/2026» |
| [#16](https://refind-campus.teamcity.com/build/36) | 2026-12-20 21:41–21:44 | **VCS automático** por el push de `309b7e4` (`docs: documentar despliegue continuo con TeamCity y sus evidencias`, que también modifica `deploy/azure/README.md`) | **Success**; confirma que la regla `+:deploy/**` dispara el despliegue automático |
| [#24](https://refind-campus.teamcity.com/build/45) | 2026-12-22 01:39–01:42 | **VCS automático** por el push de `ae3c81b` (`feat(api): afinar contrato OpenAPI para consumo Angular`) | **Success**; en paralelo, Backend CD [#16](https://refind-campus.teamcity.com/build/46) también terminó en Success |
| [#25](https://refind-campus.teamcity.com/build/47) | 2026-12-22 02:09–02:11 | **VCS automático** por el push de `4c03313` (`feat(frontend): consumir API desde cliente Angular generado con OpenAPI`) | **Success**; pasos `npm ci`, `npm run test` y SSH Exec en verde; el frontend público sirvió el nuevo bundle y `/usuarios` cargó los 4 perfiles |

El registro del build #15 muestra las tres etapas en verde (`Step 1/3: Node.js`, `Step 2/3: Node.js`, `Step 3/3: Desplegar en Azure (SSH Exec)`), `Despliegue completado`, los servicios `mariadb`, `keycloak`, `backend` y `nginx` activos y `SSH exit-code [0]`.

Evidencias gráficas:

- [Insignia de despliegue continuo en la web pública](evidencias/azure-frontend-cd-teamcity.png)
- [Build #15 de TeamCity disparado por VCS y finalizado con éxito](evidencias/azure-teamcity-cd-build35.png)

Nota técnica: la primera variante con el build feature *SSH Agent* y un paso de línea de comandos no autenticó en los agentes JetBrains-hosted (`Permission denied (publickey)`); se reemplazó por el runner **SSH Exec** con autenticación por clave subida, que realiza la conexión desde el propio paso. La clave privada permanece en TeamCity y la pública está autorizada en `/home/azureuser/.ssh/authorized_keys` de la VM; no hay credenciales en el repositorio.

### Integración continua del backend

La configuración **Backend CD** (`ReFindCampus_Build1`) ejecuta `mvn clean package` sobre `backend/pom.xml` con el mirror de Maven Central (`maven-central-mirror`). Se eliminó `-Dmaven.test.failure.ignore=true` y la referencia vacía a `env.JDK_25_0`, de modo que el build usa el JDK 21 del agente y falla si alguna prueba falla. El build [#15](https://refind-campus.teamcity.com/build/37) (id 37, 20/12/2026 21:43–21:45 UTC, disparo manual de verificación sobre `309b7e4`) terminó en **Success** con `Tests passed: 172` (0 fallos, 0 errores, 0 omitidas) y publicó `backend/refindcampus-0.0.1-SNAPSHOT.jar` como artefacto. El trigger VCS de `Backend CD` observa `backend/**`; el despliegue en la VM lo ejecuta `CD de frontend`, que también observa `backend/**`, para evitar dos bootstraps concurrentes sobre la misma máquina.
