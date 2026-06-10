package com.cecar.smartbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cecar.smartbook.data.repository.UserRepositoryImpl
import com.cecar.smartbook.domain.model.Profile
import com.cecar.smartbook.domain.model.User
import com.cecar.smartbook.domain.repository.UserRepository
import com.cecar.smartbook.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel : ViewModel() {

    private val repository: UserRepository = UserRepositoryImpl()

    private val _usersState = MutableStateFlow<UiState<List<User>>>(UiState.Idle)
    val usersState: StateFlow<UiState<List<User>>> = _usersState.asStateFlow()

    private val _profileState = MutableStateFlow<UiState<Profile>>(UiState.Idle)
    val profileState: StateFlow<UiState<Profile>> = _profileState.asStateFlow()

    private val _operationState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val operationState: StateFlow<UiState<String>> = _operationState.asStateFlow()

    fun loadUsers() {
        viewModelScope.launch {
            _usersState.value = UiState.Loading
            try {
                val users = repository.getUsers()
                _usersState.value = UiState.Success(users)
            } catch (e: Exception) {
                _usersState.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.value = UiState.Loading
            try {
                val profile = repository.getProfile()
                _profileState.value = UiState.Success(profile)
            } catch (e: Exception) {
                _profileState.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun createUser(
        identificacion: String,
        nombres: String,
        email: String,
        password: String,
        rol: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                val message = repository.createUser(identificacion, nombres, email, password, rol)
                _operationState.value = UiState.Success(message)
                loadUsers()
                onSuccess()
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.message ?: "Error al crear usuario")
            }
        }
    }

    fun updateUser(
        id: Int,
        nombres: String,
        email: String,
        rol: Int,
        activo: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                val message = repository.updateUser(id, nombres, email, rol, activo)
                _operationState.value = UiState.Success(message)
                loadUsers()
                onSuccess()
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.message ?: "Error al actualizar usuario")
            }
        }
    }

    fun changeUserStatus(id: Int) {
        viewModelScope.launch {
            try {
                repository.changeUserStatus(id)
                loadUsers()
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.message ?: "Error al cambiar estado")
            }
        }
    }

    fun resetOperationState() {
        _operationState.value = UiState.Idle
    }
}