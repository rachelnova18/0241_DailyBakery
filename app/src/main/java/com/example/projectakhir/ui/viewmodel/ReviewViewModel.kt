package com.example.projectakhir.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.model.ReviewItem
import com.example.projectakhir.data.repository.ReviewRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(
    val isLoading: Boolean = false,
    val loadedProductId: Int? = null,
    val averageRating: Double = 0.0,
    val totalReviews: Int = 0,
    val reviews: List<ReviewItem> = emptyList(),
    val selectedRatingFilter: Int? = null,
    val searchQuery: String = "",
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class ReviewViewModel(private val repository: ReviewRepository) : ViewModel() {

    companion object {
        private const val MAX_COMMENT_LENGTH = 500
        private const val MAX_SEARCH_LENGTH = 100
    }

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadProductReviews(
        productId: Int,
        rating: Int? = _uiState.value.selectedRatingFilter,
        search: String = _uiState.value.searchQuery
    ) {
        if (productId <= 0) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "ID produk tidak valid") }
            return
        }
        if (rating != null && rating !in 1..5) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Filter rating harus antara 1 sampai 5") }
            return
        }
        val cleanSearch = search.trim()
        if (cleanSearch.length > MAX_SEARCH_LENGTH) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Kata kunci pencarian maksimal $MAX_SEARCH_LENGTH karakter"
                )
            }
            return
        }

        val isSwitchingProduct = _uiState.value.loadedProductId != productId
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadedProductId = productId,
                    averageRating = if (isSwitchingProduct) 0.0 else it.averageRating,
                    totalReviews = if (isSwitchingProduct) 0 else it.totalReviews,
                    reviews = if (isSwitchingProduct) emptyList() else it.reviews,
                    selectedRatingFilter = rating,
                    searchQuery = search,
                    errorMessage = null
                )
            }
            val result = repository.getReviewsByProduct(
                productId = productId,
                rating = rating,
                search = cleanSearch.ifBlank { null }
            )
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadedProductId = productId,
                        averageRating = data.averageRating,
                        totalReviews = data.totalReviews,
                        reviews = data.reviews
                    )
                }
            }.onFailure { err ->
                if (err is CancellationException) throw err
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat ulasan produk"
                    )
                }
            }
        }
    }

    fun submitReview(
        orderId: Int,
        productId: Int,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isLoading) return

        val cleanComment = comment.trim()
        if (orderId <= 0 || productId <= 0) {
            _uiState.update { it.copy(errorMessage = "ID pesanan atau produk tidak valid") }
            return
        }
        if (rating !in 1..5) {
            _uiState.update { it.copy(errorMessage = "Rating harus antara 1 sampai 5 bintang") }
            return
        }
        if (cleanComment.length > MAX_COMMENT_LENGTH) {
            _uiState.update { it.copy(errorMessage = "Komentar maksimal $MAX_COMMENT_LENGTH karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = repository.createReview(orderId, productId, rating, cleanComment)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, successMessage = "Ulasan berhasil dikirim!") }
                onSuccess()
            }.onFailure { err ->
                if (err is CancellationException) throw err
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal mengirim ulasan"
                    )
                }
            }
        }
    }

    fun updateReview(
        reviewId: Int,
        productId: Int,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit = {}
    ) {
        if (_uiState.value.isLoading) return

        val cleanComment = comment.trim()
        if (reviewId <= 0 || productId <= 0) {
            _uiState.update { it.copy(errorMessage = "ID ulasan atau produk tidak valid") }
            return
        }
        if (rating !in 1..5) {
            _uiState.update { it.copy(errorMessage = "Rating harus antara 1 sampai 5 bintang") }
            return
        }
        if (cleanComment.length > MAX_COMMENT_LENGTH) {
            _uiState.update { it.copy(errorMessage = "Komentar maksimal $MAX_COMMENT_LENGTH karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = repository.updateReview(reviewId, rating, cleanComment)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, successMessage = "Ulasan berhasil diperbarui!") }
                onSuccess()
                loadProductReviews(productId)
            }.onFailure { err ->
                if (err is CancellationException) throw err
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memperbarui ulasan"
                    )
                }
            }
        }
    }

    fun deleteReview(reviewId: Int, productId: Int) {
        if (_uiState.value.isLoading) return

        if (reviewId <= 0 || productId <= 0) {
            _uiState.update { it.copy(errorMessage = "ID ulasan atau produk tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = repository.deleteReview(reviewId)
            result.onSuccess { msg ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = msg.ifBlank { "Ulasan berhasil dihapus." }
                    )
                }
                loadProductReviews(productId)
            }.onFailure { err ->
                if (err is CancellationException) throw err
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal menghapus ulasan"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }

    class Factory(private val repository: ReviewRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ReviewViewModel::class.java)) {
                return ReviewViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}