package com.example.projectakhir.data.remote

import com.example.projectakhir.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val onRefreshToken: suspend (String) -> String?
) : Authenticator {

    companion object {
        private val refreshLock = Any()
        private val SKIP_REFRESH_PATH_SUFFIXES = listOf(
            "/auth/login",
            "/auth/register",
            "/auth/refresh",
            "/auth/logout"
        )
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null

        val path = response.request.url.encodedPath
        if (SKIP_REFRESH_PATH_SUFFIXES.any { path.endsWith(it) }) {
            return null
        }

        val failedAuthHeader = response.request.header("Authorization")?.trim()
        if (failedAuthHeader.isNullOrBlank()) {
            return null
        }
        val failedToken = failedAuthHeader.stripBearerPrefix()

        synchronized(refreshLock) {
            val latestAccessToken = runBlocking { sessionManager.getAccessToken() }
                ?.trim()
                ?.stripBearerPrefix()

            // Jika request paralel lain sudah berhasil memperbarui token, langsung pakai ulang
            if (!latestAccessToken.isNullOrBlank() && latestAccessToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $latestAccessToken")
                    .build()
            }

            val refreshToken = runBlocking { sessionManager.getRefreshToken() }
                ?.trim()
                ?.stripBearerPrefix()
            if (refreshToken.isNullOrBlank()) {
                return null
            }

            val newAccessToken = try {
                runBlocking { onRefreshToken(refreshToken) }
                    ?.trim()
                    ?.stripBearerPrefix()
            } catch (_: Exception) {
                // Error jaringan/server sementara: hentikan retry tanpa menghapus sesi lokal
                return null
            }

            return if (!newAccessToken.isNullOrBlank()) {
                runBlocking { sessionManager.updateAccessToken(newAccessToken) }
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccessToken")
                    .build()
            } else {
                val stillSameRefresh = runBlocking { sessionManager.getRefreshToken() }
                    ?.trim()
                    ?.stripBearerPrefix() == refreshToken
                if (stillSameRefresh) {
                    runBlocking { sessionManager.clearSession() }
                }
                null
            }
        }
    }

    private fun String.stripBearerPrefix(): String {
        return if (startsWith("Bearer ", ignoreCase = true)) {
            substring(7).trim()
        } else {
            trim()
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}