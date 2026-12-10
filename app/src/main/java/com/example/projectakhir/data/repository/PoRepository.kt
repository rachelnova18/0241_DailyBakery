package com.example.projectakhir.data.repository

import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.remote.ApiService
import com.example.projectakhir.data.remote.PoScheduleRequest

class PoRepository(private val apiService: ApiService) {

    suspend fun getPoSchedules(status: String? = null): Result<List<PoSchedule>> {
        return try {
            val response = apiService.getPoSchedules(status = status?.takeIf { it != "ALL" })
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memuat jadwal PO (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun createPoSchedule(request: PoScheduleRequest): Result<PoSchedule> {
        return try {
            val response = apiService.createPoSchedule(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal membuat jadwal PO (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun updatePoSchedule(id: Int, request: PoScheduleRequest): Result<PoSchedule> {
        return try {
            val response = apiService.updatePoSchedule(id, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memperbarui jadwal PO (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }

    suspend fun deletePoSchedule(id: Int): Result<String> {
        return try {
            val response = apiService.deletePoSchedule(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Jadwal PO berhasil dihapus")
            } else {
                Result.failure(Exception("Gagal menghapus jadwal PO (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        }
    }
}