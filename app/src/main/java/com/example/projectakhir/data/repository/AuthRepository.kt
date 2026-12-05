package com.example.projectakhir.data.repository

import com.example.projectakhir.data.local.SessionManager
import com.example.projectakhir.data.model.LoginRequest
import com.example.projectakhir.data.model.RegisterRequest
import com.example.projectakhir.data.remote.ApiService

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val response = apiService.login(LoginRequest(email = email, password = password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                // Sesuaikan nama field token & role jika DTO di User.kt memakai camelCase/snake_case
                val accessToken = body.accessToken
                val refreshToken = body.refreshToken
                val role = body.user.role
                sessionManager.saveSession(accessToken, refreshToken, role)
                Result.success(role)
            } else {
                val msg = if (response.code() == 401) {
                    "Email atau kata sandi salah"
                } else {
                    "Gagal masuk (${response.code()})"
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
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
                    namaLengkap = namaLengkap,
                    email = email,
                    password = password,
                    noHp = noHp
                )
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val msg = when (response.code()) {
                    409 -> "Email sudah terdaftar"
                    400 -> "Data pendaftaran tidak valid"
                    else -> "Registrasi gagal (${response.code()})"
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun logout() {
        try {
            val accessToken = sessionManager.getAccessToken()
            if (!accessToken.isNullOrBlank()) {
                apiService.logout(token = "Bearer $accessToken")
            }
        } catch (_: Exception) {
            // Tetap bersihkan sesi lokal meskipun server sedang offline
        } finally {
            sessionManager.clearSession()
        }
    }
}