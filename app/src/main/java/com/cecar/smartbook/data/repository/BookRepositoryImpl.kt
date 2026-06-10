package com.cecar.smartbook.data.repository

import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.data.remote.api.ApiRoutes
import com.cecar.smartbook.domain.model.Book
import com.cecar.smartbook.domain.repository.BookRepository
import com.cecar.smartbook.utils.Constants
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

class BookRepositoryImpl : BookRepository {
    private val client = HttpClientProvider.client

    override suspend fun getBooks(nombre: String?, nivel: String?, tipo: Int?, edicion: String?): List<Book> {
        return client.get("${Constants.BASE_URL}${ApiRoutes.BOOKS}") {
            nombre?.let { parameter("Nombre", it) }
            nivel?.let { parameter("Nivel", it) }
            tipo?.let { parameter("Tipo", it) }
            edicion?.let { parameter("Edicion", it) }
        }.body()
    }

    override suspend fun getBookById(id: Int): Book {
        return client.get("${Constants.BASE_URL}${ApiRoutes.BOOKS}/$id").body()
    }

    override suspend fun createBook(
        nombre: String, nivel: String, tipo: Int, edicion: String,
        unidades: Int, lote: Int, valorCompra: Double, valorVentaPublico: Double
    ): String {
        return client.post("${Constants.BASE_URL}${ApiRoutes.BOOKS}") {
            contentType(ContentType.Application.Json)
            setBody(BookCreateRequest(nombre, nivel, tipo, edicion, unidades, lote, valorCompra, valorVentaPublico))
        }.body<Map<String, String>>()["message"] ?: "Libro registrado de forma exitosa"
    }

    override suspend fun updateBook(id: Int, nombre: String, nivel: String, tipo: Int, edicion: String): String {
        return client.put("${Constants.BASE_URL}${ApiRoutes.BOOKS}/$id") {
            contentType(ContentType.Application.Json)
            setBody(BookUpdateRequest(nombre, nivel, tipo, edicion))
        }.body<Map<String, String>>()["message"] ?: "Actualizado correctamente"
    }
}

@Serializable
data class BookCreateRequest(
    val nombre: String,
    val nivel: String,
    val tipo: Int,
    val edicion: String,
    val unidades: Int,
    val lote: Int,
    val valorCompra: Double,
    val valorVentaPublico: Double
)

@Serializable
data class BookUpdateRequest(
    val nombre: String,
    val nivel: String,
    val tipo: Int,
    val edicion: String
)
