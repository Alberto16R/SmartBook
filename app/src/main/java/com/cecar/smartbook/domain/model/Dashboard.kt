package com.cecar.smartbook.domain.model

data class Dashboard(

    val totalLibros: Int,

    val totalClientes: Int,

    val cantVentasMes: Int,

    val totalVentasMes: Double,

    val ventasHoy: List<VentaHoy>
)

data class VentaHoy(

    val numeroRecibo: String,

    val total: Double,

    val fecha: String
)