package com.example.projectakhir.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.Locale

private val Context.dataStore by preferencesDataStore(name = "dailybakery_session")

class SessionManager(context: Context) {

    private val appContext = context.applicationContext

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val USER_ROLE = stringPreferencesKey("role")
        private val USER_ID = intPreferencesKey("user_id")
        private val USER_NAME = stringPreferencesKey("user_name")
    }

    private val safeData = appContext.dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    val accessTokenFlow: Flow<String?> = safeData.map { it[ACCESS_TOKEN] }
    val refreshTokenFlow: Flow<String?> = safeData.map { it[REFRESH_TOKEN] }
    val userRoleFlow: Flow<String?> = safeData.map { it[USER_ROLE] }
    val userIdFlow: Flow<Int> = safeData.map { it[USER_ID] ?: 0 }
    val userNameFlow: Flow<String> = safeData.map { it[USER_NAME] ?: "" }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        role: String,
        userId: Int = 0,
        userName: String = ""
    ) {
        appContext.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = accessToken.trim()
            prefs[REFRESH_TOKEN] = refreshToken.trim()
            prefs[USER_ROLE] = role.trim().uppercase(Locale.ROOT)
            prefs[USER_ID] = userId.coerceAtLeast(0)
            prefs[USER_NAME] = userName.trim()
        }
    }

    suspend fun updateAccessToken(newAccessToken: String) {
        appContext.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = newAccessToken.trim()
        }
    }

    suspend fun updateTokens(newAccessToken: String, newRefreshToken: String) {
        appContext.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = newAccessToken.trim()
            prefs[REFRESH_TOKEN] = newRefreshToken.trim()
        }
    }

    suspend fun getAccessToken(): String? = safeData.first()[ACCESS_TOKEN]
    suspend fun getRefreshToken(): String? = safeData.first()[REFRESH_TOKEN]
    suspend fun getRole(): String? = safeData.first()[USER_ROLE]
    suspend fun getUserId(): Int = safeData.first()[USER_ID] ?: 0
    suspend fun getUserName(): String = safeData.first()[USER_NAME] ?: ""

    suspend fun clearSession() {
        appContext.dataStore.edit { it.clear() }
    }
}