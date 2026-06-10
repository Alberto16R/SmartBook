package com.cecar.smartbook.domain.repository

import com.cecar.smartbook.domain.model.Lot

interface LotRepository {
    suspend fun getLots(): List<Lot>
    suspend fun createLot(lote: Int): String
}
