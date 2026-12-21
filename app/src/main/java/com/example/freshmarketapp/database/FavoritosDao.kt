package com.example.freshmarketapp.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_CATEGORIA
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_DESCRIPCION
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_IMAGEN_URL
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_NOMBRE
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_PRECIO
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_PRODUCTO_ID
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.C_STOCK
import com.example.freshmarketapp.database.FreshMarketDbHelper.Companion.T_FAVORITOS
import com.example.freshmarketapp.model.Producto

/**
 * Operaciones de la tabla favoritos_local de SQLite.
 */
class FavoritosDao(context: Context) {

    private val dbHelper = FreshMarketDbHelper.get(context)

    // INSERT (si ya existía, lo reemplaza con los datos actuales)
    fun agregar(p: Producto) {
        val valores = ContentValues().apply {
            put(C_PRODUCTO_ID, p.id)
            put(C_NOMBRE, p.nombre)
            put(C_DESCRIPCION, p.descripcion)
            put(C_CATEGORIA, p.categoria)
            put(C_PRECIO, p.precio)
            put(C_STOCK, p.stock)
            put(C_IMAGEN_URL, p.imagenUrl)
        }
        dbHelper.writableDatabase.insertWithOnConflict(
            T_FAVORITOS, null, valores, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    // DELETE al desmarcar el corazón
    fun eliminar(productoId: Int) {
        dbHelper.writableDatabase.delete(T_FAVORITOS, "$C_PRODUCTO_ID = ?", arrayOf(productoId.toString()))
    }

    // ¿Está marcado? Solo necesitamos saber si existe la fila
    fun esFavorito(productoId: Int): Boolean =
        dbHelper.readableDatabase.rawQuery(
            "SELECT 1 FROM $T_FAVORITOS WHERE $C_PRODUCTO_ID = ? LIMIT 1",
            arrayOf(productoId.toString())
        ).use { it.moveToFirst() }

    // SELECT * para la pantalla de Favoritos
    fun listar(): List<Producto> {
        val lista = mutableListOf<Producto>()
        dbHelper.readableDatabase.rawQuery(
            "SELECT $C_PRODUCTO_ID, $C_NOMBRE, $C_DESCRIPCION, $C_CATEGORIA, $C_PRECIO, $C_STOCK, $C_IMAGEN_URL " +
                "FROM $T_FAVORITOS ORDER BY $C_NOMBRE",
            null
        ).use { c ->
            while (c.moveToNext()) {
                lista.add(
                    Producto(
                        id = c.getInt(0),
                        nombre = c.getString(1),
                        descripcion = c.getString(2) ?: "",
                        categoria = c.getString(3) ?: "",
                        precio = c.getDouble(4),
                        stock = c.getInt(5),
                        imagenUrl = c.getString(6) ?: ""
                    )
                )
            }
        }
        return lista
    }
}
