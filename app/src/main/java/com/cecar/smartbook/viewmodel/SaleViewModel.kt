package com.cecar.smartbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cecar.smartbook.data.repository.SaleRepositoryImpl
import com.cecar.smartbook.domain.model.Sale
import com.cecar.smartbook.domain.repository.SaleRepository
import com.cecar.smartbook.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SaleViewModel : ViewModel() {
    private val repository: SaleRepository = SaleRepositoryImpl()

    private val _salesState = MutableStateFlow<UiState<List<Sale>>>(UiState.Idle)
    val salesState: StateFlow<UiState<List<Sale>>> = _salesState.asStateFlow()

    private val _operationState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val operationState: StateFlow<UiState<String>> = _operationState.asStateFlow()

    fun loadSales() {
        viewModelScope.launch {
            _salesState.value = UiState.Loading
            try {
                val sales = repository.getSales()
                _salesState.value = UiState.Success(sales)
            } catch (e: Exception) {
                _salesState.value = UiState.Error(e.message ?: "Error al cargar ventas")
            }
        }
    }

    fun createSale(sale: Sale, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            
            val saleToCreate = if (sale.numeroComprobante.isNullOrBlank()) {
                sale.copy(numeroComprobante = (100000..999999).random().toString())
            } else {
                sale
            }

            var attempt = 0
            var success = false
            var lastMessage = ""

            while (attempt < 3 && !success) {
                try {
                    val message = repository.createSale(saleToCreate)
                    if (message.contains("éxito", ignoreCase = true)) {
                        _operationState.value = UiState.Success(message)
                        loadSales()
                        onSuccess()
                        success = true
                    } else {
                        lastMessage = message
                        attempt++
                    }
                } catch (e: Exception) {
                    lastMessage = e.message ?: "Error al crear venta"
                    attempt++
                }
            }

            if (!success) {
                _operationState.value = UiState.Error(lastMessage)
            }
        }
    }

    fun resetOperationState() {
        _operationState.value = UiState.Idle
    }
}
