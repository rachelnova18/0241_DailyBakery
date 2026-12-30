package com.example.projectakhir.data.repository

import android.content.Context
import android.net.Uri
import com.example.projectakhir.data.model.Product
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.ProductRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode
import java.net.SocketTimeoutException
import java.util.Locale

class ProductRepository(private val apiService: ApiService) {

    companion object {
        private const val MAX_PHOTO_SIZE_BYTES = 2 * 1024 * 1024 // Maksimal 2 MB sesuai backend
    }

    suspend fun getProducts(
        search: String? = null,
        kategori: String? = null
    ): Result<List<Product>> = withContext(Dispatchers.IO) {
        try {
            val cleanCategory = kategori
                ?.trim()
                ?.takeIf { it.isNotEmpty() && !it.equals("ALL", ignoreCase = true) }
                ?.uppercase(Locale.ROOT)
            val response = apiService.getProducts(
                search = search?.trim()?.takeIf { it.isNotEmpty() },
                kategori = cleanCategory
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Respons produk dari server kosong."))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal memuat produk")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi Anda."))
        } catch (_: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memuat data produk."))
        }
    }

    suspend fun createProduct(request: ProductRequest): Result<Product> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.createProduct(request)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    Result.success(body.data)
                } else if (response.isSuccessful) {
                    Result.failure(Exception("Respons server kosong saat menambah produk."))
                } else {
                    Result.failure(Exception(extractErrorMessage(response, "Gagal menambah produk")))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: SocketTimeoutException) {
                Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
            } catch (_: IOException) {
                Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi Anda."))
            } catch (_: Exception) {
                Result.failure(Exception("Terjadi kesalahan saat menambah produk."))
            }
        }

    suspend fun createProductWithPhoto(
        context: Context,
        request: ProductRequest,
        imageUri: Uri
    ): Result<Product> = withContext(Dispatchers.IO) {
        try {
            val photoPart = buildProductPhotoPart(context, imageUri)
                .getOrElse { return@withContext Result.failure(it) }

            val response = apiService.createProductWithPhoto(
                namaProduk = request.namaProduk.trim().toTextRequestBody(),
                kategori = request.kategori.trim().uppercase(Locale.ROOT).toTextRequestBody(),
                deskripsi = request.deskripsi?.trim().orEmpty().toTextRequestBody(),
                harga = formatPriceForMultipart(request.harga).toTextRequestBody(),
                isAvailable = request.isAvailable.toString().toTextRequestBody(),
                foto = photoPart
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Respons server kosong saat menambah produk."))
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal menambah produk")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi Anda."))
        } catch (_: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat mengunggah foto produk."))
        }
    }

    suspend fun updateProduct(id: Int, request: ProductRequest): Result<Product> =
        withContext(Dispatchers.IO) {
            if (id <= 0) {
                return@withContext Result.failure(Exception("ID produk tidak valid."))
            }
            try {
                val response = apiService.updateProduct(id, request)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    Result.success(body.data)
                } else if (response.isSuccessful) {
                    Result.failure(Exception("Respons server kosong saat memperbarui produk."))
                } else {
                    Result.failure(
                        Exception(extractErrorMessage(response, "Gagal memperbarui produk"))
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: SocketTimeoutException) {
                Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
            } catch (_: IOException) {
                Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi Anda."))
            } catch (_: Exception) {
                Result.failure(Exception("Terjadi kesalahan saat memperbarui produk."))
            }
        }

    suspend fun updateProductWithPhoto(
        context: Context,
        id: Int,
        request: ProductRequest,
        imageUri: Uri
    ): Result<Product> = withContext(Dispatchers.IO) {
        if (id <= 0) {
            return@withContext Result.failure(Exception("ID produk tidak valid."))
        }
        try {
            val photoPart = buildProductPhotoPart(context, imageUri)
                .getOrElse { return@withContext Result.failure(it) }

            val response = apiService.updateProductWithPhoto(
                id = id,
                namaProduk = request.namaProduk.trim().toTextRequestBody(),
                kategori = request.kategori.trim().uppercase(Locale.ROOT).toTextRequestBody(),
                deskripsi = request.deskripsi?.trim().orEmpty().toTextRequestBody(),
                harga = formatPriceForMultipart(request.harga).toTextRequestBody(),
                isAvailable = request.isAvailable.toString().toTextRequestBody(),
                foto = photoPart
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Respons server kosong saat memperbarui produk."))
            } else {
                Result.failure(
                    Exception(extractErrorMessage(response, "Gagal memperbarui produk"))
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi Anda."))
        } catch (_: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat memperbarui foto produk."))
        }
    }

    suspend fun deleteProduct(id: Int): Result<String> = withContext(Dispatchers.IO) {
        if (id <= 0) {
            return@withContext Result.failure(Exception("ID produk tidak valid."))
        }
        try {
            val response = apiService.deleteProduct(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Produk berhasil dihapus")
            } else {
                Result.failure(Exception(extractErrorMessage(response, "Gagal menghapus produk")))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server melebihi batas waktu. Coba lagi."))
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi Anda."))
        } catch (_: Exception) {
            Result.failure(Exception("Terjadi kesalahan saat menghapus produk."))
        }
    }

    private fun buildProductPhotoPart(context: Context, uri: Uri): Result<MultipartBody.Part> {
        return try {
            val resolver = context.applicationContext.contentResolver
            val rawMime = resolver.getType(uri)?.trim()?.lowercase(Locale.ROOT).orEmpty()
            val (normalizedMime, ext) = when (rawMime) {
                "image/jpeg", "image/jpg" -> "image/jpeg" to ".jpg"
                "image/png" -> "image/png" to ".png"
                "image/webp" -> "image/webp" to ".webp"
                else -> return Result.failure(
                    Exception("Format foto harus JPG, PNG, atau WEBP.")
                )
            }

            val inputStream = resolver.openInputStream(uri)
                ?: return Result.failure(Exception("Tidak dapat membuka file gambar."))

            val output = ByteArrayOutputStream()
            inputStream.use { stream ->
                val buffer = ByteArray(8192)
                var totalRead = 0
                while (true) {
                    val count = stream.read(buffer)
                    if (count == -1) break
                    totalRead += count
                    if (totalRead > MAX_PHOTO_SIZE_BYTES) {
                        return Result.failure(Exception("Ukuran foto produk maksimal 2 MB."))
                    }
                    output.write(buffer, 0, count)
                }
            }

            val bytes = output.toByteArray()
            if (bytes.isEmpty()) {
                return Result.failure(Exception("File gambar kosong atau tidak dapat dibaca."))
            }

            val fileName = "produk_${System.currentTimeMillis()}$ext"
            val requestBody = bytes.toRequestBody(normalizedMime.toMediaType())
            Result.success(MultipartBody.Part.createFormData("foto", fileName, requestBody))
        } catch (_: SecurityException) {
            Result.failure(Exception("Tidak memiliki izin membaca file gambar."))
        } catch (_: IOException) {
            Result.failure(Exception("Gagal membaca file gambar dari perangkat."))
        }
    }

    private fun String.toTextRequestBody(): RequestBody =
        this.toRequestBody("text/plain; charset=utf-8".toMediaType())

    private fun formatPriceForMultipart(price: Double): String {
        if (!price.isFinite()) return "0"
        return BigDecimal.valueOf(price)
            .setScale(2, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }

    private fun extractErrorMessage(response: Response<*>, fallback: String): String {
        val code = response.code()
        val serverMsg = try {
            val raw = response.errorBody()?.string()?.trim().orEmpty()
            if (raw.startsWith("{")) {
                val json = JSONObject(raw)
                when {
                    !json.isNull("message") -> json.optString("message").trim()
                    !json.isNull("error") -> json.optString("error").trim()
                    else -> ""
                }
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }

        if (serverMsg.isNotBlank()) return serverMsg

        return when (code) {
            400 -> "$fallback: data atau foto tidak valid ($code)"
            401 -> "Sesi berakhir. Silakan login kembali."
            403 -> "Akses ditolak. Hanya Admin yang dapat mengubah produk."
            404 -> "Produk tidak ditemukan."
            409 -> "$fallback: data sedang digunakan oleh pesanan."
            in 500..599 -> "Terjadi kesalahan pada server ($code)."
            else -> "$fallback ($code)"
        }
    }
}