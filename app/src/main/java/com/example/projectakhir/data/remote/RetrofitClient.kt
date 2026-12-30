package com.example.projectakhir.data.remote

import com.example.projectakhir.data.local.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Menggunakan 127.0.0.1 dengan adb reverse tcp:3000 tcp:3000 (alternatif emulator: http://10.0.2.2:3000/)
    const val BASE_URL = "http://127.0.0.1:3000/"

    fun create(sessionManager: SessionManager): ApiService {
        // Client terpisah tanpa interceptor untuk memanggil /api/auth/refresh
        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        val refreshApi = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .authenticator(
                TokenAuthenticator(sessionManager) { oldRefreshToken ->
                    val response = refreshApi.refreshToken(RefreshRequest(oldRefreshToken))
                    val body = response.body()
                    when {
                        response.isSuccessful && body != null -> {
                            val newAccess = body.accessToken.trim()
                            val newRefresh = body.refreshToken.trim()
                            if (newAccess.isNotEmpty() && newRefresh.isNotEmpty()) {
                                // Simpan pasangan token baru agar rotasi refresh_token backend tetap sinkron
                                sessionManager.updateTokens(newAccess, newRefresh)
                                newAccess
                            } else {
                                throw IOException("Data refresh token dari server tidak lengkap")
                            }
                        }
                        response.code() == 401 || response.code() == 403 -> null
                        else -> throw IOException("Gagal memperbarui sesi (${response.code()})")
                    }
                }
            )
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}