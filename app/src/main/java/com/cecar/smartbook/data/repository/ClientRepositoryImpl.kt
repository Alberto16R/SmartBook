package com.cecar.smartbook.data.repository

import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.data.remote.api.ApiRoutes
import com.cecar.smartbook.domain.model.Client
import com.cecar.smartbook.domain.repository.ClientRepository
import com.cecar.smartbook.utils.Constants
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType

class ClientRepositoryImpl : ClientRepository {
    private val client = HttpClientProvider.client

    override suspend fun getClients(nombres: String?): List<Client> {
        return client.get("${Constants.BASE_URL}${ApiRoutes.CLIENTS}") {
            nombres?.let { parameter("nombres", it) }
        }.body()
    }

    override suspend fun getClientByIdentification(identificacion: String): Client {
        return client.get("${Constants.BASE_URL}${ApiRoutes.CLIENTS}/$identificacion").body()
    }

    override suspend fun createClient(clientData: Client): Client {
        return client.post("${Constants.BASE_URL}${ApiRoutes.CLIENTS}") {
            contentType(ContentType.Application.Json)
            setBody(clientData)
        }.body()
    }

    override suspend fun updateClient(identificacion: String, clientData: Client): String {
        return client.put("${Constants.BASE_URL}${ApiRoutes.CLIENTS}/$identificacion") {
            contentType(ContentType.Application.Json)
            setBody(clientData)
        }.body<Map<String, String>>()["message"] ?: "Actualizado correctamente"
    }
}
