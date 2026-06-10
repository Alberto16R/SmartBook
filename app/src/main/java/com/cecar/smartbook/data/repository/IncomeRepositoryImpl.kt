package com.cecar.smartbook.data.repository

import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.data.remote.api.ApiRoutes
import com.cecar.smartbook.domain.model.Income
import com.cecar.smartbook.domain.repository.IncomeRepository
import com.cecar.smartbook.utils.Constants
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType

class IncomeRepositoryImpl : IncomeRepository {
    private val client = HttpClientProvider.client

    override suspend fun getIncomes(desde: String?, hasta: String?, lote: Int?, libroId: Int?): List<Income> {
        return client.get("${Constants.BASE_URL}${ApiRoutes.INCOMES}") {
            desde?.let { parameter("Desde", it) }
            hasta?.let { parameter("Hasta", it) }
            lote?.let { parameter("Lote", it) }
            libroId?.let { parameter("libroId", it) }
        }.body()
    }

    override suspend fun getIncomeById(id: Int): Income {
        return client.get("${Constants.BASE_URL}${ApiRoutes.INCOMES}/$id").body()
    }

    override suspend fun createIncome(income: Income): Income {
        return client.post("${Constants.BASE_URL}${ApiRoutes.INCOMES}") {
            contentType(ContentType.Application.Json)
            setBody(income)
        }.body()
    }
}
