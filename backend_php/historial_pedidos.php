<?php
/**
 * GET /historial_pedidos.php              -> todos los pedidos, el más reciente primero
 * GET /historial_pedidos.php?cliente=Erik -> solo los de ese cliente
 * Cada pedido incluye sus líneas con el nombre del producto (JOIN con productos).
 */
require __DIR__ . '/conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    responder(405, ['estado' => 'error', 'mensaje' => 'Método no permitido']);
}

try {
    $sql = 'SELECT id, cliente_nombre, direccion, total, fecha_pedido FROM pedidos';
    $parametros = [];
    if (!empty($_GET['cliente'])) {
        $sql .= ' WHERE cliente_nombre = :cliente';
        $parametros[':cliente'] = $_GET['cliente'];
    }
    $sql .= ' ORDER BY fecha_pedido DESC, id DESC';

    $consulta = $pdo->prepare($sql);
    $consulta->execute($parametros);
    $filas = $consulta->fetchAll();

    // Preparamos cada pedido con una lista de líneas vacía
    $pedidos = [];
    foreach ($filas as $p) {
        $pedidos[(int) $p['id']] = [
            'id' => (int) $p['id'],
            'cliente_nombre' => $p['cliente_nombre'],
            'direccion' => $p['direccion'],
            'total' => (float) $p['total'],
            'fecha_pedido' => $p['fecha_pedido'],
            'lineas' => [],
        ];
    }

    // Una sola consulta para las líneas de todos los pedidos
    if ($pedidos) {
        $huecos = implode(',', array_fill(0, count($pedidos), '?'));
        $lineas = $pdo->prepare(
            "SELECT lp.pedido_id, lp.producto_id, lp.cantidad, lp.precio_unitario, p.nombre
             FROM lineas_pedido lp
             JOIN productos p ON p.id = lp.producto_id
             WHERE lp.pedido_id IN ($huecos)
             ORDER BY lp.id"
        );
        $lineas->execute(array_keys($pedidos));

        foreach ($lineas->fetchAll() as $l) {
            $pedidos[(int) $l['pedido_id']]['lineas'][] = [
                'producto_id' => (int) $l['producto_id'],
                'cantidad' => (int) $l['cantidad'],
                'precio_unitario' => (float) $l['precio_unitario'],
                'nombre' => $l['nombre'],
            ];
        }
    }

    responder(200, ['estado' => 'ok', 'pedidos' => array_values($pedidos)]);
} catch (PDOException $e) {
    responder(500, ['estado' => 'error', 'mensaje' => 'Error al consultar el historial']);
}
