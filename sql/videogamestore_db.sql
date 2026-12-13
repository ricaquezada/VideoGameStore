-- =====================================================================
-- VideoGameStore - Base de datos (MySQL / MariaDB)
-- Ejecuta el script completo en phpMyAdmin o en la consola:
--   mysql -u root < videogamestore_db.sql
-- =====================================================================

DROP DATABASE IF EXISTS videogamestore_db;
CREATE DATABASE videogamestore_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE videogamestore_db;

-- Catálogo de plataformas (PC, PlayStation 5, Xbox Series X, Nintendo Switch, ...)
CREATE TABLE plataforma (
    id_plataforma  INT          NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(40)  NOT NULL,
    CONSTRAINT pk_plataforma PRIMARY KEY (id_plataforma),
    CONSTRAINT uq_plataforma_nombre UNIQUE (nombre)
);

-- Clientes. Un cliente puede tener varios videojuegos registrados.
CREATE TABLE cliente (
    id_cliente  INT           NOT NULL AUTO_INCREMENT,
    rut         VARCHAR(20)   NOT NULL,
    nombre      VARCHAR(80)   NOT NULL,
    correo      VARCHAR(100)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_rut UNIQUE (rut)
);

-- Videojuegos.
-- id_tipo: 1 = Físico, 2 = Digital, 3 = Coleccionista.
-- condicion se usa solo en Físico.
-- tamano_descarga se usa solo en Digital.
-- extras y reservado se usan solo en Coleccionista.
CREATE TABLE videojuego (
    id               INT           NOT NULL AUTO_INCREMENT,
    id_plataforma    INT           NOT NULL,
    id_cliente       INT           NOT NULL,
    codigo           VARCHAR(20)   NOT NULL,
    nombre           VARCHAR(100)  NOT NULL,
    precio           INT           NOT NULL,
    id_tipo          INT           NOT NULL,
    condicion        VARCHAR(20)   NULL,
    tamano_descarga  DECIMAL(5,2)  NULL,
    extras           VARCHAR(150)  NULL,
    reservado        BOOLEAN       NULL,
    CONSTRAINT pk_videojuego PRIMARY KEY (id),
    CONSTRAINT uq_videojuego_codigo UNIQUE (codigo),
    CONSTRAINT fk_videojuego_plataforma FOREIGN KEY (id_plataforma)
        REFERENCES plataforma (id_plataforma),
    CONSTRAINT fk_videojuego_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente),
    CONSTRAINT ck_videojuego_precio CHECK (precio > 0),
    CONSTRAINT ck_videojuego_tipo CHECK (id_tipo BETWEEN 1 AND 3),
    CONSTRAINT ck_videojuego_tamano CHECK (tamano_descarga IS NULL OR tamano_descarga > 0)
);

-- Datos iniciales
INSERT INTO plataforma (nombre) VALUES ('PC');
INSERT INTO plataforma (nombre) VALUES ('PS5');
INSERT INTO plataforma (nombre) VALUES ('XBOX');
INSERT INTO plataforma (nombre) VALUES ('SWITCH');

INSERT INTO cliente (rut, nombre, correo) VALUES ('12.345.678-9', 'Ana Pérez', 'ana.perez@correo.cl');
INSERT INTO cliente (rut, nombre, correo) VALUES ('9.876.543-2', 'Luis Soto', 'luis.soto@correo.cl');

INSERT INTO videojuego (id_plataforma, id_cliente, codigo, nombre, precio, id_tipo, condicion, tamano_descarga, extras, reservado)
VALUES (4, 1, 'ZEL001', 'The Legend of Zelda: Tears of the Kingdom', 59990, 1, 'Nuevo', NULL, NULL, NULL);
INSERT INTO videojuego (id_plataforma, id_cliente, codigo, nombre, precio, id_tipo, condicion, tamano_descarga, extras, reservado)
VALUES (2, 1, 'GTA002', 'Grand Theft Auto VI', 79990, 2, NULL, 150.00, NULL, NULL);
INSERT INTO videojuego (id_plataforma, id_cliente, codigo, nombre, precio, id_tipo, condicion, tamano_descarga, extras, reservado)
VALUES (1, 2, 'COD003', 'Call of Duty: Modern Warfare 4', 69990, 2, NULL, 80.00, NULL, NULL);
INSERT INTO videojuego (id_plataforma, id_cliente, codigo, nombre, precio, id_tipo, condicion, tamano_descarga, extras, reservado)
VALUES (3, 2, 'GOW004', 'Gears of War: E-Day Collector''s Edition', 129990, 3, NULL, NULL, 'Placas metálicas COG a escala 1:1, SteelBook, lámina de arte y fotografía de los personajes', TRUE);
