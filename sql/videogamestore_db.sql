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
    CONSTRAINT uq_cliente_rut UNIQUE (rut),
    CONSTRAINT ck_cliente_rut CHECK (TRIM(rut) <> ''),
    CONSTRAINT ck_cliente_nombre CHECK (TRIM(nombre) <> ''),
    CONSTRAINT ck_cliente_correo CHECK (correo LIKE '%_@_%._%')
);

-- Videojuegos.
-- id_tipo: 1 = Físico, 2 = Digital, 3 = Coleccionista.
-- codigo: 3 letras de A-Z y 3 números (AAA999, por ejemplo ZEL001). Es único y no se modifica.
-- estado: Ingresado, Disponible, Vendido (en ese orden). Todo registro nuevo empieza en Ingresado.
-- precio: entre 1.000 y 10.000.000. condicion: Nuevo o Usado.
-- condicion e idioma se usan solo en Físico.
-- tamano_descarga: entre 0.10 y 500.00 GB; tienda_digital usa una lista cerrada.
-- tamano_descarga y tienda_digital se usan solo en Digital.
-- extras y reservado se usan solo en Coleccionista.
CREATE TABLE videojuego (
    id               INT           NOT NULL AUTO_INCREMENT,
    id_plataforma    INT           NOT NULL,
    id_cliente       INT           NOT NULL,
    codigo           VARCHAR(20)   NOT NULL,
    nombre           VARCHAR(100)  NOT NULL,
    precio           INT           NOT NULL,
    id_tipo          INT           NOT NULL,
    estado           VARCHAR(20)   NOT NULL DEFAULT 'Ingresado',
    condicion        VARCHAR(20)   NULL,
    tamano_descarga  DECIMAL(5,2)  NULL,
    extras           VARCHAR(150)  NULL,
    reservado        BOOLEAN       NULL,
    idioma           VARCHAR(20)   NULL,
    tienda_digital   VARCHAR(30)   NULL,
    CONSTRAINT pk_videojuego PRIMARY KEY (id),
    CONSTRAINT uq_videojuego_codigo UNIQUE (codigo),
    CONSTRAINT fk_videojuego_plataforma FOREIGN KEY (id_plataforma)
        REFERENCES plataforma (id_plataforma),
    CONSTRAINT fk_videojuego_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente),
    CONSTRAINT ck_videojuego_codigo CHECK (codigo REGEXP '^[A-Z]{3}[0-9]{3}$'),
    CONSTRAINT ck_videojuego_nombre CHECK (TRIM(nombre) <> ''),
    CONSTRAINT ck_videojuego_precio CHECK (precio BETWEEN 1000 AND 10000000),
    CONSTRAINT ck_videojuego_tipo CHECK (id_tipo BETWEEN 1 AND 3),
    CONSTRAINT ck_videojuego_estado CHECK (
        estado IN ('Ingresado', 'Disponible', 'Vendido')),
    CONSTRAINT ck_videojuego_condicion CHECK (condicion IS NULL
        OR condicion IN ('Nuevo', 'Usado')),
    CONSTRAINT ck_videojuego_tamano CHECK (tamano_descarga IS NULL
        OR tamano_descarga BETWEEN 0.10 AND 500.00),
    CONSTRAINT ck_videojuego_idioma CHECK (idioma IS NULL
        OR idioma IN ('Español', 'Inglés', 'Multilenguaje')),
    CONSTRAINT ck_videojuego_tienda CHECK (tienda_digital IS NULL
        OR tienda_digital IN ('Steam', 'Epic Games', 'PlayStation Store',
                              'Xbox Store', 'Nintendo eShop')),
    CONSTRAINT ck_videojuego_campos_fisico CHECK (
        (id_tipo = 1 AND condicion IS NOT NULL AND idioma IS NOT NULL)
        OR (id_tipo <> 1 AND condicion IS NULL AND idioma IS NULL)),
    CONSTRAINT ck_videojuego_campos_digital CHECK (
        (id_tipo = 2 AND tamano_descarga IS NOT NULL AND tienda_digital IS NOT NULL)
        OR (id_tipo <> 2 AND tamano_descarga IS NULL AND tienda_digital IS NULL)),
    CONSTRAINT ck_videojuego_campos_coleccion CHECK (
        (id_tipo = 3 AND extras IS NOT NULL AND TRIM(extras) <> ''
            AND reservado IS NOT NULL)
        OR (id_tipo <> 3 AND extras IS NULL AND reservado IS NULL))
);

-- Datos iniciales
INSERT INTO plataforma (nombre) VALUES ('PC');
INSERT INTO plataforma (nombre) VALUES ('PS5');
INSERT INTO plataforma (nombre) VALUES ('XBOX');
INSERT INTO plataforma (nombre) VALUES ('SWITCH');

INSERT INTO cliente (rut, nombre, correo) VALUES ('11.111.111-1', 'Cliente Demo Uno', 'cliente.demo1@example.com');
INSERT INTO cliente (rut, nombre, correo) VALUES ('22.222.222-2', 'Cliente Demo Dos', 'cliente.demo2@example.com');

INSERT INTO videojuego (id_plataforma, id_cliente, codigo, nombre, precio, id_tipo, estado, condicion, tamano_descarga, extras, reservado, idioma, tienda_digital)
VALUES (4, 1, 'ZEL001', 'The Legend of Zelda: Tears of the Kingdom', 59990, 1, 'Disponible', 'Nuevo', NULL, NULL, NULL, 'Español', NULL);
INSERT INTO videojuego (id_plataforma, id_cliente, codigo, nombre, precio, id_tipo, estado, condicion, tamano_descarga, extras, reservado, idioma, tienda_digital)
VALUES (2, 1, 'GTA002', 'Grand Theft Auto VI', 79990, 2, 'Disponible', NULL, 150.00, NULL, NULL, NULL, 'PlayStation Store');
INSERT INTO videojuego (id_plataforma, id_cliente, codigo, nombre, precio, id_tipo, estado, condicion, tamano_descarga, extras, reservado, idioma, tienda_digital)
VALUES (1, 2, 'COD003', 'Call of Duty: Modern Warfare 4', 69990, 2, 'Disponible', NULL, 80.00, NULL, NULL, NULL, 'Steam');
INSERT INTO videojuego (id_plataforma, id_cliente, codigo, nombre, precio, id_tipo, estado, condicion, tamano_descarga, extras, reservado, idioma, tienda_digital)
VALUES (3, 2, 'GOW004', 'Gears of War: E-Day Collector''s Edition', 129990, 3, 'Ingresado', NULL, NULL, 'Placas metálicas COG a escala 1:1, SteelBook, lámina de arte y fotografía de los personajes', TRUE, NULL, NULL);
