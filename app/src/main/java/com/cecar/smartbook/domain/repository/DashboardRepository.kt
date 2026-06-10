package com.cecar.smartbook.domain.repository

import com.cecar.smartbook.domain.model.Dashboard

interface DashboardRepository {

    suspend fun getDashboard():
            Dashboard
}