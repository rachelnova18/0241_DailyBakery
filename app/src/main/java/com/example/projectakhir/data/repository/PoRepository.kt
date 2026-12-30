package com.example.projectakhir.data.repository

import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.PoScheduleRequest
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.Locale

class PoRepository(private val apiService: ApiService) {

    suspend fun getPoSchedules(
        status: String? = null,
        search: String? = null
    ): Result<List<PoSchedule>> {
        return try {
            val normalizedStatus = status
                ?.trim()
                ?.uppercase(Locale.ROOT)
                ?.takeIf { it.isNotEmpty() && it != "ALL" }
            val normalizedSearch = search
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
            val response = apiService.getPoSchedules(
                status = normalizedStatus,
                search = normalizedSearch
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Data jadwal PO dari server kosong"))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal memuat jadwal PO")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memproses data jadwal PO"))
        }
    }

    suspend fun createPoSchedule(request: PoScheduleRequest): Result<PoSchedule> {
        return try {
            val response = apiService.createPoSchedule(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Respons pembuatan jadwal PO kosong"))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal membuat jadwal PO")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memproses data jadwal PO"))
        }
    }

    suspend fun updatePoSchedule(id: Int, request: PoScheduleRequest): Result<PoSchedule> {
        return try {
            val response = apiService.updatePoSchedule(id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Respons pembaruan jadwal PO kosong"))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal memperbarui jadwal PO")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memproses data jadwal PO"))
        }
    }

    suspend fun deletePoSchedule(id: Int): Result<String> {
        return try {
            val response = apiService.deletePoSchedule(id)
            if (response.isSuccessful) {
                val msg = response.body()?.message?.takeIf { it.isNotBlank() }
                    ?: "Jadwal PO berhasil dihapus"
                Result.success(msg)
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal menghapus jadwal PO")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memproses penghapusan jadwal PO"))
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
            403 -> "Akses ditolak: fitur ini khusus Admin ($code)"
            404 -> "Jadwal PO tidak ditemukan ($code)"
            409 -> "$fallbackPrefix: data bentrok atau masih terkait pesanan ($code)"
            in 500..599 -> "Terjadi kesalahan pada server ($code)"
            else -> "$fallbackPrefix ($code)"
        }
    }
}