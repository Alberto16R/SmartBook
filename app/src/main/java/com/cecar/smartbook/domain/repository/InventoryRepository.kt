package com.cecar.smartbook.domain.repository

import com.cecar.smartbook.domain.model.Inventory

interface InventoryRepository {
    suspend fun getInventory(lote: Int? = null): List<Inventory>
}
