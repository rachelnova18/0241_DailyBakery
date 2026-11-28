package com.example.projectakhir.data.remote

import com.example.projectakhir.data.model.LoginRequest
import com.example.projectakhir.data.model.LoginResponse
import com.example.projectakhir.data.model.RegisterRequest
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class MessageResponse(
    val message: String
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class RefreshResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

interface ApiService {

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<MessageResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Body body: RefreshRequest
    ): Response<RefreshResponse>

    @POST("api/auth/logout")
    suspend fun logout(
        @Header("Authorization") token: String
    ): Response<MessageResponse>
}