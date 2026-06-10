package com.cecar.smartbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cecar.smartbook.data.repository.DashboardRepositoryImpl
import com.cecar.smartbook.domain.model.Dashboard
import com.cecar.smartbook.domain.repository.DashboardRepository
import com.cecar.smartbook.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {

    private val repository: DashboardRepository = DashboardRepositoryImpl()

    private val _uiState = MutableStateFlow<UiState<Dashboard>>(UiState.Idle)
    val uiState: StateFlow<UiState<Dashboard>> = _uiState.asStateFlow()

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val data = repository.getDashboard()
                _uiState.value = UiState.Success(data)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Error al cargar dashboard")
            }
        }
    }
}