package com.cecar.smartbook.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Book(
    val id: Int? = null,
    val nombre: String,
    val nivel: String,
    val tipo: String,
    val edicion: String,
    val lote: Int? = null,
    val stockTotal: Int? = null,
    @SerialName("valorCompa")
    val valorCompra: Double? = null,
    @SerialName("valorVentaPulico")
    val valorVentaPublico: Double? = null
)
