package com.cecar.smartbook.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cecar.smartbook.data.remote.request.auth.LoginRequest
import com.cecar.smartbook.data.repository.AuthRepositoryImpl
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepositoryImpl()
    private val tokenManager = TokenManager(application)

    private val _loginState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val loginState: StateFlow<UiState<String>> = _loginState.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("Todos los campos son obligatorios")
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            try {
                val response = repository.login(LoginRequest(email = email, password = password))
                if (!response.token.isNullOrBlank()) {
                    tokenManager.saveToken(response.token)
                    _loginState.value = UiState.Success("Login exitoso")
                    onSuccess()
                } else {
                    _loginState.value = UiState.Error("Credenciales inválidas")
                }
            } catch (e: Exception) {
                _loginState.value = UiState.Error(e.message ?: "Error de conexión")
            }
        }
    }

    fun resetState() {
        _loginState.value = UiState.Idle
    }
}