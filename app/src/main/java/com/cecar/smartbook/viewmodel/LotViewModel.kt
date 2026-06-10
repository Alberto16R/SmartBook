package com.cecar.smartbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cecar.smartbook.data.repository.LotRepositoryImpl
import com.cecar.smartbook.domain.model.Lot
import com.cecar.smartbook.domain.repository.LotRepository
import com.cecar.smartbook.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LotViewModel : ViewModel() {
    private val repository: LotRepository = LotRepositoryImpl()

    private val _lotsState = MutableStateFlow<UiState<List<Lot>>>(UiState.Idle)
    val lotsState: StateFlow<UiState<List<Lot>>> = _lotsState.asStateFlow()

    private val _operationState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val operationState: StateFlow<UiState<String>> = _operationState.asStateFlow()

    fun loadLots() {
        viewModelScope.launch {
            _lotsState.value = UiState.Loading
            try {
                val lots = repository.getLots()
                _lotsState.value = UiState.Success(lots)
            } catch (e: Exception) {
                _lotsState.value = UiState.Error(e.message ?: "Error al cargar lotes")
            }
        }
    }

    fun createLot(lote: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                repository.createLot(lote)
                _operationState.value = UiState.Success("Lote creado")
                loadLots()
                onSuccess()
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.message ?: "Error al crear lote")
            }
        }
    }
}
