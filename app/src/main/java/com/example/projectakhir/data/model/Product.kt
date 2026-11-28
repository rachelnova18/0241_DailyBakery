package com.example.projectakhir.data.model

data class Product(
    val id_product: Int = 0,
    val nama_produk: String = "",
    val deskripsi: String? = null,
    val harga: Int = 0,
    val is_available: Boolean = true
)