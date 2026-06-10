package com.cecar.smartbook.data.repository

import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.data.remote.api.ApiRoutes
import com.cecar.smartbook.domain.model.Inventory
import com.cecar.smartbook.domain.repository.InventoryRepository
import com.cecar.smartbook.utils.Constants
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class InventoryRepositoryImpl : InventoryRepository {
    private val client = HttpClientProvider.client

    override suspend fun getInventory(lote: Int?): List<Inventory> {
        return client.get("${Constants.BASE_URL}${ApiRoutes.INVENTORY}") {
            lote?.let { parameter("lote", it) }
        }.body()
    }
}
