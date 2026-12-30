package com.example.projectakhir.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.model.CreateOrderItemRequest
import com.example.projectakhir.data.model.OrderResponse
import com.example.projectakhir.data.repository.OrderRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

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

    companion object {
        private const val MAX_PAYMENT_PROOF_BYTES = 2L * 1024L * 1024L // Maksimal 2 MB (SRS Bab 5.1)
        private val ALLOWED_ORDER_STATUSES = setOf(
            "MENUNGGU_BAYAR",
            "DIPROSES",
            "SIAP_DIAMBIL",
            "SELESAI",
            "DIBATALKAN"
        )
        private val ALLOWED_PAYMENT_STATUSES = setOf(
            "BELUM_BAYAR",
            "MENUNGGU_VERIFIKASI",
            "TERVERIFIKASI",
            "DITOLAK"
        )
    }

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()
    fun selectSchedule(idSchedule: Int) {
        if (idSchedule <= 0) {
            _uiState.update { it.copy(errorMessage = "Jadwal PO tidak valid") }
            return
        }
        _uiState.update { it.copy(selectedScheduleId = idSchedule, errorMessage = null) }
    }

    fun addToCart(
        idProduct: Int,
        namaProduk: String,
        harga: Double,
        maxTotalItems: Int? = null
    ) {
        if (idProduct <= 0 || namaProduk.isBlank() || harga <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Data produk tidak valid") }
            return
        }

        _uiState.update { state ->
            if (maxTotalItems != null && state.totalCartItems >= maxTotalItems) {
                val msg = if (maxTotalItems <= 0) {
                    "Kuota jadwal PO yang aktif sudah penuh"
                } else {
                    "Jumlah item mencapai batas sisa kuota PO ($maxTotalItems slot)"
                }
                return@update state.copy(errorMessage = msg)
            }

            val currentMap = state.cart.toMutableMap()
            val existing = currentMap[idProduct]
            if (existing != null) {
                currentMap[idProduct] = existing.copy(jumlah = existing.jumlah + 1)
            } else {
                currentMap[idProduct] = CartItem(idProduct, namaProduk, harga, 1)
            }
            state.copy(cart = currentMap, errorMessage = null)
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
            state.copy(cart = currentMap, errorMessage = null)
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(cart = emptyMap()) }
    }

    fun checkout(
        catatan: String?,
        maxQuota: Int? = null,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isLoading) return

        val scheduleId = _uiState.value.selectedScheduleId
        val cartItems = _uiState.value.cart.values.toList()
        val totalItems = cartItems.sumOf { it.jumlah }

        if (scheduleId == null || scheduleId <= 0) {
            _uiState.update { it.copy(errorMessage = "Pilih jadwal PO terlebih dahulu") }
            return
        }
        if (cartItems.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Keranjang masih kosong") }
            return
        }
        if (cartItems.any { it.jumlah <= 0 || it.harga <= 0.0 }) {
            _uiState.update {
                it.copy(errorMessage = "Terdapat item keranjang dengan jumlah atau harga tidak valid")
            }
            return
        }
        if (maxQuota != null && totalItems > maxQuota) {
            _uiState.update {
                it.copy(errorMessage = "Total item ($totalItems) melebihi sisa kuota PO ($maxQuota slot)")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val requestItems = cartItems.map { CreateOrderItemRequest(it.idProduct, it.jumlah) }
            val cleanCatatan = catatan?.trim()?.ifBlank { null }
            val result = repository.createOrder(scheduleId, cleanCatatan, requestItems)

            result.fold(
                onSuccess = { order ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            cart = emptyMap(),
                            selectedScheduleId = null,
                            successMessage = "Pesanan ${order.kodeInvoice} berhasil dibuat!"
                        )
                    }
                    loadMyOrders()
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal membuat pesanan"
                        )
                    }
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
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat riwayat pesanan"
                        )
                    }
                }
            )
        }
    }

    fun loadAllOrders(statusPesanan: String? = null) {
        val cleanStatus = statusPesanan?.trim()?.ifBlank { null }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAllOrders(cleanStatus).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, orders = list) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat daftar pesanan"
                        )
                    }
                }
            )
        }
    }

    fun updateOrderStatus(idOrder: Int, statusPesanan: String, statusPembayaran: String? = null) {
        if (_uiState.value.isLoading) return

        val normalizedOrderStatus = statusPesanan.trim().uppercase(Locale.ROOT)
        val normalizedPaymentStatus = statusPembayaran?.trim()?.uppercase(Locale.ROOT)?.ifBlank { null }

        if (idOrder <= 0) {
            _uiState.update { it.copy(errorMessage = "ID pesanan tidak valid") }
            return
        }
        if (normalizedOrderStatus !in ALLOWED_ORDER_STATUSES) {
            _uiState.update { it.copy(errorMessage = "Status pesanan tidak valid") }
            return
        }
        if (normalizedPaymentStatus != null && normalizedPaymentStatus !in ALLOWED_PAYMENT_STATUSES) {
            _uiState.update { it.copy(errorMessage = "Status pembayaran tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.updateOrderStatus(idOrder, normalizedOrderStatus, normalizedPaymentStatus).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Status pesanan diperbarui ke $normalizedOrderStatus"
                        )
                    }
                    loadAllOrders()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memperbarui status pesanan"
                        )
                    }
                }
            )
        }
    }

    fun uploadPaymentProof(context: Context, orderId: Int, imageUri: Uri) {
        if (_uiState.value.isLoading) return

        if (orderId <= 0) {
            _uiState.update { it.copy(errorMessage = "ID pesanan tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            var tempFile: File? = null
            try {
                val contentResolver = context.contentResolver
                val rawMime = contentResolver.getType(imageUri)?.lowercase(Locale.ROOT)
                val displayName = queryDisplayName(context, imageUri)
                val extension = resolveAllowedImageExtension(rawMime, displayName, imageUri)
                if (extension == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Format bukti bayar harus berupa gambar JPG, PNG, atau WEBP"
                        )
                    }
                    return@launch
                }

                val reportedSize = queryFileSize(context, imageUri)
                if (reportedSize != null && reportedSize <= 0L) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "File gambar kosong atau tidak valid"
                        )
                    }
                    return@launch
                }
                if (reportedSize != null && reportedSize > MAX_PAYMENT_PROOF_BYTES) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Ukuran bukti bayar maksimal 2 MB"
                        )
                    }
                    return@launch
                }

                val inputStream = contentResolver.openInputStream(imageUri)
                if (inputStream == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "File gambar tidak dapat dibuka"
                        )
                    }
                    return@launch
                }

                val createdFile = File(context.cacheDir, "bukti_${System.currentTimeMillis()}.$extension")
                tempFile = createdFile
                var totalBytes = 0L
                val buffer = ByteArray(8 * 1024)
                var exceededLimit = false

                inputStream.use { input ->
                    createdFile.outputStream().use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            totalBytes += read
                            if (totalBytes > MAX_PAYMENT_PROOF_BYTES) {
                                exceededLimit = true
                                break
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                }

                if (exceededLimit) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Ukuran bukti bayar maksimal 2 MB"
                        )
                    }
                    return@launch
                }

                if (totalBytes == 0L) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "File gambar kosong atau tidak valid"
                        )
                    }
                    return@launch
                }

                repository.uploadPaymentProof(orderId, createdFile).fold(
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
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal membaca file gambar"
                    )
                }
            } finally {
                tempFile?.delete()
            }
        }
    }

    private fun resolveAllowedImageExtension(
        mimeType: String?,
        displayName: String?,
        uri: Uri
    ): String? {
        if (mimeType != null) {
            return when (mimeType) {
                "image/jpeg", "image/jpg" -> "jpg"
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> null
            }
        }
        val extFromName = displayName?.substringAfterLast('.', "")?.lowercase(Locale.ROOT)
        val extFromPath = uri.lastPathSegment?.substringAfterLast('.', "")?.lowercase(Locale.ROOT)
        val candidate = extFromName?.takeIf { it.isNotBlank() } ?: extFromPath
        return when (candidate) {
            "jpg", "jpeg" -> "jpg"
            "png" -> "png"
            "webp" -> "webp"
            else -> null
        }
    }

    private fun queryFileSize(context: Context, uri: Uri): Long? {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (index != -1 && cursor.moveToFirst() && !cursor.isNull(index)) {
                    cursor.getLong(index)
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1 && cursor.moveToFirst() && !cursor.isNull(index)) {
                    cursor.getString(index)
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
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