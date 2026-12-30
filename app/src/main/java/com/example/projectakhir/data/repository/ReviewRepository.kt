package com.example.projectakhir.data.repository

import com.example.projectakhir.data.model.CreateReviewRequest
import com.example.projectakhir.data.model.ProductReviewsData
import com.example.projectakhir.data.model.ReviewItem
import com.example.projectakhir.data.model.UpdateReviewRequest
import com.example.projectakhir.data.remote.ApiService

class ReviewRepository(private val apiService: ApiService) {

    suspend fun getReviewsByProduct(
        productId: Int,
        rating: Int? = null,
        search: String? = null
    ): Result<ProductReviewsData> {
        return try {
            val response = apiService.getReviewsByProduct(productId, rating, search)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memuat ulasan (${response.code()})."))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server."))
        }
    }

    suspend fun createReview(
        orderId: Int,
        productId: Int,
        rating: Int,
        comment: String
    ): Result<ReviewItem?> {
        return try {
            val response = apiService.createReview(
                CreateReviewRequest(
                    idOrder = orderId,
                    idProduct = productId,
                    rating = rating,
                    komentar = comment
                )
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.data)
            } else {
                val msg = when (response.code()) {
                    400 -> "Ulasan hanya bisa diberikan untuk pesanan yang sudah SELESAI."
                    404 -> "Pesanan tidak ditemukan."
                    409 -> "Kamu sudah mengulas produk ini pada pesanan tersebut."
                    else -> "Gagal mengirim ulasan (${response.code()})."
                }
                Result.failure(Exception(msg))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server."))
        }
    }

    suspend fun updateReview(reviewId: Int, rating: Int, comment: String): Result<ReviewItem?> {
        return try {
            val response = apiService.updateReview(
                reviewId,
                UpdateReviewRequest(rating = rating, komentar = comment)
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.data)
            } else {
                val msg = when (response.code()) {
                    403 -> "Kamu hanya dapat mengubah ulasan milikmu sendiri."
                    404 -> "Ulasan tidak ditemukan."
                    else -> "Gagal memperbarui ulasan (${response.code()})."
                }
                Result.failure(Exception(msg))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server."))
        }
    }

    suspend fun deleteReview(reviewId: Int): Result<String> {
        return try {
            val response = apiService.deleteReview(reviewId)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Ulasan berhasil dihapus.")
            } else {
                val msg = when (response.code()) {
                    403 -> "Tidak memiliki izin untuk menghapus ulasan ini."
                    404 -> "Ulasan tidak ditemukan."
                    else -> "Gagal menghapus ulasan (${response.code()})."
                }
                Result.failure(Exception(msg))
            }
        } catch (_: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server."))
        }
    }
}