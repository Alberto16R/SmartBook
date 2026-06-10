package com.cecar.smartbook.domain.repository

import com.cecar.smartbook.domain.model.Income

interface IncomeRepository {
    suspend fun getIncomes(desde: String? = null, hasta: String? = null, lote: Int? = null, libroId: Int? = null): List<Income>
    suspend fun getIncomeById(id: Int): Income
    suspend fun createIncome(income: Income): Income
}
