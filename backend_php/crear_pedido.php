<?php
/**
 * POST /crear_pedido.php
 * Cuerpo JSON: { "cliente_nombre": "...", "direccion": "...", "total": 5.19,
 *                "lineas": [ { "producto_id": 1, "cantidad": 2, "precio_unitario": 1.15 } ] }
 * Respuesta:   { "estado": "ok", "pedido_id": 7, "total": 5.19 }
 */
require __DIR__ . '/conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    responder(405, ['estado' => 'error', 'mensaje' => 'Método no permitido']);
}

// 1. Leer y validar el JSON recibido
$datos = json_decode(file_get_contents('php://input'), true);
if (!is_array($datos)) {
    responder(400, ['estado' => 'error', 'mensaje' => 'El cuerpo no es un JSON válido']);
}

$cliente = trim((string) ($datos['cliente_nombre'] ?? ''));
$direccion = trim((string) ($datos['direccion'] ?? ''));
$lineas = $datos['lineas'] ?? [];

if ($cliente === '' || $direccion === '') {
    responder(400, ['estado' => 'error', 'mensaje' => 'Faltan el nombre o la dirección']);
}
if (!is_array($lineas) || count($lineas) === 0) {
    responder(400, ['estado' => 'error', 'mensaje' => 'El pedido no tiene productos']);
}
foreach ($lineas as $l) {
    if ((int) ($l['producto_id'] ?? 0) <= 0 || (int) ($l['cantidad'] ?? 0) <= 0) {
        responder(400, ['estado' => 'error', 'mensaje' => 'Línea de pedido no válida']);
    }
}

// 2. Transacción: o se guarda TODO (pedido, líneas y stock) o no se guarda nada
try {
    $pdo->beginTransaction();

    $buscar = $pdo->prepare('SELECT nombre, precio, stock FROM productos WHERE id = ? FOR UPDATE');
    $total = 0.0;
    $lineasValidas = [];

    foreach ($lineas as $l) {
        $productoId = (int) $l['producto_id'];
        $cantidad = (int) $l['cantidad'];

        $buscar->execute([$productoId]);
        $producto = $buscar->fetch();

        if (!$producto) {
            throw new RuntimeException("El producto $productoId no existe", 404);
        }
        if ((int) $producto['stock'] < $cantidad) {
            throw new RuntimeException("Stock insuficiente de {$producto['nombre']}", 409);
        }

        // El precio se toma de la base de datos, no del móvil (no confiamos en el cliente)
        $precio = (float) $producto['precio'];
        $total += $precio * $cantidad;
        $lineasValidas[] = [$productoId, $cantidad, $precio];
    }
    $total = round($total, 2);

    $pdo->prepare('INSERT INTO pedidos (cliente_nombre, direccion, total) VALUES (?, ?, ?)')
        ->execute([$cliente, $direccion, $total]);
    $pedidoId = (int) $pdo->lastInsertId();

    $insertarLinea = $pdo->prepare(
        'INSERT INTO lineas_pedido (pedido_id, producto_id, cantidad, precio_unitario) VALUES (?, ?, ?, ?)'
    );
    $restarStock = $pdo->prepare('UPDATE productos SET stock = stock - ? WHERE id = ?');

    foreach ($lineasValidas as [$productoId, $cantidad, $precio]) {
        $insertarLinea->execute([$pedidoId, $productoId, $cantidad, $precio]);
        $restarStock->execute([$cantidad, $productoId]);
    }

    $pdo->commit();
    responder(201, ['estado' => 'ok', 'pedido_id' => $pedidoId, 'total' => $total]);

} catch (RuntimeException $e) {
    $pdo->rollBack();
    responder($e->getCode() ?: 400, ['estado' => 'error', 'mensaje' => $e->getMessage()]);
} catch (PDOException $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    responder(500, ['estado' => 'error', 'mensaje' => 'Error al guardar el pedido']);
}
