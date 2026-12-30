package com.example.projectakhir.data.repository

import com.example.projectakhir.data.model.CreateOrderItemRequest
import com.example.projectakhir.data.model.CreateOrderRequest
import com.example.projectakhir.data.model.OrderResponse
import com.example.projectakhir.data.model.UpdateOrderStatusRequest
import com.example.projectakhir.data.remote.ApiService
import kotlinx.coroutines.CancellationException
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import retrofit2.Response
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.Locale

class OrderRepository(private val apiService: ApiService) {

    companion object {
        private const val MAX_PAYMENT_PROOF_BYTES = 2L * 1024L * 1024L // Maksimal 2 MB (SRS Bab 5.1)
    }

    suspend fun createOrder(
        idSchedule: Int,
        catatan: String?,
        items: List<CreateOrderItemRequest>
    ): Result<OrderResponse> {
        return try {
            val response = apiService.createOrder(CreateOrderRequest(idSchedule, catatan, items))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Respons pembuatan pesanan kosong"))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal membuat pesanan")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memproses pesanan"))
        }
    }

    suspend fun getMyOrders(): Result<List<OrderResponse>> {
        return try {
            val response = apiService.getMyOrders()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Data riwayat pesanan dari server kosong"))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal mengambil riwayat pesanan")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memuat riwayat pesanan"))
        }
    }

    suspend fun getAllOrders(statusPesanan: String? = null): Result<List<OrderResponse>> {
        return try {
            val normalizedStatus = statusPesanan
                ?.trim()
                ?.uppercase(Locale.ROOT)
                ?.takeIf { it.isNotEmpty() && it != "ALL" }
            val response = apiService.getAllOrders(statusPesanan = normalizedStatus)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Data daftar pesanan dari server kosong"))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal mengambil daftar pesanan")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memuat daftar pesanan"))
        }
    }

    suspend fun updateOrderStatus(
        idOrder: Int,
        statusPesanan: String? = null,
        statusPembayaran: String? = null
    ): Result<OrderResponse> {
        return try {
            val normalizedOrderStatus = statusPesanan?.trim()?.uppercase(Locale.ROOT)?.ifBlank { null }
            val normalizedPaymentStatus = statusPembayaran?.trim()?.uppercase(Locale.ROOT)?.ifBlank { null }
            val response = apiService.updateOrderStatus(
                idOrder,
                UpdateOrderStatusRequest(normalizedOrderStatus, normalizedPaymentStatus)
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Respons pembaruan status pesanan kosong"))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal mengubah status pesanan")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memperbarui status pesanan"))
        }
    }

    suspend fun uploadPaymentProof(orderId: Int, file: File): Result<OrderResponse> {
        if (!file.exists() || !file.isFile || file.length() <= 0L) {
            return Result.failure(Exception("File gambar kosong atau tidak valid"))
        }
        if (file.length() > MAX_PAYMENT_PROOF_BYTES) {
            return Result.failure(Exception("Ukuran bukti bayar maksimal 2 MB"))
        }
        val mimeType = resolveImageMimeType(file)
            ?: return Result.failure(Exception("Format bukti bayar harus berupa gambar JPG, PNG, atau WEBP"))

        return try {
            val requestBody = file.asRequestBody(mimeType.toMediaTypeOrNull())
            val multipartBody = MultipartBody.Part.createFormData("bukti_bayar", file.name, requestBody)
            val response = apiService.uploadPaymentProof(orderId, multipartBody)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Respons unggah bukti bayar kosong"))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal mengunggah bukti bayar")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Unggah bukti bayar melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat mengunggah bukti bayar"))
        }
    }

    private fun resolveImageMimeType(file: File): String? {
        return when (file.extension.lowercase(Locale.ROOT)) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> null
        }
    }

    private fun extractErrorMessage(response: Response<*>, fallbackPrefix: String): String {
        val code = response.code()
        val parsedMessage = try {
            val raw = response.errorBody()?.string()?.trim().orEmpty()
            if (raw.startsWith("{")) {
                val json = JSONObject(raw)
                when {
                    !json.isNull("message") -> json.optString("message").trim()
                    !json.isNull("error") -> json.optString("error").trim()
                    else -> ""
                }
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }

        if (parsedMessage.isNotBlank()) {
            return parsedMessage
        }

        return when (code) {
            400 -> "$fallbackPrefix: data tidak valid ($code)"
            401 -> "Sesi login berakhir, silakan masuk kembali ($code)"
            403 -> "Akses ditolak ($code)"
            404 -> "Pesanan tidak ditemukan ($code)"
            409 -> "$fallbackPrefix: konflik status atau kuota PO ($code)"
            413 -> "Ukuran file bukti bayar maksimal 2 MB ($code)"
            in 500..599 -> "Terjadi kesalahan pada server ($code)"
            else -> "$fallbackPrefix ($code)"
        }
    }
}