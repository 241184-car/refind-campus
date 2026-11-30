# ReFind Campus

Sistema web para la gestion de objetos perdidos y encontrados en la
Universidad Nacional Micaela Bastidas de Apurimac (UNAMBA).

## Estructura del proyecto

```
refind-campus/
├── backend/      # API REST en Java con Spring Boot (pendiente)
│   └── dbscript/ # Scripts SQL para MySQL 8
│       ├── db.sql        # Creacion de base de datos y tablas
│       ├── dbinit.sql    # Categorias iniciales y datos de prueba
│       └── README.md     # Instrucciones para ejecutar los scripts en DBeaver
├── frontend/     # Aplicacion Angular con TypeScript (pendiente)
└── docs/         # Documentacion del proyecto
```

## Tecnologias

- Backend: Java + Spring Boot
- Frontend: Angular + TypeScript
- Base de datos: MySQL 8 (administrada con DBeaver)
- Seguridad: Keycloak, Spring Security y JWT
- Arquitectura: N capas (controller, business, repository, entity, DTO)
- API REST: GET, POST, PUT, PATCH, DELETE
- Documentacion: Swagger / OpenAPI
- Pruebas: Postman
- Entorno de desarrollo: Visual Studio Code

## Estado actual

Primera etapa: estructura de carpetas y base de datos.
No se han desarrollado aun el backend ni el frontend.
