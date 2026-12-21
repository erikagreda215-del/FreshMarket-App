package com.example.freshmarketapp.ui

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.Normalizer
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

/** Redondea a céntimos: 2 decimales, la mitad hacia arriba (0,345 -> 0,35). */
fun redondear(valor: Double): Double =
    BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).toDouble()

const val TIPO_IVA = 0.10

/** Base imponible, IVA y total. Los precios del catálogo NO incluyen el IVA. */
data class Resumen(val base: Double, val iva: Double, val total: Double)

fun calcularResumen(subtotales: List<Double>): Resumen {
    val base = redondear(subtotales.sum())        // suma de precio × cantidad
    val iva = redondear(base * TIPO_IVA)          // 10 % de la base
    return Resumen(base, iva, redondear(base + iva))
}

/** Minúsculas y sin tildes: así "platano" encuentra "Plátano". */
fun String.normalizado(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase()
