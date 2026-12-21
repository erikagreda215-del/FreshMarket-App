package com.example.freshmarketapp.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Crea y abre la base de datos local "freshmarket_local.db" del móvil.
 * Guarda el carrito y los favoritos aunque se cierre la app o no haya internet.
 */
class FreshMarketDbHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DB_NOMBRE, null, DB_VERSION) {

    companion object {
        const val DB_NOMBRE = "freshmarket_local.db"
        const val DB_VERSION = 2   // v2: el carrito guarda también el stock

        // Tabla del carrito
        const val T_CARRITO = "carrito_local"
        const val C_ID_LOCAL = "id_local"
        const val C_PRODUCTO_ID = "producto_id"
        const val C_NOMBRE = "nombre"
        const val C_PRECIO = "precio"
        const val C_CANTIDAD = "cantidad"
        const val C_IMAGEN_URL = "imagen_url"

        // Tabla de favoritos (mismas columnas de producto + las que necesita la clase Producto)
        const val T_FAVORITOS = "favoritos_local"
        const val C_DESCRIPCION = "descripcion"
        const val C_CATEGORIA = "categoria"
        const val C_STOCK = "stock"

        // Una sola instancia para toda la app (patrón Singleton):
        // así no se abren varias conexiones a la misma base de datos.
        @Volatile private var instancia: FreshMarketDbHelper? = null

        fun get(context: Context): FreshMarketDbHelper =
            instancia ?: synchronized(this) {
                instancia ?: FreshMarketDbHelper(context.applicationContext).also { instancia = it }
            }
    }

    // Se ejecuta UNA sola vez: la primera vez que la app usa la base de datos
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $T_CARRITO (
                $C_ID_LOCAL INTEGER PRIMARY KEY AUTOINCREMENT,
                $C_PRODUCTO_ID INTEGER NOT NULL UNIQUE,
                $C_NOMBRE TEXT NOT NULL,
                $C_PRECIO REAL NOT NULL,
                $C_CANTIDAD INTEGER NOT NULL CHECK ($C_CANTIDAD > 0),
                $C_IMAGEN_URL TEXT,
                $C_STOCK INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $T_FAVORITOS (
                $C_PRODUCTO_ID INTEGER PRIMARY KEY,
                $C_NOMBRE TEXT NOT NULL,
                $C_DESCRIPCION TEXT,
                $C_CATEGORIA TEXT,
                $C_PRECIO REAL NOT NULL,
                $C_STOCK INTEGER,
                $C_IMAGEN_URL TEXT
            )
            """.trimIndent()
        )
    }

    // Se ejecuta si subimos DB_VERSION: aquí, borramos y volvemos a crear las tablas
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $T_CARRITO")
        db.execSQL("DROP TABLE IF EXISTS $T_FAVORITOS")
        onCreate(db)
    }
}
