package com.cecar.smartbook.data.remote.response

import kotlinx.serialization.Serializable

@Serializable
data class DashboardResponse(
    val totalLibros: Int,
    val totalClientes: Int,
    val cantVentasMes: Int,
    val totalVentasMes: Double,
    val ventasHoy: List<VentaHoyResponse>
)

@Serializable
data class VentaHoyResponse(
    val numeroRecibo: String,
    val total: Double,
    val fecha: String
)