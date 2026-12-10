package com.example.projectakhir.data.repository

import com.example.projectakhir.data.model.Product
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.ProductRequest

class ProductRepository(private val apiService: ApiService) {

    suspend fun getProducts(search: String? = null, kategori: String? = null): Result<List<Product>> {
        return try {
            val response = apiService.getProducts(
                search = search?.takeIf { it.isNotBlank() },
                kategori = kategori?.takeIf { it != "ALL" }
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memuat produk (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun createProduct(request: ProductRequest): Result<Product> {
        return try {
            val response = apiService.createProduct(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal menambah produk (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun updateProduct(id: Int, request: ProductRequest): Result<Product> {
        return try {
            val response = apiService.updateProduct(id, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memperbarui produk (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun deleteProduct(id: Int): Result<String> {
        return try {
            val response = apiService.deleteProduct(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Produk berhasil dihapus")
            } else {
                Result.failure(Exception("Gagal menghapus produk (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }
}