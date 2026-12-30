package com.example.projectakhir.data.remote

import com.example.projectakhir.data.model.CreateOrderRequest
import com.example.projectakhir.data.model.CreateReviewRequest
import com.example.projectakhir.data.model.LoginRequest
import com.example.projectakhir.data.model.LoginResponse
import com.example.projectakhir.data.model.OrderListApiResponse
import com.example.projectakhir.data.model.OrderSingleApiResponse
import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.model.Product
import com.example.projectakhir.data.model.ProductReviewsResponse
import com.example.projectakhir.data.model.RegisterRequest
import com.example.projectakhir.data.model.SingleReviewResponse
import com.example.projectakhir.data.model.UpdateOrderStatusRequest
import com.example.projectakhir.data.model.UpdateReviewRequest
import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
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

    @Multipart
    @POST("api/products")
    suspend fun createProductWithPhoto(
        @Part("nama_produk") namaProduk: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("is_available") isAvailable: RequestBody,
        @Part foto: MultipartBody.Part
    ): Response<DataResponse<Product>>

    @PUT("api/products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body request: ProductRequest
    ): Response<DataResponse<Product>>

    @Multipart
    @PUT("api/products/{id}")
    suspend fun updateProductWithPhoto(
        @Path("id") id: Int,
        @Part("nama_produk") namaProduk: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("is_available") isAvailable: RequestBody,
        @Part foto: MultipartBody.Part
    ): Response<DataResponse<Product>>

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(
        @Path("id") id: Int
    ): Response<MessageResponse>

    // === CRUDS PO SCHEDULES (Week 13) ===
    @GET("api/po-schedules")
    suspend fun getPoSchedules(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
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

    // ==========================================
    // ENDPOINT ORDERS (WEEK 14)
    // ==========================================
    @POST("api/orders")
    suspend fun createOrder(
        @Body request: CreateOrderRequest
    ): Response<OrderSingleApiResponse>

    @GET("api/orders/my")
    suspend fun getMyOrders(): Response<OrderListApiResponse>

    @GET("api/orders")
    suspend fun getAllOrders(
        @Query("status_pesanan") statusPesanan: String? = null,
        @Query("id_schedule") idSchedule: Int? = null
    ): Response<OrderListApiResponse>

    @PATCH("api/orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") idOrder: Int,
        @Body request: UpdateOrderStatusRequest
    ): Response<OrderSingleApiResponse>

    @Multipart
    @POST("api/orders/{id}/payment-proof")
    suspend fun uploadPaymentProof(
        @Path("id") orderId: Int,
        @Part file: MultipartBody.Part
    ): Response<OrderSingleApiResponse>

    // --- REVIEWS (REQ-31 s.d. REQ-36) ---
    @GET("api/reviews/product/{productId}")
    suspend fun getReviewsByProduct(
        @Path("productId") productId: Int,
        @Query("rating") rating: Int? = null,
        @Query("search") search: String? = null
    ): Response<ProductReviewsResponse>

    @POST("api/reviews")
    suspend fun createReview(
        @Body request: CreateReviewRequest
    ): Response<SingleReviewResponse>

    @PUT("api/reviews/{id}")
    suspend fun updateReview(
        @Path("id") reviewId: Int,
        @Body request: UpdateReviewRequest
    ): Response<SingleReviewResponse>

    @DELETE("api/reviews/{id}")
    suspend fun deleteReview(
        @Path("id") reviewId: Int
    ): Response<SingleReviewResponse>
}