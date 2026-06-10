package com.cecar.smartbook.data.remote.services

import com.cecar.smartbook.data.remote.api.ApiRoutes
import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.data.remote.response.DashboardResponse
import io.ktor.client.call.body
import io.ktor.client.request.get

class DashboardServiceImpl : DashboardService {

    override suspend fun getDashboard(): DashboardResponse {

        return HttpClientProvider
            .client
            .get(ApiRoutes.DASHBOARD)
            .body()
    }
}