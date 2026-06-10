package com.cecar.smartbook.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

fun Double.formatCurrency(): String {
    return NumberFormat.getCurrencyInstance(Locale("es", "CO")).format(this)
}

fun Int.formatCurrency(): String {
    return NumberFormat.getCurrencyInstance(Locale("es", "CO")).format(this)
}

fun Long.formatCurrency(): String {
    return NumberFormat.getCurrencyInstance(Locale("es", "CO")).format(this)
}

fun String.formatDate(): String {
    return try {
        // La API devuelve microsegundos (ej: .349015). SimpleDateFormat no los maneja bien.
        // Cortamos el string antes del punto para tener un formato estándar.
        val cleanDate = this.substringBefore(".")
        
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC") // La API envía en UTC
        
        val outputFormat = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault())
        outputFormat.timeZone = TimeZone.getDefault() // Convertimos a la hora del celular
        
        val date = inputFormat.parse(cleanDate)
        outputFormat.format(date!!)
    } catch (e: Exception) {
        this
    }
}
