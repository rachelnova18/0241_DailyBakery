package com.example.projectakhir.data.remote

import com.example.projectakhir.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {

    companion object {
        private val PUBLIC_AUTH_PATH_SUFFIXES = listOf(
            "/auth/login",
            "/auth/register",
            "/auth/refresh"
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Jangan menimpa header Authorization yang sudah diset manual (misalnya logout)
        // dan jangan mengirim token lama ke endpoint publik auth
        if (
            originalRequest.header("Authorization") != null ||
            PUBLIC_AUTH_PATH_SUFFIXES.any { path.endsWith(it) }
        ) {
            return chain.proceed(originalRequest)
        }

        val rawToken = runBlocking { sessionManager.getAccessToken() }?.trim().orEmpty()
        val cleanToken = if (rawToken.startsWith("Bearer ", ignoreCase = true)) {
            rawToken.substring(7).trim()
        } else {
            rawToken
        }

        val requestToProceed = if (cleanToken.isNotEmpty()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $cleanToken")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(requestToProceed)
    }
}