package com.example.projectakhir.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.model.CreateOrderItemRequest
import com.example.projectakhir.data.model.OrderResponse
import com.example.projectakhir.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class CartItem(
    val idProduct: Int,
    val namaProduk: String,
    val harga: Double,
    val jumlah: Int
)

data class OrderUiState(
    val isLoading: Boolean = false,
    val orders: List<OrderResponse> = emptyList(),
    val cart: Map<Int, CartItem> = emptyMap(),
    val selectedScheduleId: Int? = null,
    val successMessage: String? = null,
    val errorMessage: String? = null
) {
    val totalCartItems: Int get() = cart.values.sumOf { it.jumlah }
    val totalCartPrice: Double get() = cart.values.sumOf { it.harga * it.jumlah }
}

class OrderViewModel(private val repository: OrderRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    fun selectSchedule(idSchedule: Int) {
        _uiState.update { it.copy(selectedScheduleId = idSchedule) }
    }

    fun addToCart(idProduct: Int, namaProduk: String, harga: Double) {
        _uiState.update { state ->
            val currentMap = state.cart.toMutableMap()
            val existing = currentMap[idProduct]
            if (existing != null) {
                currentMap[idProduct] = existing.copy(jumlah = existing.jumlah + 1)
            } else {
                currentMap[idProduct] = CartItem(idProduct, namaProduk, harga, 1)
            }
            state.copy(cart = currentMap)
        }
    }

    fun decrementCart(idProduct: Int) {
        _uiState.update { state ->
            val currentMap = state.cart.toMutableMap()
            val existing = currentMap[idProduct] ?: return@update state
            if (existing.jumlah > 1) {
                currentMap[idProduct] = existing.copy(jumlah = existing.jumlah - 1)
            } else {
                currentMap.remove(idProduct)
            }
            state.copy(cart = currentMap)
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(cart = emptyMap()) }
    }

    fun checkout(catatan: String?, onSuccess: () -> Unit = {}) {
        val scheduleId = _uiState.value.selectedScheduleId
        val cartItems = _uiState.value.cart.values.toList()

        if (scheduleId == null) {
            _uiState.update { it.copy(errorMessage = "Pilih jadwal PO terlebih dahulu") }
            return
        }
        if (cartItems.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Keranjang masih kosong") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val requestItems = cartItems.map { CreateOrderItemRequest(it.idProduct, it.jumlah) }
            val result = repository.createOrder(scheduleId, catatan?.ifBlank { null }, requestItems)

            result.fold(
                onSuccess = { order ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            cart = emptyMap(),
                            successMessage = "Pesanan ${order.kodeInvoice} berhasil dibuat!"
                        )
                    }
                    loadMyOrders()
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun loadMyOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getMyOrders().fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, orders = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun loadAllOrders(statusPesanan: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAllOrders(statusPesanan).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, orders = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun updateOrderStatus(idOrder: Int, statusPesanan: String, statusPembayaran: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.updateOrderStatus(idOrder, statusPesanan, statusPembayaran).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Status pesanan diperbarui ke $statusPesanan") }
                    loadAllOrders()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun uploadPaymentProof(context: Context, orderId: Int, imageUri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val tempFile = File(context.cacheDir, "bukti_${System.currentTimeMillis()}.jpg")
                tempFile.outputStream().use { output ->
                    inputStream?.copyTo(output)
                }
                inputStream?.close()

                repository.uploadPaymentProof(orderId, tempFile).fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Bukti bayar berhasil diunggah!"
                            )
                        }
                        loadMyOrders()
                    },
                    onFailure = { err ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = err.message ?: "Gagal mengunggah bukti bayar"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal membaca file gambar"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }

    class Factory(private val repository: OrderRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(OrderViewModel::class.java)) {
                return OrderViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}