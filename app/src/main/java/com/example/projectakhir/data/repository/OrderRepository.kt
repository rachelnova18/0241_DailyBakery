package com.example.projectakhir.data.repository

import com.example.projectakhir.data.model.CreateOrderItemRequest
import com.example.projectakhir.data.model.CreateOrderRequest
import com.example.projectakhir.data.model.OrderResponse
import com.example.projectakhir.data.model.UpdateOrderStatusRequest
import com.example.projectakhir.data.remote.ApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File

class OrderRepository(private val apiService: ApiService) {

    private fun parseError(errorBody: String?, fallback: String): String {
        return try {
            JSONObject(errorBody ?: "").optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun createOrder(
        idSchedule: Int,
        catatan: String?,
        items: List<CreateOrderItemRequest>
    ): Result<OrderResponse> {
        return try {
            val response = apiService.createOrder(CreateOrderRequest(idSchedule, catatan, items))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal membuat pesanan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun getMyOrders(): Result<List<OrderResponse>> {
        return try {
            val response = apiService.getMyOrders()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal mengambil riwayat pesanan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun getAllOrders(statusPesanan: String? = null): Result<List<OrderResponse>> {
        return try {
            val response = apiService.getAllOrders(statusPesanan = statusPesanan)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal mengambil daftar pesanan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun updateOrderStatus(
        idOrder: Int,
        statusPesanan: String? = null,
        statusPembayaran: String? = null
    ): Result<OrderResponse> {
        return try {
            val response = apiService.updateOrderStatus(
                idOrder,
                UpdateOrderStatusRequest(statusPesanan, statusPembayaran)
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal mengubah status pesanan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }

    suspend fun uploadPaymentProof(orderId: Int, file: File): Result<OrderResponse> {
        return try {
            val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
            val multipartBody = MultipartBody.Part.createFormData("bukti_bayar", file.name, requestBody)
            val response = apiService.uploadPaymentProof(orderId, multipartBody)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal mengunggah bukti bayar")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Kesalahan jaringan: ${e.localizedMessage}"))
        }
    }
}