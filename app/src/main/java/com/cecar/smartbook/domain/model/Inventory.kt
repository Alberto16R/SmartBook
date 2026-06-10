package com.cecar.smartbook.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Inventory(
    val nivelLibro: String,
    val nombreLibro: String,
    val edicionLibro: String,
    val tipoLibro: String,
    val cantidadIngresada: Int,
    val cantidadVendida: Int,
    val stockDisponible: Int,
    val lote: Int
)
