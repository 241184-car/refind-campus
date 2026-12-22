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
4. Si modificas el contrato OpenAPI, regenera el cliente Angular con `npm run generate:api` desde `frontend/` (el resultado se guarda en `src/app/api` y se versiona).

## Documentación técnica

- [Arquitectura, módulos y OpenAPI](docs/arquitectura.md)
- [Instalación, ejecución y pruebas locales](docs/configuracion-local.md)
- [Evidencias para la evaluación](docs/evidencias.md)
- [Guion de exposición y demostración](docs/guion-exposicion.md)

La documentación de esta fase toma como referencia el commit `149b0ed`.

## Despliegue en Azure

La aplicación está publicada en <https://refind-campus.chilecentral.cloudapp.azure.com/> sobre una VM Ubuntu de Azure, sin Docker y con HTTPS mediante Let's Encrypt. El procedimiento y los archivos están en [deploy/azure/README.md](deploy/azure/README.md); las comprobaciones del entorno desplegado se registran en [docs/evidencias.md](docs/evidencias.md).

## Límites de carga con k6

Resultados de pruebas de carga contra el entorno de producción (`https://refind-campus.chilecentral.cloudapp.azure.com`). Ejecutadas con k6 v2.4.0 contra la API pública (solo lecturas, sin modificar datos). Los umbrales son `p(95)<3000 ms`, `max<3000 ms` y `checks>0.99`.

| VUs concurrentes | Latencia p95 | Latencia max | Errores HTTP | Umbrales p(95)<3s | ¿Pasa? |
|------------------|--------------|--------------|--------------|-------------------|--------|
| 10               | 295 ms       | 432.9 ms     | 0 %          | ✅                | ✅     |
| 25               | 379.6 ms     | 523.2 ms     | 0 %          | ✅                | ✅     |
| 50               | 464.8 ms     | 688.0 ms     | 0 %          | ✅                | ✅     |
| 75               | 667.3 ms     | 1194.2 ms    | 0 %          | ✅                | ✅     |
| 100              | 690.6 ms     | 1085.1 ms    | 0 %          | ✅                | ✅     |
| 150              | 318.5 ms     | 703.4 ms     | 0 %          | ✅                | ✅     |
| 175              | 501.1 ms     | 1899.0 ms    | 0 %          | ✅                | ✅     |
| 190              | 718.5 ms     | 2399.8 ms    | 0 %          | ✅                | ✅     |
| 195              | 3350 ms      | 4251.9 ms    | 0 %          | ❌ p(95)>3000      | ❌     |
| 200              | 1302.1 ms    | 5751.4 ms    | 0 %          | ❌ max<3000 falló  | ❌     |
| 220 (estrés)     | 849 ms       | 29026.2 ms   | 1.40 %       | ❌ p(95)>3000      | ❌     |

**Tope seguro recomendado: 175‑190 VUs**  
A partir de 195 VUs la latencia p95 supera los 3 s y los umbrales de rendimiento fallen. El sistema soporta hasta 175‑190 usuarios concurrentes con latencia siempre por debajo de 3 s y sin errores HTTP.

## Frontend desplegado

La aplicación está publicada en <https://refind-campus.chilecentral.cloudapp.azure.com/> sobre una VM Ubuntu de Azure, sin Docker y con HTTPS mediante Let's Encrypt. El procedimiento y los archivos están en [deploy/azure/README.md](deploy/azure/README.md); las comprobaciones del entorno desplegado se registran en [docs/evidencias.md](docs/evidencias.md).
