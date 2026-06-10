package com.cecar.smartbook.data.repository

import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.data.remote.api.ApiRoutes
import com.cecar.smartbook.domain.model.Lot
import com.cecar.smartbook.domain.repository.LotRepository
import com.cecar.smartbook.utils.Constants
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class LotRepositoryImpl : LotRepository {
    private val client = HttpClientProvider.client

    override suspend fun getLots(): List<Lot> {
        val url = "${Constants.BASE_URL.removeSuffix("/")}/${ApiRoutes.LOTS}"
        return try {
            client.get(url).body<List<Lot>>()
        } catch (e: Exception) {
            // Log error or handle as needed
            emptyList()
        }
    }

    override suspend fun createLot(lote: Int): String {
        val url = "${Constants.BASE_URL.removeSuffix("/")}/${ApiRoutes.LOTS}"
        return client.post(url) {
            contentType(ContentType.Application.Json)
            setBody(mapOf("lote" to lote))
        }.body<Map<String, String>>()["message"] ?: "Lote registrado"
    }
}
