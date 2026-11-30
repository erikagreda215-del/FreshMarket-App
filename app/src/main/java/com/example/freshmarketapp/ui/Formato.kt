package com.example.freshmarketapp.ui

import java.util.Locale

private val ES = Locale.forLanguageTag("es-ES")

fun Double.enEuros(): String = String.format(ES, "%.2f €", this)