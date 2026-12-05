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
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null

        val refreshToken = runBlocking { sessionManager.getRefreshToken() } ?: return null
        val newAccessToken = runBlocking { onRefreshToken(refreshToken) }

        return if (!newAccessToken.isNullOrBlank()) {
            runBlocking { sessionManager.updateAccessToken(newAccessToken) }
            response.request().newBuilder()
                .header("Authorization", "Bearer $newAccessToken")
                .build()
        } else {
            runBlocking { sessionManager.clearSession() }
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse()
        while (prior != null) {
            count++
            prior = prior.priorResponse()
        }
        return count
    }
}