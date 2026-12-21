<?php
/**
 * GET /productos.php            -> todos los productos con stock
 * GET /productos.php?categoria=Lácteos
 * GET /productos.php?q=leche
 */
require __DIR__ . '/conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    responder(405, ['estado' => 'error', 'mensaje' => 'Método no permitido']);
}

$sql = 'SELECT id, nombre, descripcion, categoria, precio, stock, imagen_url
        FROM productos WHERE stock > 0';
$parametros = [];

// Filtros opcionales: siempre con parámetros (:nombre), nunca pegados al SQL
if (!empty($_GET['categoria'])) {
    $sql .= ' AND categoria = :categoria';
    $parametros[':categoria'] = $_GET['categoria'];
}
if (!empty($_GET['q'])) {
    $sql .= ' AND nombre LIKE :q';
    $parametros[':q'] = '%' . $_GET['q'] . '%';
}
$sql .= ' ORDER BY id';

try {
    $consulta = $pdo->prepare($sql);
    $consulta->execute($parametros);

    // Convertimos los tipos para que el JSON lleve números y no textos
    $productos = array_map(fn($p) => [
        'id' => (int) $p['id'],
        'nombre' => $p['nombre'],
        'descripcion' => $p['descripcion'] ?? '',
        'categoria' => $p['categoria'],
        'precio' => (float) $p['precio'],
        'stock' => (int) $p['stock'],
        'imagen_url' => $p['imagen_url'] ?? '',
    ], $consulta->fetchAll());

    responder(200, ['estado' => 'ok', 'productos' => $productos]);
} catch (PDOException $e) {
    responder(500, ['estado' => 'error', 'mensaje' => 'Error al consultar los productos']);
}
