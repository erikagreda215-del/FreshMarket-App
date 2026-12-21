package com.example.freshmarketapp.network

import com.example.freshmarketapp.model.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FakeApiService : ApiService {
    private val productos = listOf(
        Producto(1, "Leche Entera 1L", "Brick de leche UHT", "Lácteos", 1.15, 42, "https://images.unsplash.com/photo-1634141510639-d691d86f47be?q=80&w=464&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D"),
        Producto(2, "Aguacate Hass 500g", "Aguacate maduro", "Frutería", 2.89, 18, "https://plus.unsplash.com/premium_photo-1724250043016-81ae56238026?q=80&w=387&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D"),
        Producto(3, "Pan de pueblo", "Hogaza artesana", "Panadería", 1.80, 25, "https://images.unsplash.com/photo-1608198093002-ad4e005484ec?q=80&w=1032&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D"),
        Producto(4, "Agua mineral 1.5L", "Agua de manantial", "Bebidas", 0.45, 100, "https://images.unsplash.com/photo-1616118132534-381148898bb4?q=80&w=464&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D"),
        Producto(5, "Yogur natural x4", "Pack de yogures", "Lácteos", 1.30, 30, "https://plus.unsplash.com/premium_photo-1664391867393-0cadd3159fab?q=80&w=472&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=NHwxMjA3fDA%3D"),
        Producto(6, "Queso manchego curado 250g", "Cuña de queso de oveja curado", "Lácteos", 4.95, 20, "https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?w=300&h=300&fit=crop&q=80"),
        Producto(7, "Mantequilla 250g", "Mantequilla sin sal", "Lácteos", 2.10, 25, "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=300&h=300&fit=crop&q=80"),
        Producto(8, "Plátano de Canarias 1kg", "Plátano IGP de Canarias", "Frutería", 2.39, 40, "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=300&h=300&fit=crop&q=80"),
        Producto(9, "Manzana Golden 1kg", "Manzana dulce y crujiente", "Frutería", 1.99, 35, "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=300&h=300&fit=crop&q=80"),
        Producto(10, "Tomate en rama 1kg", "Tomate maduro de temporada", "Frutería", 2.49, 30, "https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=300&h=300&fit=crop&q=80"),
        Producto(11, "Naranjas de zumo 2kg", "Malla de naranjas para zumo", "Frutería", 3.20, 22, "https://images.unsplash.com/photo-1547514701-42782101795e?w=300&h=300&fit=crop&q=80"),
        Producto(12, "Barra de pan rústica", "Barra de masa madre", "Panadería", 0.95, 50, "https://images.unsplash.com/photo-1549931319-a545dcf3bc73?w=300&h=300&fit=crop&q=80"),
        Producto(13, "Croissants x4", "Croissants de mantequilla", "Panadería", 2.30, 18, "https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=300&h=300&fit=crop&q=80"),
        Producto(14, "Zumo de naranja 1L", "Zumo 100% exprimido", "Bebidas", 2.15, 28, "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=300&h=300&fit=crop&q=80"),
        Producto(15, "Café molido 250g", "Café natural de tueste medio", "Bebidas", 3.49, 24, "https://images.unsplash.com/photo-1447933601403-0c6688de566e?w=300&h=300&fit=crop&q=80")
    )

    // Pedidos "guardados en el servidor" mientras la app está abierta
    private val pedidos = mutableListOf(
        Pedido(1, "Erik", "Calle Mayor 1", 3.80, "2026-11-30 16:00:00",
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