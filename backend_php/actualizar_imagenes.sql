-- Ejecutar en phpMyAdmin (pestaña SQL) para cambiar las imágenes de los productos 6-15
USE freshmarket_db;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?w=300&h=300&fit=crop&q=80' WHERE id = 6;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=300&h=300&fit=crop&q=80' WHERE id = 7;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=300&h=300&fit=crop&q=80' WHERE id = 8;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=300&h=300&fit=crop&q=80' WHERE id = 9;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=300&h=300&fit=crop&q=80' WHERE id = 10;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1547514701-42782101795e?w=300&h=300&fit=crop&q=80' WHERE id = 11;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1549931319-a545dcf3bc73?w=300&h=300&fit=crop&q=80' WHERE id = 12;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=300&h=300&fit=crop&q=80' WHERE id = 13;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=300&h=300&fit=crop&q=80' WHERE id = 14;
UPDATE productos SET imagen_url = 'https://images.unsplash.com/photo-1447933601403-0c6688de566e?w=300&h=300&fit=crop&q=80' WHERE id = 15;
