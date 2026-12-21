<?php
/**
 * Conexión común a MySQL con PDO y función para responder en JSON.
 * La incluyen todos los endpoints con require.
 */
header('Content-Type: application/json; charset=UTF-8');

const DB_HOST = 'localhost';
const DB_NOMBRE = 'freshmarket_db';
const DB_USUARIO = 'root';
const DB_CLAVE = '';          // XAMPP trae root sin contraseña

// Envía la respuesta JSON con su código HTTP y termina el script
function responder(int $codigo, array $datos): void
{
    http_response_code($codigo);
    echo json_encode($datos, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_PRESERVE_ZERO_FRACTION);
    exit;
}

try {
    $pdo = new PDO(
        'mysql:host=' . DB_HOST . ';dbname=' . DB_NOMBRE . ';charset=utf8mb4',
        DB_USUARIO,
        DB_CLAVE,
        [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,         // los errores lanzan excepciones
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,    // filas como arrays asociativos
            PDO::ATTR_EMULATE_PREPARES => false,                 // consultas preparadas reales
        ]
    );
} catch (PDOException $e) {
    responder(500, ['estado' => 'error', 'mensaje' => 'No se pudo conectar con la base de datos']);
}
