package com.example.freshmarketapp.database

import android.content.Context
import com.example.freshmarketapp.model.ItemCarrito

// B: cambiar el interior de cada método por consultas SQLite (FreshMarketDbHelper)
class CarritoDao(context: Context) {
    companion object { private val memoria = mutableListOf<ItemCarrito>() }

    fun insertarOSumar(item: ItemCarrito) {
        val existente = memoria.find { it.productoId == item.productoId }
        if (existente != null) existente.cantidad += item.cantidad else memoria.add(item.copy())
    }
    fun listar(): List<ItemCarrito> = memoria.map { it.copy() }
    fun actualizarCantidad(productoId: Int, cantidad: Int) {
        memoria.find { it.productoId == productoId }?.cantidad = cantidad
    }
    fun eliminar(productoId: Int) { memoria.removeAll { it.productoId == productoId } }
    fun vaciar() { memoria.clear() }
    fun contarUnidades(): Int = memoria.sumOf { it.cantidad }
}