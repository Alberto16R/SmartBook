package com.cecar.smartbook.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Sale(
    val id: Int? = null,
    val identificacionCliente: String? = null,
    val numeroComprobante: String? = null,
    val numeroRecibo: String? = null,
    val clienteNombre: String? = null,
    val observaciones: String? = null,
    val fecha: String? = null,
    val total: Double? = null,
    val items: List<SaleItem> = emptyList()
)

@Serializable
data class SaleItem(
    val libroId: Int,
    val lote: Int,
    val cantidad: Int,
    val libroNombre: String? = null,
    val precioUnitario: Double? = null,
    val subtotal: Double? = null
)

// Modelos específicos para enviar a la API (POST)
@Serializable
data class SaleRequest(
    val identificacionCliente: String,
    val numeroComprobante: String,
    val observaciones: String,
    val items: List<SaleItemRequest>
)

@Serializable
data class SaleItemRequest(
    val libroId: Int,
    val lote: Int,
    val cantidad: Int
)
