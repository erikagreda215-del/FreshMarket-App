package com.example.freshmarketapp.model

import com.google.gson.annotations.SerializedName

data class Producto(
    val id: Int, val nombre: String, val descripcion: String,
    val categoria: String, val precio: Double, val stock: Int,
    @SerializedName("imagen_url") val imagenUrl: String
)
data class ProductosResponse(val estado: String, val productos: List<Producto>)

data class ItemCarrito(
    val productoId: Int, val nombre: String, val precio: Double,
    var cantidad: Int, val imagenUrl: String,
    val stock: Int = Int.MAX_VALUE   // stock disponible al añadirlo (límite del botón +)
)

data class LineaPedido(
    @SerializedName("producto_id") val productoId: Int,
    val cantidad: Int,
    @SerializedName("precio_unitario") val precioUnitario: Double,
    val nombre: String? = null
)
data class PedidoRequest(
    @SerializedName("cliente_nombre") val clienteNombre: String,
    val direccion: String, val total: Double, val lineas: List<LineaPedido>
)
data class PedidoResponse(val estado: String, @SerializedName("pedido_id") val pedidoId: Int)

data class Pedido(
    val id: Int,
    @SerializedName("cliente_nombre") val clienteNombre: String,
    val direccion: String, val total: Double,
    @SerializedName("fecha_pedido") val fecha: String,
    val lineas: List<LineaPedido>
)
data class HistorialResponse(val estado: String, val pedidos: List<Pedido>)