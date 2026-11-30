package com.example.freshmarketapp.network

import com.example.freshmarketapp.model.*
import retrofit2.http.*

interface ApiService {
    @GET("productos.php")
    suspend fun getProductos(@Query("categoria") categoria: String? = null,
                             @Query("q") q: String? = null): ProductosResponse
    @POST("crear_pedido.php")
    suspend fun crearPedido(@Body pedido: PedidoRequest): PedidoResponse
    @GET("historial_pedidos.php")
    suspend fun getHistorial(): HistorialResponse
}