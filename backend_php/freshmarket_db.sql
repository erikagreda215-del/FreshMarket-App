-- =====================================================================
-- FreshMarket App - Base de datos externa (MySQL / MariaDB en XAMPP)
-- Importar en phpMyAdmin: pestaña "Importar" -> elegir este archivo.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS freshmarket_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE freshmarket_db;

DROP TABLE IF EXISTS lineas_pedido;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS productos;

-- Catálogo maestro de productos
CREATE TABLE productos (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  nombre      VARCHAR(100)  NOT NULL,
  descripcion TEXT,
  categoria   VARCHAR(50)   NOT NULL,
  precio      DECIMAL(10,2) NOT NULL,
  stock       INT           NOT NULL DEFAULT 0,
  imagen_url  VARCHAR(255)
) ENGINE=InnoDB;

-- Cabecera de los pedidos confirmados desde la app
CREATE TABLE pedidos (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  cliente_nombre VARCHAR(100)  NOT NULL,
  direccion      VARCHAR(200)  NOT NULL,
  total          DECIMAL(10,2) NOT NULL,
  fecha_pedido   DATETIME      DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Desglose de productos de cada pedido
CREATE TABLE lineas_pedido (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  pedido_id       INT           NOT NULL,
  producto_id     INT           NOT NULL,
  cantidad        INT           NOT NULL,
  precio_unitario DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_linea_pedido   FOREIGN KEY (pedido_id)   REFERENCES pedidos(id)   ON DELETE CASCADE,
  CONSTRAINT fk_linea_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB;

-- 15 productos de ejemplo (las categorías deben coincidir con los chips de la app)
INSERT INTO productos (id, nombre, descripcion, categoria, precio, stock, imagen_url) VALUES
(1,  'Leche Entera 1L',            'Brick de leche UHT',             'Lácteos',   1.15,  42, 'https://images.unsplash.com/photo-1634141510639-d691d86f47be?q=80&w=464&auto=format&fit=crop'),
(2,  'Aguacate Hass 500g',         'Aguacate maduro',                'Frutería',  2.89,  18, 'https://plus.unsplash.com/premium_photo-1724250043016-81ae56238026?q=80&w=387&auto=format&fit=crop'),
(3,  'Pan de pueblo',              'Hogaza artesana',                'Panadería', 1.80,  25, 'https://images.unsplash.com/photo-1608198093002-ad4e005484ec?q=80&w=464&auto=format&fit=crop'),
(4,  'Agua mineral 1.5L',          'Agua de manantial',              'Bebidas',   0.45, 100, 'https://images.unsplash.com/photo-1616118132534-381148898bb4?q=80&w=464&auto=format&fit=crop'),
(5,  'Yogur natural x4',           'Pack de yogures',                'Lácteos',   1.30,  30, 'https://plus.unsplash.com/premium_photo-1664391867393-0cadd3159fab?q=80&w=472&auto=format&fit=crop'),
(6,  'Queso manchego curado 250g', 'Cuña de queso de oveja curado',  'Lácteos',   4.95,  20, 'https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?w=300&h=300&fit=crop&q=80'),
(7,  'Mantequilla 250g',           'Mantequilla sin sal',            'Lácteos',   2.10,  25, 'https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=300&h=300&fit=crop&q=80'),
(8,  'Plátano de Canarias 1kg',    'Plátano IGP de Canarias',        'Frutería',  2.39,  40, 'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=300&h=300&fit=crop&q=80'),
(9,  'Manzana Golden 1kg',         'Manzana dulce y crujiente',      'Frutería',  1.99,  35, 'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=300&h=300&fit=crop&q=80'),
(10, 'Tomate en rama 1kg',         'Tomate maduro de temporada',     'Frutería',  2.49,  30, 'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=300&h=300&fit=crop&q=80'),
(11, 'Naranjas de zumo 2kg',       'Malla de naranjas para zumo',    'Frutería',  3.20,  22, 'https://images.unsplash.com/photo-1547514701-42782101795e?w=300&h=300&fit=crop&q=80'),
(12, 'Barra de pan rústica',       'Barra de masa madre',            'Panadería', 0.95,  50, 'https://images.unsplash.com/photo-1549931319-a545dcf3bc73?w=300&h=300&fit=crop&q=80'),
(13, 'Croissants x4',              'Croissants de mantequilla',      'Panadería', 2.30,  18, 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=300&h=300&fit=crop&q=80'),
(14, 'Zumo de naranja 1L',         'Zumo 100% exprimido',            'Bebidas',   2.15,  28, 'https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=300&h=300&fit=crop&q=80'),
(15, 'Café molido 250g',           'Café natural de tueste medio',   'Bebidas',   3.49,  24, 'https://images.unsplash.com/photo-1447933601403-0c6688de566e?w=300&h=300&fit=crop&q=80');
