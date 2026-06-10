package com.cecar.smartbook.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Income(
    val id: Int? = null,
    val libroId: Int? = null,
    val libroNombre: String? = null,
    val nivel: String? = null,
    val tipo: String? = null,
    val unidades: Int,
    val lote: Int,
    val fecha: String? = null,
    val valorCompra: Double,
    val valorVentaPublico: Double
)
