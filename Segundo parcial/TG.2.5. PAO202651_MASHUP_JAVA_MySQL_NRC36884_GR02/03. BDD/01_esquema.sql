-- =====================================================================
-- EurekaBank Mashup - GR02
-- Esquema de la base eurekabank_db en Amazon RDS for MySQL 8.4
-- Parte 1: clientes, usuarios, cuentas, movimientos
-- Parte 2: establecimientos, codigos_qr, pagos (pagos QR)
-- Parte 3: agencias (localizador con mapa y rutas)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS eurekabank_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE eurekabank_db;

-- ---------------------------------------------------------------------
-- PARTE 1
-- ---------------------------------------------------------------------
CREATE TABLE clientes (
    id_cliente      BIGINT AUTO_INCREMENT PRIMARY KEY,
    identificacion  VARCHAR(20)  NOT NULL UNIQUE,
    nombre          VARCHAR(80)  NOT NULL,
    apellido        VARCHAR(80)  NOT NULL,
    correo          VARCHAR(120) NOT NULL UNIQUE,
    telefono        VARCHAR(20),
    fecha_registro  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- La contrasena nunca se guarda en texto plano: password_hash contiene un hash BCrypt
CREATE TABLE usuarios (
    id_usuario     BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente     BIGINT       NOT NULL UNIQUE,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    rol            VARCHAR(20)  NOT NULL DEFAULT 'CLIENTE',
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_usuario_cliente FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);

CREATE TABLE cuentas (
    id_cuenta      BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente     BIGINT        NOT NULL,
    numero_cuenta  VARCHAR(30)   NOT NULL UNIQUE,
    tipo           VARCHAR(30)   NOT NULL,
    saldo          DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    moneda         CHAR(3)       NOT NULL DEFAULT 'USD',
    estado         VARCHAR(20)   NOT NULL DEFAULT 'ACTIVA',
    CONSTRAINT fk_cuenta_cliente FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);

CREATE TABLE movimientos (
    id_movimiento     BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cuenta         BIGINT        NOT NULL,
    tipo              VARCHAR(20)   NOT NULL,
    valor             DECIMAL(15,2) NOT NULL,
    fecha             TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    descripcion       VARCHAR(255),
    saldo_resultante  DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_movimiento_cuenta FOREIGN KEY (id_cuenta) REFERENCES cuentas(id_cuenta),
    INDEX idx_movimiento_cuenta_fecha (id_cuenta, fecha)
);

-- ---------------------------------------------------------------------
-- PARTE 2: pagos con codigo QR
-- ---------------------------------------------------------------------
CREATE TABLE establecimientos (
    id_establecimiento   BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre               VARCHAR(120) NOT NULL,
    ruc                  VARCHAR(20)  NOT NULL UNIQUE,
    direccion            VARCHAR(200),
    telefono             VARCHAR(20),
    correo               VARCHAR(120),
    id_cuenta_receptora  BIGINT       NOT NULL,
    estado               VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO',
    fecha_registro       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_establecimiento_cuenta FOREIGN KEY (id_cuenta_receptora) REFERENCES cuentas(id_cuenta),
    CONSTRAINT uq_cuenta_comercio UNIQUE (id_cuenta_receptora)
);

-- El QR solo guarda un token aleatorio (UUID): nunca numeros de cuenta ni saldos
CREATE TABLE codigos_qr (
    id_qr               BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_establecimiento  BIGINT      NOT NULL,
    token               CHAR(36)    NOT NULL UNIQUE,
    estado              VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_expiracion    DATETIME NULL,
    CONSTRAINT fk_qr_establecimiento FOREIGN KEY (id_establecimiento) REFERENCES establecimientos(id_establecimiento)
);

CREATE TABLE pagos (
    id_pago             BIGINT AUTO_INCREMENT PRIMARY KEY,
    referencia          VARCHAR(50)   NOT NULL UNIQUE,
    id_cliente          BIGINT        NOT NULL,
    id_cuenta_origen    BIGINT        NOT NULL,
    id_establecimiento  BIGINT        NOT NULL,
    id_qr               BIGINT        NOT NULL,
    importe             DECIMAL(15,2) NOT NULL,
    moneda              CHAR(3)       NOT NULL DEFAULT 'USD',
    estado              VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    clave_idempotencia  VARCHAR(64)   NOT NULL UNIQUE,
    fecha_pago          TIMESTAMP NULL,
    fecha_creacion      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pago_cliente         FOREIGN KEY (id_cliente)         REFERENCES clientes(id_cliente),
    CONSTRAINT fk_pago_cuenta          FOREIGN KEY (id_cuenta_origen)   REFERENCES cuentas(id_cuenta),
    CONSTRAINT fk_pago_establecimiento FOREIGN KEY (id_establecimiento) REFERENCES establecimientos(id_establecimiento),
    CONSTRAINT fk_pago_qr              FOREIGN KEY (id_qr)              REFERENCES codigos_qr(id_qr),
    CONSTRAINT chk_pago_importe CHECK (importe > 0)
);

-- ---------------------------------------------------------------------
-- PARTE 3: agencias con coordenadas para el mapa
-- ---------------------------------------------------------------------
CREATE TABLE agencias (
    id_agencia      BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo          VARCHAR(15)  NOT NULL UNIQUE,
    nombre          VARCHAR(100) NOT NULL,
    direccion       VARCHAR(200) NOT NULL,
    ciudad          VARCHAR(80)  NOT NULL,
    provincia       VARCHAR(80)  NOT NULL,
    telefono        VARCHAR(20),
    correo          VARCHAR(120),
    latitud         DECIMAL(10,7) NOT NULL,
    longitud        DECIMAL(10,7) NOT NULL,
    horario         VARCHAR(150),
    servicios       VARCHAR(500),
    estado          ENUM('ACTIVA','INACTIVA') NOT NULL DEFAULT 'ACTIVA',
    fecha_registro  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_agencia_estado (estado)
);
