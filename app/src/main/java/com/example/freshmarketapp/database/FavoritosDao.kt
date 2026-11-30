package com.example.freshmarketapp.database

import android.content.Context
import com.example.freshmarketapp.model.Producto

class FavoritosDao(context: Context) {
    companion object { private val memoria = mutableListOf<Producto>() }

    fun agregar(p: Producto) { if (!esFavorito(p.id)) memoria.add(p) }
    fun eliminar(productoId: Int) { memoria.removeAll { it.id == productoId } }
    fun esFavorito(productoId: Int): Boolean = memoria.any { it.id == productoId }
    fun listar(): List<Producto> = memoria.toList()
}