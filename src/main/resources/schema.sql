-- ============================================================
-- CRM - Script de creación de base de datos
-- Generado desde las entidades del proyecto Spring Boot
-- ============================================================

CREATE DATABASE IF NOT EXISTS crm
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE crm;

-- -----------------------------------------------------------
-- Tabla: roles
-- Entidad: Rol.java
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS roles (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL
);

-- -----------------------------------------------------------
-- Tabla: vendedores
-- Entidad: Vendedor.java
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS vendedores (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre   VARCHAR(150) NOT NULL,
    correo   VARCHAR(150),
    telefono VARCHAR(20),
    estado   VARCHAR(50)
);

-- -----------------------------------------------------------
-- Tabla: usuarios
-- Entidad: Usuario.java
-- Relación: ManyToOne → roles, ManyToOne → vendedores
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol_id   BIGINT,
    vendedor_id BIGINT,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES roles (id),
    CONSTRAINT fk_usuario_vendedor FOREIGN KEY (vendedor_id) REFERENCES vendedores (id)
);

-- -----------------------------------------------------------
-- Tabla: clientes
-- Entidad: Cliente.java
-- Relación: ManyToOne → vendedores
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS clientes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(150) NOT NULL,
    correo      VARCHAR(150),
    telefono    VARCHAR(20),
    empresa     VARCHAR(150),
    estado      VARCHAR(50),
    vendedor_id BIGINT,
    CONSTRAINT fk_cliente_vendedor FOREIGN KEY (vendedor_id) REFERENCES vendedores (id)
);

-- -----------------------------------------------------------
-- Tabla: prospectos
-- Entidad: Prospecto.java
-- Relación: ManyToOne → vendedores
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS prospectos (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(150) NOT NULL,
    correo         VARCHAR(150),
    telefono       VARCHAR(20),
    empresa        VARCHAR(150),
    interes        VARCHAR(255),
    estado         VARCHAR(50),
    fecha_contacto DATE,
    vendedor_id    BIGINT,
    CONSTRAINT fk_prospecto_vendedor FOREIGN KEY (vendedor_id) REFERENCES vendedores (id)
);

-- -----------------------------------------------------------
-- Tabla: oportunidades
-- Entidad: Oportunidad.java
-- Relaciones: ManyToOne → clientes, ManyToOne → vendedores
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS oportunidades (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(150) NOT NULL,
    descripcion    TEXT,
    monto          DECIMAL(15, 2),
    estado         VARCHAR(50),
    fecha_creacion DATE,
    fecha_cierre   DATE,
    cliente_id     BIGINT,
    vendedor_id    BIGINT,
    CONSTRAINT fk_oportunidad_cliente  FOREIGN KEY (cliente_id)  REFERENCES clientes  (id),
    CONSTRAINT fk_oportunidad_vendedor FOREIGN KEY (vendedor_id) REFERENCES vendedores (id)
);

-- -----------------------------------------------------------
-- Tabla: actividades_comerciales
-- Entidad: ActividadComercial.java
-- Relaciones: ManyToOne → oportunidades, ManyToOne → vendedores
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS actividades_comerciales (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo           VARCHAR(100),
    descripcion    TEXT,
    fecha          DATETIME,
    resultado      VARCHAR(255),
    oportunidad_id BIGINT,
    vendedor_id    BIGINT,
    CONSTRAINT fk_actividad_oportunidad FOREIGN KEY (oportunidad_id) REFERENCES oportunidades (id),
    CONSTRAINT fk_actividad_vendedor    FOREIGN KEY (vendedor_id)    REFERENCES vendedores    (id)
);

-- -----------------------------------------------------------
-- Tabla: ventas
-- Entidad: Venta.java
-- Relaciones: ManyToOne → clientes, vendedores, oportunidades
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS ventas (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo         VARCHAR(100),
    fecha_venta    DATE,
    monto          DECIMAL(15, 2),
    estado         VARCHAR(50),
    metodo_pago    VARCHAR(100),
    observaciones  TEXT,
    cliente_id     BIGINT,
    vendedor_id    BIGINT,
    oportunidad_id BIGINT,
    CONSTRAINT fk_venta_cliente     FOREIGN KEY (cliente_id)     REFERENCES clientes      (id),
    CONSTRAINT fk_venta_vendedor    FOREIGN KEY (vendedor_id)    REFERENCES vendedores    (id),
    CONSTRAINT fk_venta_oportunidad FOREIGN KEY (oportunidad_id) REFERENCES oportunidades (id)
);

-- -----------------------------------------------------------
-- Datos iniciales (DataInitializer.java los crea automáticamente
-- al arrancar la app, pero aquí están por referencia)
-- -----------------------------------------------------------
-- INSERT INTO roles (nombre) VALUES ('ADMIN'), ('VENDEDOR'), ('GERENTE');
-- INSERT INTO usuarios (username, password, rol_id) VALUES
--   ('admin',    'admin',    1),
--   ('vendedor', 'vendedor', 2),
--   ('gerente',  'gerente',  3);
