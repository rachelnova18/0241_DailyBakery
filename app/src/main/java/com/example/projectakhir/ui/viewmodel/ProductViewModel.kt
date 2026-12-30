package com.example.projectakhir.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.model.Product
import com.example.projectakhir.data.remote.ProductRequest
import com.example.projectakhir.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val searchQuery: String = "",
    val selectedCategory: String = "ALL"
)

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    fun loadProducts(
        search: String = _uiState.value.searchQuery,
        kategori: String = _uiState.value.selectedCategory
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    searchQuery = search,
                    selectedCategory = kategori
                )
            }
            repository.getProducts(search = search, kategori = kategori)
                .onSuccess { list ->
                    _uiState.update { it.copy(products = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun createProduct(request: ProductRequest, onSuccess: () -> Unit = {}) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.createProduct(request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Produk berhasil ditambahkan") }
                    loadProducts()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun createProductWithPhoto(
        context: Context,
        request: ProductRequest,
        imageUri: Uri,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isLoading) return
        val appContext = context.applicationContext
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.createProductWithPhoto(appContext, request, imageUri)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Produk berhasil ditambahkan") }
                    loadProducts()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateProduct(id: Int, request: ProductRequest, onSuccess: () -> Unit = {}) {
        if (_uiState.value.isLoading) return
        if (id <= 0) {
            _uiState.update { it.copy(errorMessage = "ID produk tidak valid.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.updateProduct(id, request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Produk berhasil diperbarui") }
                    loadProducts()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateProductWithPhoto(
        context: Context,
        id: Int,
        request: ProductRequest,
        imageUri: Uri,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isLoading) return
        if (id <= 0) {
            _uiState.update { it.copy(errorMessage = "ID produk tidak valid.") }
            return
        }
        val appContext = context.applicationContext
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.updateProductWithPhoto(appContext, id, request, imageUri)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Produk berhasil diperbarui") }
                    loadProducts()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteProduct(id: Int) {
        if (_uiState.value.isLoading) return
        if (id <= 0) {
            _uiState.update { it.copy(errorMessage = "ID produk tidak valid.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.deleteProduct(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, successMessage = msg) }
                    loadProducts()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    class Factory(private val repository: ProductRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProductViewModel(repository) as T
        }
    }
}