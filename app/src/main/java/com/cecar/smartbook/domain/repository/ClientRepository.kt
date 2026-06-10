package com.cecar.smartbook.domain.repository

import com.cecar.smartbook.domain.model.Client

interface ClientRepository {
    suspend fun getClients(nombres: String? = null): List<Client>
    suspend fun getClientByIdentification(identificacion: String): Client
    suspend fun createClient(client: Client): Client
    suspend fun updateClient(identificacion: String, client: Client): String
}
