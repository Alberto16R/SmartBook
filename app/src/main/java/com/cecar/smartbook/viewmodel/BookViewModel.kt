package com.cecar.smartbook.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cecar.smartbook.data.repository.BookRepositoryImpl
import com.cecar.smartbook.domain.model.Book
import com.cecar.smartbook.domain.repository.BookRepository
import com.cecar.smartbook.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookViewModel : ViewModel() {
    private val repository: BookRepository = BookRepositoryImpl()

    private val _booksState = MutableStateFlow<UiState<List<Book>>>(UiState.Idle)
    val booksState: StateFlow<UiState<List<Book>>> = _booksState.asStateFlow()

    private val _operationState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val operationState: StateFlow<UiState<String>> = _operationState.asStateFlow()

    fun loadBooks(nombre: String? = null, nivel: String? = null, tipo: Int? = null, edicion: String? = null) {
        viewModelScope.launch {
            _booksState.value = UiState.Loading
            try {
                val books = repository.getBooks(nombre, nivel, tipo, edicion)
                _booksState.value = UiState.Success(books)
            } catch (e: Exception) {
                _booksState.value = UiState.Error(e.message ?: "Error al cargar libros")
            }
        }
    }

    fun createBook(
        nombre: String, nivel: String, tipo: Int, edicion: String,
        unidades: Int, lote: Int, valorCompra: Double, valorVentaPublico: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                repository.createBook(nombre, nivel, tipo, edicion, unidades, lote, valorCompra, valorVentaPublico)
                _operationState.value = UiState.Success("Libro creado")
                loadBooks()
                onSuccess()
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.message ?: "Error al crear libro")
            }
        }
    }

    fun updateBook(id: Int, nombre: String, nivel: String, tipo: Int, edicion: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading
            try {
                repository.updateBook(id, nombre, nivel, tipo, edicion)
                _operationState.value = UiState.Success("Libro actualizado")
                loadBooks()
                onSuccess()
            } catch (e: Exception) {
                _operationState.value = UiState.Error(e.message ?: "Error al actualizar libro")
            }
        }
    }

    fun resetOperationState() {
        _operationState.value = UiState.Idle
    }
}
