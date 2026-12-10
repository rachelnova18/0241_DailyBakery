package com.example.projectakhir.data.remote

import com.example.projectakhir.data.model.LoginRequest
import com.example.projectakhir.data.model.LoginResponse
import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.model.Product
import com.example.projectakhir.data.model.RegisterRequest
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class MessageResponse(
    val message: String
)

data class DataResponse<T>(
    val message: String? = null,
    val data: T
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class RefreshResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

data class ProductRequest(
    @SerializedName("nama_produk") val namaProduk: String,
    @SerializedName("kategori") val kategori: String,
    @SerializedName("deskripsi") val deskripsi: String?,
    @SerializedName("harga") val harga: Double,
    @SerializedName("foto_url") val fotoUrl: String? = null,
    @SerializedName("is_available") val isAvailable: Boolean = true
)

data class PoScheduleRequest(
    @SerializedName("nama_batch") val namaBatch: String,
    @SerializedName("batas_pemesanan") val batasPemesanan: String,
    @SerializedName("tanggal_pengambilan") val tanggalPengambilan: String,
    @SerializedName("kuota_maksimal") val kuotaMaksimal: Int,
    @SerializedName("status_po") val statusPo: String = "OPEN"
)

interface ApiService {

    // === AUTH (Week 12) ===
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

    // === CRUDS PRODUCTS (Week 13) ===
    @GET("api/products")
    suspend fun getProducts(
        @Query("search") search: String? = null,

        @Query("kategori") kategori: String? = null
    ): Response<DataResponse<List<Product>>>

    @POST("api/products")
    suspend fun createProduct(
        @Body request: ProductRequest
    ): Response<DataResponse<Product>>

    @PUT("api/products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body request: ProductRequest
    ): Response<DataResponse<Product>>

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(
        @Path("id") id: Int
    ): Response<MessageResponse>

    // === CRUDS PO SCHEDULES (Week 13) ===
    @GET("api/po-schedules")
    suspend fun getPoSchedules(
        @Query("status") status: String? = null
    ): Response<DataResponse<List<PoSchedule>>>

    @POST("api/po-schedules")
    suspend fun createPoSchedule(
        @Body request: PoScheduleRequest
    ): Response<DataResponse<PoSchedule>>

    @PUT("api/po-schedules/{id}")
    suspend fun updatePoSchedule(
        @Path("id") id: Int,
        @Body request: PoScheduleRequest
    ): Response<DataResponse<PoSchedule>>

    @DELETE("api/po-schedules/{id}")
    suspend fun deletePoSchedule(
        @Path("id") id: Int
    ): Response<MessageResponse>
}