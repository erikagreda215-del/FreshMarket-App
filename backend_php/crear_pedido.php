<?php
/**
 * POST /crear_pedido.php
 * Cuerpo JSON: { "cliente_nombre": "...", "direccion": "...", "total": 5.71,
 *                "lineas": [ { "producto_id": 1, "cantidad": 2, "precio_unitario": 1.15 } ] }
 * Respuesta:   201 { "estado": "ok", "pedido_id": 7, "base": 5.19, "iva": 0.52, "total": 5.71 }
 * Errores:     400 datos no válidos · 404 producto inexistente · 409 sin stock · 500 error del servidor
 */
require __DIR__ . '/conexion.php';

const IVA = 0.10;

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
// Mismos límites que las columnas VARCHAR de la tabla pedidos
if (mb_strlen($cliente) > 100 || mb_strlen($direccion) > 200) {
    responder(400, ['estado' => 'error', 'mensaje' => 'Nombre (máx. 100) o dirección (máx. 200) demasiado largos']);
}
if (!is_array($lineas) || count($lineas) === 0) {
    responder(400, ['estado' => 'error', 'mensaje' => 'El pedido no tiene productos']);
}

// Solo números enteros positivos: rechaza 0, -1, 1.5, "3abc"...
$entero = fn($v) => (is_int($v) || (is_string($v) && preg_match('/^\d+$/', $v))) && (int) $v > 0;

// Se agrupan las líneas por producto: si llega el mismo producto dos veces,
// se suma la cantidad y el stock se comprueba sobre el total
$cantidades = [];
foreach ($lineas as $l) {
    if (!is_array($l) || !$entero($l['producto_id'] ?? null) || !$entero($l['cantidad'] ?? null)) {
        responder(400, ['estado' => 'error', 'mensaje' => 'Línea de pedido no válida']);
    }
    $id = (int) $l['producto_id'];
    $cantidades[$id] = ($cantidades[$id] ?? 0) + (int) $l['cantidad'];
}

// 2. Transacción: o se guarda TODO (pedido, líneas y stock) o no se guarda nada
try {
    $pdo->beginTransaction();

    $buscar = $pdo->prepare('SELECT nombre, precio, stock FROM productos WHERE id = ? FOR UPDATE');
    $base = 0.0;
    $lineasValidas = [];

    foreach ($cantidades as $productoId => $cantidad) {
        $buscar->execute([$productoId]);
        $producto = $buscar->fetch();

        if (!$producto) {
            throw new RuntimeException("El producto $productoId no existe", 404);
        }
        if ((int) $producto['stock'] < $cantidad) {
            throw new RuntimeException("Stock insuficiente de {$producto['nombre']} (quedan {$producto['stock']})", 409);
        }

        // El precio se toma de la base de datos, no del móvil (no confiamos en el cliente)
        $precio = (float) $producto['precio'];
        $base += $precio * $cantidad;
        $lineasValidas[] = [$productoId, $cantidad, $precio];
    }

    // Los precios no llevan IVA: total = base + 10 %
    $base = round($base, 2);
    $iva = round($base * IVA, 2);
    $total = round($base + $iva, 2);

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
    responder(201, ['estado' => 'ok', 'pedido_id' => $pedidoId, 'base' => $base, 'iva' => $iva, 'total' => $total]);

} catch (RuntimeException $e) {
    $pdo->rollBack();
    responder($e->getCode() ?: 400, ['estado' => 'error', 'mensaje' => $e->getMessage()]);
} catch (PDOException $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    responder(500, ['estado' => 'error', 'mensaje' => 'Error al guardar el pedido']);
}
