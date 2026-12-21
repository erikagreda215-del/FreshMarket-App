package com.example.freshmarketapp.database

import android.content.ContentValues
import android.content.Context
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_CANTIDAD
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_ID_LOCAL
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_IMAGEN_URL
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_NOMBRE
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_PRECIO
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_PRODUCTO_ID
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_STOCK
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.T_CARRITO
import com.example.freshmarketapp.model.ItemCarrito

/**
 * Operaciones CRUD del carrito sobre la tabla carrito_local de SQLite.
 */
class CarritoDao(context: Context) {

    private val dbHelper = FreshMarketDbHelper.get(context)

    /**
     * INSERT si el producto no está en el carrito; UPDATE sumando la cantidad si ya está.
     * Nunca se supera el stock: si la suma lo pasa, se queda en el máximo y devuelve false.
     */
    fun insertarOSumar(item: ItemCarrito): Boolean {
        val db = dbHelper.writableDatabase
        db.beginTransaction()   // la consulta y la escritura van juntas: o todo o nada
        try {
            val actual: Int? = db.rawQuery(
                "SELECT $C_CANTIDAD FROM $T_CARRITO WHERE $C_PRODUCTO_ID = ?",
                arrayOf(item.productoId.toString())
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else null }

            val deseada = (actual ?: 0) + item.cantidad
            val cantidadFinal = minOf(deseada, item.stock)

            val valores = ContentValues().apply {
                put(C_CANTIDAD, cantidadFinal)
                put(C_STOCK, item.stock)
            }
            if (actual != null) {
                db.update(T_CARRITO, valores, "$C_PRODUCTO_ID = ?", arrayOf(item.productoId.toString()))
            } else {
                valores.apply {
                    put(C_PRODUCTO_ID, item.productoId)
                    put(C_NOMBRE, item.nombre)
                    put(C_PRECIO, item.precio)
                    put(C_IMAGEN_URL, item.imagenUrl)
                }
                db.insert(T_CARRITO, null, valores)
            }
            db.setTransactionSuccessful()
            return cantidadFinal == deseada
        } finally {
            db.endTransaction()
        }
    }

    // SELECT * para pintar el carrito
    fun listar(): List<ItemCarrito> {
        val lista = mutableListOf<ItemCarrito>()
        dbHelper.readableDatabase.rawQuery(
            "SELECT $C_PRODUCTO_ID, $C_NOMBRE, $C_PRECIO, $C_CANTIDAD, $C_IMAGEN_URL, $C_STOCK " +
                "FROM $T_CARRITO ORDER BY $C_ID_LOCAL",
            null
        ).use { c ->
            while (c.moveToNext()) {
                lista.add(
                    ItemCarrito(
                        productoId = c.getInt(0),
                        nombre = c.getString(1),
                        precio = c.getDouble(2),
                        cantidad = c.getInt(3),
                        imagenUrl = c.getString(4) ?: "",
                        stock = c.getInt(5)
                    )
                )
            }
        }
        return lista
    }

    // UPDATE de la cantidad de una línea (nunca por debajo de 1)
    fun actualizarCantidad(productoId: Int, cantidad: Int) {
        if (cantidad < 1) return
        val valores = ContentValues().apply { put(C_CANTIDAD, cantidad) }
        dbHelper.writableDatabase.update(
            T_CARRITO, valores, "$C_PRODUCTO_ID = ?", arrayOf(productoId.toString())
        )
    }

    // DELETE de un producto
    fun eliminar(productoId: Int) {
        dbHelper.writableDatabase.delete(T_CARRITO, "$C_PRODUCTO_ID = ?", arrayOf(productoId.toString()))
    }

    // DELETE global tras confirmar el pedido
    fun vaciar() {
        dbHelper.writableDatabase.delete(T_CARRITO, null, null)
    }

    // Suma de unidades para el número (badge) del menú
    fun contarUnidades(): Int =
        dbHelper.readableDatabase.rawQuery(
            "SELECT COALESCE(SUM($C_CANTIDAD), 0) FROM $T_CARRITO", null
        ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
}
