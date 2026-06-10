package com.cecar.smartbook.data.repository

import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.data.remote.api.ApiRoutes
import com.cecar.smartbook.domain.model.Sale
import com.cecar.smartbook.domain.model.SaleItemRequest
import com.cecar.smartbook.domain.model.SaleRequest
import com.cecar.smartbook.domain.repository.SaleRepository
import com.cecar.smartbook.utils.Constants
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json

class SaleRepositoryImpl : SaleRepository {
    private val client = HttpClientProvider.client
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getSales(): List<Sale> {
        return client.get("${Constants.BASE_URL}${ApiRoutes.SALES}").body()
    }

    override suspend fun getSaleById(id: Int): Sale {
        return client.get("${Constants.BASE_URL}${ApiRoutes.SALES}/$id").body()
    }

    override suspend fun createSale(sale: Sale): String {
        val request = SaleRequest(
            identificacionCliente = sale.identificacionCliente ?: "",
            numeroComprobante = sale.numeroComprobante ?: "",
            observaciones = sale.observaciones ?: "",
            items = sale.items.map { 
                SaleItemRequest(it.libroId, it.lote, it.cantidad) 
            }
        )

        val response = client.post("${Constants.BASE_URL}${ApiRoutes.SALES}") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

        return if (response.status.value in 200..299) {
            "Venta registrada con éxito"
        } else {
            val errorText = response.bodyAsText()
            try {
                // Intentamos extraer el "detail" o "mensaje" del error de la API
                val errorMap = json.decodeFromString<Map<String, String>>(errorText)
                errorMap["detail"] ?: errorMap["mensaje"] ?: "Error del servidor (${response.status.value})"
            } catch (e: Exception) {
                "Error: No se pudo completar la venta"
            }
        }
    }
}
