package com.cecar.smartbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cecar.smartbook.data.repository.InventoryRepositoryImpl
import com.cecar.smartbook.domain.model.Inventory
import com.cecar.smartbook.domain.repository.InventoryRepository
import com.cecar.smartbook.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InventoryViewModel : ViewModel() {
    private val repository: InventoryRepository = InventoryRepositoryImpl()

    private val _inventoryState = MutableStateFlow<UiState<List<Inventory>>>(UiState.Idle)
    val inventoryState: StateFlow<UiState<List<Inventory>>> = _inventoryState.asStateFlow()

    fun loadInventory(lote: Int? = null) {
        viewModelScope.launch {
            _inventoryState.value = UiState.Loading
            try {
                val inventory = repository.getInventory(lote)
                _inventoryState.value = UiState.Success(inventory)
            } catch (e: Exception) {
                _inventoryState.value = UiState.Error(e.message ?: "Error al cargar inventario")
            }
        }
    }
}
