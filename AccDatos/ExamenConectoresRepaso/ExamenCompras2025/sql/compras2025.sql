-- ============================================================
-- Base de datos compras2025 (examen Conectores 2025)
-- Reconstruido a partir del esquema y los datos del enunciado.
-- Si el profesor os da el script original, usad ese.
-- ============================================================

DROP DATABASE IF EXISTS compras2025;
CREATE DATABASE compras2025;
USE compras2025;

CREATE TABLE articulos (
    idArticulo     INT(10)      NOT NULL,
    nombreArticulo VARCHAR(30)  NOT NULL,
    precio         DOUBLE       NOT NULL,
    descripcion    VARCHAR(100),
    PRIMARY KEY (idArticulo)
);

CREATE TABLE inventario (
    idArticulo INT(10) NOT NULL,
    stock      INT(5)  NOT NULL,
    PRIMARY KEY (idArticulo),
    FOREIGN KEY (idArticulo) REFERENCES articulos (idArticulo)
);

CREATE TABLE pedidos (
    idPedido    INT(10) NOT NULL AUTO_INCREMENT,
    idArticulo  INT(10) NOT NULL,
    cantidad    INT(4)  NOT NULL,
    fechaPedido DATE,
    PRIMARY KEY (idPedido),
    FOREIGN KEY (idArticulo) REFERENCES articulos (idArticulo)
);

CREATE TABLE envios (
    idPedido      INT(10) NOT NULL,
    fechaEnvio    DATE,
    precioTotal   DOUBLE  NOT NULL,
    observaciones VARCHAR(100),
    PRIMARY KEY (idPedido),
    FOREIGN KEY (idPedido) REFERENCES pedidos (idPedido)
);

INSERT INTO articulos VALUES
    (1, 'ordenador portatil', 456.00, 'Portatil 15 pulgadas'),
    (2, 'PC sobremesa',       395.00, 'Torre con monitor no incluido'),
    (3, 'silla gaming',       125.00, 'Silla ergonomica'),
    (4, 'raton',               12.50, 'Raton inalambrico'),
    (5, 'monitor',            157.00, 'Monitor 24 pulgadas'),
    (6, 'teclado',             14.85, 'Teclado USB'),
    (7, 'auriculares',          7.90, 'Auriculares con cable'),
    (8, 'telefono movil',     226.00, 'Smartphone gama media');

INSERT INTO inventario VALUES
    (1, 10), (2, 20), (3, 30), (4, 50),
    (5, 40), (6, 50), (7, 30), (8, 10);
