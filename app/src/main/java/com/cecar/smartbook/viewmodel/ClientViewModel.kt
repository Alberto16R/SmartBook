package com.cecar.smartbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cecar.smartbook.data.repository.ClientRepositoryImpl
import com.cecar.smartbook.domain.model.Client
import com.cecar.smartbook.domain.repository.ClientRepository
import com.cecar.smartbook.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClientViewModel : ViewModel() {
    private val repository: ClientRepository = ClientRepositoryImpl()

    private val _clientsState = MutableStateFlow<UiState<List<Client>>>(UiState.Idle)
    val clientsState: StateFlow<UiState<List<Client>>> = _clientsState.asStateFlow()

    private val _operationState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val operationState: StateFlow<UiState<String>> = _operationState.asStateFlow()

    fun loadClients(nombres: String? = null) {
        viewModelScope.launch {
            _clientsState.value = UiState.Loading
            try {
                val clients = repository.getClients(nombres).sortedBy { it.nombres }
                _clientsState.value = UiState.Success(clients)
            } catch (e: Exception) {
                _clientsState.value = UiState.Error(e.message ?: "Error al cargar clientes")
            }
        }
    }

    fun createClient(client: Client, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                repository.createClient(client)
                _operationState.value = UiState.Success("Cliente creado")
                loadClients()
                onSuccess()
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.message ?: "Error al crear cliente")
            }
        }
    }

    fun updateClient(identificacion: String, client: Client, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                repository.updateClient(identificacion, client)
                _operationState.value = UiState.Success("Cliente actualizado")
                loadClients()
                onSuccess()
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.message ?: "Error al actualizar cliente")
            }
        }
    }

    fun resetOperationState() {
        _operationState.value = UiState.Idle
    }
}
