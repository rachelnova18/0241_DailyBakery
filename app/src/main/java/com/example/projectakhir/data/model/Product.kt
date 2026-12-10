package com.example.projectakhir.data.model

import com.google.gson.annotations.SerializedName

data class Product(
    @SerializedName("id_product") val idProduct: Int,
    @SerializedName("nama_produk") val namaProduk: String,
    @SerializedName("kategori") val kategori: String, // ROTI_MANIS, PASTRY, SOURDOUGH, CAKE, LAINNYA
    @SerializedName("deskripsi") val deskripsi: String? = null,
    @SerializedName("harga") val harga: Double,
    @SerializedName("foto_url") val fotoUrl: String? = null,
    @SerializedName("is_available") val isAvailable: Boolean = true
)