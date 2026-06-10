package com.cecar.smartbook.data.remote.services

import com.cecar.smartbook.data.remote.response.DashboardResponse

interface DashboardService {

    suspend fun getDashboard(): DashboardResponse
}