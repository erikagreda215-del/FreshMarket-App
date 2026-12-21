-- Productos para probar casos límite (guía de pruebas, sección 22).
-- Ejecutar en phpMyAdmin (pestaña SQL) antes de las pruebas y BORRARLOS antes del vídeo:
--   DELETE FROM productos WHERE id BETWEEN 101 AND 104;
-- (si alguno se ha comprado, vuelve a importar freshmarket_db.sql para dejar la BD limpia)
USE freshmarket_db;
INSERT INTO productos (id, nombre, descripcion, categoria, precio, stock, imagen_url) VALUES
(101, 'Galletas (prueba stock 1)',   'Solo queda una unidad',      'Panadería', 2.50,    1,   ''),
(102, 'Refresco (prueba stock 0)',   'No debe salir en el catálogo','Bebidas',   1.35,    0,   ''),
(103, 'Producto barato (prueba)',    'Precio mínimo',              'Bebidas',   0.01,    100, ''),
(104, 'Producto caro (prueba)',      'Precio muy alto',            'Lácteos',   9999.99, 1,   'https://no-existe.example/imagen.jpg');
