package com.example.freshmarketapp.network

import com.example.freshmarketapp.model.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FakeApiService : ApiService {
    private val productos = listOf(
        Producto(1, "Leche Entera 1L", "Brick de leche UHT", "Lácteos", 1.15, 42, "https://picsum.photos/seed/leche/300"),
        Producto(2, "Aguacate Hass 500g", "Aguacate maduro", "Frutería", 2.89, 18, "https://picsum.photos/seed/aguacate/300"),
        Producto(3, "Pan de pueblo", "Hogaza artesana", "Panadería", 1.80, 25, "https://picsum.photos/seed/pan/300"),
        Producto(4, "Agua mineral 1.5L", "Agua de manantial", "Bebidas", 0.45, 100, "https://picsum.photos/seed/agua/300"),
        Producto(5, "Yogur natural x4", "Pack de yogures", "Lácteos", 1.30, 30, "https://picsum.photos/seed/yogur/300")
    )

    // Pedidos "guardados en el servidor" mientras la app está abierta
    private val pedidos = mutableListOf(
        Pedido(1, "Erik", "Calle Mayor 1", 3.45, "2026-11-30 16:00:00",
            listOf(LineaPedido(1, 3, 1.15, "Leche Entera 1L")))
    )

    override suspend fun getProductos(categoria: String?, q: String?): ProductosResponse {
        delay(800) // simula la espera de la red para ver el ProgressBar
        val filtrados = productos.filter {
            (categoria == null || it.categoria == categoria) &&
                    (q == null || it.nombre.contains(q, ignoreCase = true))
        }
        return ProductosResponse("ok", filtrados)
    }

    override suspend fun crearPedido(pedido: PedidoRequest): PedidoResponse {
        delay(800)
        val id = (pedidos.maxOfOrNull { it.id } ?: 0) + 1
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        // El servidor real devolverá el nombre de cada producto en el historial; aquí lo buscamos
        val lineas = pedido.lineas.map { l ->
            l.copy(nombre = productos.find { it.id == l.productoId }?.nombre)
        }
        pedidos.add(0, Pedido(id, pedido.clienteNombre, pedido.direccion, pedido.total, fecha, lineas))
        return PedidoResponse("ok", id)
    }

    override suspend fun getHistorial(): HistorialResponse {
        delay(800)
        return HistorialResponse("ok", pedidos.toList())
    }
}