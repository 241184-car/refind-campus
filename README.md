# ReFind Campus

Aplicación web de la Universidad Nacional Micaela Bastidas de Apurímac (UNAMBA) para consultar y reportar objetos perdidos o encontrados. Incluye gestión de categorías, coincidencias, reclamaciones y usuarios.

| Componente | Implementación |
| --- | --- |
| Backend | API REST con Java 21, Spring Boot 4.0.5, Maven y Spring Data JPA |
| Frontend | Angular 21, TypeScript y PrimeNG |
| Persistencia | MariaDB con esquema SQL versionado |
| Identidad | Keycloak, Spring Security y tokens JWT |
| Pruebas | JUnit y Mockito en el backend, Vitest en el frontend |

## Ejecución local

1. Prepara MariaDB y Keycloak según la [guía de configuración local](docs/configuracion-local.md).
2. Carga las variables del datasource y arranca Spring Boot desde `backend/`.
3. En otra terminal, ejecuta `npm ci` y `npm start` desde `frontend/`. Abre la aplicación en `http://localhost:4200`.

## Documentación técnica

- [Arquitectura, módulos y OpenAPI](docs/arquitectura.md)
- [Instalación, ejecución y pruebas locales](docs/configuracion-local.md)
- [Evidencias para la evaluación](docs/evidencias.md)

La documentación de esta fase toma como referencia el commit `149b0ed`.
