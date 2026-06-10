package com.cecar.smartbook.domain.repository

import com.cecar.smartbook.domain.model.Sale

interface SaleRepository {
    suspend fun getSales(): List<Sale>
    suspend fun getSaleById(id: Int): Sale
    suspend fun createSale(sale: Sale): String
}
