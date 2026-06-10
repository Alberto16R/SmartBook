package com.cecar.smartbook.data.repository

import com.cecar.smartbook.data.remote.services.DashboardService
import com.cecar.smartbook.data.remote.services.DashboardServiceImpl
import com.cecar.smartbook.domain.model.Dashboard
import com.cecar.smartbook.domain.model.VentaHoy
import com.cecar.smartbook.domain.repository.DashboardRepository

class DashboardRepositoryImpl :
    DashboardRepository {

    private val service: DashboardService =
        DashboardServiceImpl()

    override suspend fun getDashboard():
            Dashboard {

        val response =
            service.getDashboard()

        return Dashboard(

            totalLibros =
                response.totalLibros,

            totalClientes =
                response.totalClientes,

            cantVentasMes =
                response.cantVentasMes,

            totalVentasMes =
                response.totalVentasMes,

            ventasHoy =
                response.ventasHoy.map {

                    VentaHoy(

                        numeroRecibo =
                            it.numeroRecibo,

                        total =
                            it.total,

                        fecha =
                            it.fecha
                    )
                }
        )
    }
}