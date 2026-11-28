package com.example.projectakhir.data.model

data class User(
    val id_user: Int = 0,
    val nama: String = "",
    val email: String = "",
    val role: String = "buyer"
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val role: String = "buyer"
)