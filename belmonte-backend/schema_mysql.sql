-- Script DDL de referencia para MySQL / MariaDB (XAMPP puerto 3306)
-- Proyecto Belmonte — Arquitectura de Microservicios (Database-per-Service)

CREATE DATABASE IF NOT EXISTS belmonte_auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE belmonte_auth_db;

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    telefono VARCHAR(30) NULL,
    fecha_nacimiento DATE NULL,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    creado_en DATETIME(6) NOT NULL,
    actualizado_en DATETIME(6) NOT NULL,
    CONSTRAINT uk_usuarios_correo UNIQUE (correo),
    INDEX idx_usuarios_rol_activo (rol, activo)
);

CREATE DATABASE IF NOT EXISTS belmonte_viajes_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE belmonte_viajes_db;

CREATE TABLE IF NOT EXISTS ubicaciones_referencia (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    latitud DECIMAL(10,7) NOT NULL,
    longitud DECIMAL(10,7) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    CONSTRAINT uk_ubicacion_nombre UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS viajes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL,
    solicitante_id BIGINT NOT NULL,
    conductor_id BIGINT NULL,
    nombre_conductor VARCHAR(150) NULL,
    telefono_conductor VARCHAR(30) NULL,
    nombre_pasajero VARCHAR(150) NOT NULL,
    telefono_pasajero VARCHAR(30) NULL,
    fecha_viaje DATE NOT NULL,
    hora_partida TIME NOT NULL,
    origen_direccion VARCHAR(255) NOT NULL,
    origen_lat DECIMAL(10,7) NOT NULL,
    origen_lng DECIMAL(10,7) NOT NULL,
    destino_direccion VARCHAR(255) NOT NULL,
    destino_lat DECIMAL(10,7) NOT NULL,
    destino_lng DECIMAL(10,7) NOT NULL,
    numero_vuelo VARCHAR(30) NULL,
    cantidad_pasajeros INT NOT NULL DEFAULT 1,
    observaciones TEXT NULL,
    estado VARCHAR(20) NOT NULL,
    qr_token VARCHAR(80) NOT NULL,
    iniciado_en DATETIME(6) NULL,
    finalizado_en DATETIME(6) NULL,
    creado_en DATETIME(6) NOT NULL,
    actualizado_en DATETIME(6) NOT NULL,
    CONSTRAINT uk_viajes_codigo UNIQUE (codigo),
    CONSTRAINT uk_viajes_qr_token UNIQUE (qr_token),
    INDEX idx_viajes_estado_fecha (estado, fecha_viaje),
    INDEX idx_viajes_conductor_fecha (conductor_id, fecha_viaje, hora_partida),
    INDEX idx_viajes_solicitante (solicitante_id, fecha_viaje)
);

CREATE TABLE IF NOT EXISTS modificaciones_viaje (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    viaje_id BIGINT NOT NULL,
    solicitada_por_id BIGINT NOT NULL,
    revisada_por_id BIGINT NULL,
    nuevo_destino_direccion VARCHAR(255) NULL,
    nuevo_destino_lat DECIMAL(10,7) NULL,
    nuevo_destino_lng DECIMAL(10,7) NULL,
    nueva_fecha_viaje DATE NULL,
    nueva_hora_partida TIME NULL,
    nuevo_numero_vuelo VARCHAR(30) NULL,
    motivo VARCHAR(255) NULL,
    estado VARCHAR(20) NOT NULL,
    creada_en DATETIME(6) NOT NULL,
    resuelta_en DATETIME(6) NULL,
    CONSTRAINT fk_mod_viaje FOREIGN KEY (viaje_id) REFERENCES viajes(id) ON DELETE CASCADE,
    INDEX idx_mod_viaje_estado (viaje_id, estado)
);

CREATE DATABASE IF NOT EXISTS belmonte_notificaciones_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE belmonte_notificaciones_db;

CREATE TABLE IF NOT EXISTS notificaciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_destino_id BIGINT NOT NULL,
    viaje_id BIGINT NULL,
    titulo VARCHAR(120) NOT NULL,
    mensaje VARCHAR(500) NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    leida TINYINT(1) NOT NULL DEFAULT 0,
    creada_en DATETIME(6) NOT NULL,
    INDEX idx_notif_usuario_leida (usuario_destino_id, leida, creada_en)
);
