package com.example.projectakhir.data.model

import com.google.gson.annotations.SerializedName

data class ReviewItem(
    @SerializedName("id_review") val idReview: Int,
    @SerializedName("id_order") val idOrder: Int,
    @SerializedName("id_product") val idProduct: Int,
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("nama_pembeli") val namaPembeli: String? = null,
    @SerializedName("rating") val rating: Int,
    @SerializedName("komentar") val komentar: String? = "",
    @SerializedName("created_at") val createdAt: String? = null
)

data class ProductReviewsData(
    @SerializedName("average_rating") val averageRating: Double = 0.0,
    @SerializedName("total_reviews") val totalReviews: Int = 0,
    @SerializedName("reviews") val reviews: List<ReviewItem> = emptyList()
)

data class ProductReviewsResponse(
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: ProductReviewsData
)

data class CreateReviewRequest(
    @SerializedName("id_order") val idOrder: Int,
    @SerializedName("id_product") val idProduct: Int,
    @SerializedName("rating") val rating: Int,
    @SerializedName("komentar") val komentar: String
)

data class UpdateReviewRequest(
    @SerializedName("rating") val rating: Int,
    @SerializedName("komentar") val komentar: String
)

data class SingleReviewResponse(
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: ReviewItem? = null
)