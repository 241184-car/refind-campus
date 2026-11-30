-- ============================================================
-- ReFind Campus - Base de datos MySQL 8
-- Script: db.sql
-- Descripcion: Creacion de la base de datos y tablas principales
-- ============================================================

CREATE DATABASE IF NOT EXISTS refind_campus
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE refind_campus;

-- ------------------------------------------------------------
-- Tabla: usuarios
-- Almacena los datos de los usuarios sincronizados con Keycloak.
-- NO se guardan contrasenas: la autenticacion la gestiona Keycloak.
-- ------------------------------------------------------------
CREATE TABLE usuarios (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    keycloak_id VARCHAR(64) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    apellido VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    telefono VARCHAR(20) NULL,
    rol ENUM('ESTUDIANTE','ADMIN') NOT NULL DEFAULT 'ESTUDIANTE',
    estado ENUM('ACTIVO','INACTIVO','BLOQUEADO') NOT NULL DEFAULT 'ACTIVO',
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuarios_keycloak_id (keycloak_id),
    UNIQUE KEY uk_usuarios_email (email),
    KEY idx_usuarios_rol (rol),
    KEY idx_usuarios_estado (estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Tabla: categorias
-- Catalogo de categorias de objetos (documentos, electronica, etc.)
-- ------------------------------------------------------------
CREATE TABLE categorias (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categorias_nombre (nombre),
    KEY idx_categorias_activo (activo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Tabla: objetos
-- Registra objetos perdidos y encontrados reportados por usuarios.
-- ------------------------------------------------------------
CREATE TABLE objetos (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(150) NOT NULL,
    descripcion TEXT NOT NULL,
    tipo ENUM('PERDIDO','ENCONTRADO') NOT NULL,
    categoria_id BIGINT UNSIGNED NOT NULL,
    usuario_id BIGINT UNSIGNED NOT NULL,
    fecha_evento DATETIME NOT NULL,
    lugar VARCHAR(200) NOT NULL,
    estado ENUM('REGISTRADO','EN_REVISION','COINCIDENCIA','RECLAMADO','CERRADO') NOT NULL DEFAULT 'REGISTRADO',
    imagen_url VARCHAR(500) NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_objetos_categoria
        FOREIGN KEY (categoria_id) REFERENCES categorias (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_objetos_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    KEY idx_objetos_tipo (tipo),
    KEY idx_objetos_estado (estado),
    KEY idx_objetos_categoria (categoria_id),
    KEY idx_objetos_usuario (usuario_id),
    KEY idx_objetos_fecha_evento (fecha_evento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Tabla: coincidencias
-- Relaciona un objeto perdido con uno encontrado y su puntaje.
-- La validacion de tipos (PERDIDO/ENCONTRADO) se realiza en la
-- capa business de Spring Boot.
-- ------------------------------------------------------------
CREATE TABLE coincidencias (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    objeto_perdido_id BIGINT UNSIGNED NOT NULL,
    objeto_encontrado_id BIGINT UNSIGNED NOT NULL,
    puntaje DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    estado ENUM('SUGERIDA','CONFIRMADA','RECHAZADA') NOT NULL DEFAULT 'SUGERIDA',
    fecha_deteccion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_resolucion DATETIME NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_coincidencias_perdido
        FOREIGN KEY (objeto_perdido_id) REFERENCES objetos (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_coincidencias_encontrado
        FOREIGN KEY (objeto_encontrado_id) REFERENCES objetos (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    UNIQUE KEY uk_coincidencias_par (objeto_perdido_id, objeto_encontrado_id),
    KEY idx_coincidencias_estado (estado),
    KEY idx_coincidencias_puntaje (puntaje)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Tabla: reclamaciones
-- Solicitudes de reclamo de un objeto por parte de un usuario.
-- ------------------------------------------------------------
CREATE TABLE reclamaciones (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    objeto_id BIGINT UNSIGNED NOT NULL,
    usuario_id BIGINT UNSIGNED NOT NULL,
    mensaje TEXT NOT NULL,
    estado ENUM('PENDIENTE','APROBADA','RECHAZADA') NOT NULL DEFAULT 'PENDIENTE',
    fecha_reclamacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_resolucion DATETIME NULL,
    observacion_resolucion VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_reclamaciones_objeto
        FOREIGN KEY (objeto_id) REFERENCES objetos (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_reclamaciones_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY uk_reclamaciones_objeto_usuario (objeto_id, usuario_id),
    KEY idx_reclamaciones_estado (estado),
    KEY idx_reclamaciones_objeto (objeto_id),
    KEY idx_reclamaciones_usuario (usuario_id),
    KEY idx_reclamaciones_fecha (fecha_reclamacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
