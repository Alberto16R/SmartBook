package com.cecar.smartbook.domain.repository

import com.cecar.smartbook.domain.model.Book

interface BookRepository {
    suspend fun getBooks(nombre: String? = null, nivel: String? = null, tipo: Int? = null, edicion: String? = null): List<Book>
    suspend fun getBookById(id: Int): Book
    suspend fun createBook(
        nombre: String,
        nivel: String,
        tipo: Int,
        edicion: String,
        unidades: Int,
        lote: Int,
        valorCompra: Double,
        valorVentaPublico: Double
    ): String
    suspend fun updateBook(id: Int, nombre: String, nivel: String, tipo: Int, edicion: String): String
}
