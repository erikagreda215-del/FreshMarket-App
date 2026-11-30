package com.example.freshmarketapp.ui

import java.util.Locale

private val ES = Locale.forLanguageTag("es-ES")

fun Double.enEuros(): String = String.format(ES, "%.2f €", this)

// "2026-11-30 16:05:00" (formato MySQL) -> "30/11/2026 16:05"
fun formatearFecha(fechaMysql: String): String = try {
    val entrada = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    val salida = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", ES)
    salida.format(entrada.parse(fechaMysql)!!)
} catch (e: Exception) {
    fechaMysql // si llega en otro formato, se muestra tal cual
}