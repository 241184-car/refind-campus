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
| Documentación y evidencias | README, [guía local](configuracion-local.md), arquitectura y comprobación del contrato OpenAPI | Documentación y contrato verificados. Acceso con JWT válido pendiente |

## Validación de Swagger y OpenAPI

La validación se hizo en el entorno local de la línea base `149b0ed`, con Spring Boot y MariaDB disponibles.

| Comprobación | Resultado |
| --- | --- |
| Swagger UI con el perfil `test` | `GET /docs` redirigió a `/swagger-ui/index.html` y terminó con HTTP `200`. |
| OpenAPI JSON con el perfil `test` | `GET /api-docs` devolvió HTTP `200`. El contrato **ReFind Campus API 1.0.0** contiene **20 rutas, 35 operaciones y 23 esquemas**. |
| Correspondencia con los Controllers | Las **35 combinaciones de método y ruta** del contrato coinciden con las declaradas en los Controllers, sin faltantes ni adicionales. |
| Acceso con el perfil normal | `/docs`, `/api-docs` y `/api/usuarios/me` devolvieron HTTP `401` tanto sin token como con un token inválido. La consulta pública `GET /api/categorias` devolvió HTTP `200`. |
| Acceso con JWT válido | Pendiente. Keycloak no respondió en el puerto local `8180`, por lo que no se pudo obtener un token válido para la comprobación. |
| Esquema de seguridad | El JSON generado aún no declara un esquema Bearer. |
