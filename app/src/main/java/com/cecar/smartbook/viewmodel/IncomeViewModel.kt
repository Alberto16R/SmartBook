package com.cecar.smartbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cecar.smartbook.data.repository.IncomeRepositoryImpl
import com.cecar.smartbook.domain.model.Income
import com.cecar.smartbook.domain.repository.IncomeRepository
import com.cecar.smartbook.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IncomeViewModel : ViewModel() {
    private val repository: IncomeRepository = IncomeRepositoryImpl()

    private val _incomesState = MutableStateFlow<UiState<List<Income>>>(UiState.Idle)
    val incomesState: StateFlow<UiState<List<Income>>> = _incomesState.asStateFlow()

    private val _operationState = MutableStateFlow<UiState<Income>>(UiState.Idle)
    val operationState: StateFlow<UiState<Income>> = _operationState.asStateFlow()

    fun loadIncomes(desde: String? = null, hasta: String? = null, lote: Int? = null, libroId: Int? = null) {
        viewModelScope.launch {
            _incomesState.value = UiState.Loading
            try {
                val incomes = repository.getIncomes(desde, hasta, lote, libroId)
                _incomesState.value = UiState.Success(incomes)
            } catch (e: Exception) {
                _incomesState.value = UiState.Error(e.message ?: "Error al cargar ingresos")
            }
        }
    }

    fun createIncome(income: Income, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                val result = repository.createIncome(income)
                _operationState.value = UiState.Success(result)
                loadIncomes()
                onSuccess()
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.message ?: "Error al registrar ingreso")
            }
        }
    }
}
