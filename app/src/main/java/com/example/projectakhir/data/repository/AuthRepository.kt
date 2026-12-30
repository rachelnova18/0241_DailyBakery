package com.example.projectakhir.data.repository

import com.example.projectakhir.data.local.SessionManager
import com.example.projectakhir.data.model.LoginRequest
import com.example.projectakhir.data.model.RegisterRequest
import com.example.projectakhir.data.remote.ApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.Locale

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val cleanEmail = email.trim().lowercase(Locale.ROOT)
            val response = apiService.login(LoginRequest(email = cleanEmail, password = password))
            val body = response.body()
            val user = body?.user
            if (response.isSuccessful && body != null && user != null) {
                val accessToken = body.accessToken.trim()
                val refreshToken = body.refreshToken.trim()
                val role = user.role.trim().uppercase(Locale.ROOT)
                val userId = user.idUser
                val userName = user.namaLengkap.trim()

                if (accessToken.isBlank() || refreshToken.isBlank() || role.isBlank() || userId <= 0) {
                    return Result.failure(Exception("Data sesi dari server tidak lengkap"))
                }

                sessionManager.saveSession(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    role = role,
                    userId = userId,
                    userName = userName
                )
                Result.success(role)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Respons login dari server kosong"))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal masuk")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memproses login"))
        }
    }

    suspend fun register(
        namaLengkap: String,
        email: String,
        password: String,
        noHp: String
    ): Result<Unit> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    namaLengkap = namaLengkap.trim(),
                    email = email.trim().lowercase(Locale.ROOT),
                    password = password,
                    noHp = noHp.trim()
                )
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Registrasi gagal")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi Anda."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memproses pendaftaran"))
        }
    }

    suspend fun logout() {
        try {
            val rawToken = sessionManager.getAccessToken()?.trim().orEmpty()
            if (rawToken.isNotEmpty()) {
                val authHeader = if (rawToken.startsWith("Bearer ", ignoreCase = true)) {
                    rawToken
                } else {
                    "Bearer $rawToken"
                }
                apiService.logout(token = authHeader)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Tetap bersihkan sesi lokal meskipun server sedang offline
        } finally {
            withContext(NonCancellable) {
                sessionManager.clearSession()
            }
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
            401 -> "Email atau kata sandi salah"
            403 -> "Akses ditolak ($code)"
            409 -> "Email sudah terdaftar"
            in 500..599 -> "Terjadi kesalahan pada server ($code)"
            else -> "$fallbackPrefix ($code)"
        }
    }
}