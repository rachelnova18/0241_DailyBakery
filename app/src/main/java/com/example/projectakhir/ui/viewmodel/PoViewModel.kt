package com.example.projectakhir.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.remote.PoScheduleRequest
import com.example.projectakhir.data.repository.PoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

data class PoUiState(
    val schedules: List<PoSchedule> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val selectedStatus: String = "ALL",
    val searchQuery: String = ""
)

class PoViewModel(private val repository: PoRepository) : ViewModel() {

    companion object {
        private const val MAX_BATCH_NAME_LENGTH = 100
        private const val MAX_SEARCH_LENGTH = 100
        private val ALLOWED_STATUS_FILTERS = setOf("ALL", "OPEN", "FULL", "CLOSED")
        private val ALLOWED_PO_STATUSES = setOf("OPEN", "FULL", "CLOSED")
        private val DATE_ONLY_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})$""")
        private val DATETIME_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})(?::(\d{2}))?$""")
    }

    private val _uiState = MutableStateFlow(PoUiState())
    val uiState: StateFlow<PoUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadPoSchedules(
        status: String = _uiState.value.selectedStatus,
        search: String = _uiState.value.searchQuery
    ) {
        val normalizedStatus = status.trim().uppercase(Locale.ROOT).ifBlank { "ALL" }
        if (normalizedStatus !in ALLOWED_STATUS_FILTERS) {
            _uiState.update { it.copy(errorMessage = "Filter status jadwal PO tidak valid") }
            return
        }
        val cleanSearch = search.trim()
        if (cleanSearch.length > MAX_SEARCH_LENGTH) {
            _uiState.update {
                it.copy(errorMessage = "Kata kunci pencarian maksimal $MAX_SEARCH_LENGTH karakter")
            }
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    selectedStatus = normalizedStatus,
                    searchQuery = search
                )
            }
            repository.getPoSchedules(
                status = normalizedStatus,
                search = cleanSearch.ifBlank { null }
            )
                .onSuccess { list ->
                    _uiState.update { it.copy(schedules = list, isLoading = false) }
                }
                .onFailure { err ->
                    if (err is CancellationException) throw err
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat jadwal PO"
                        )
                    }
                }
        }
    }

    fun createPoSchedule(request: PoScheduleRequest, onSuccess: () -> Unit = {}) {
        if (_uiState.value.isLoading) return

        val sanitized = validateAndSanitizeRequest(request, existingSchedule = null).getOrElse { err ->
            _uiState.update { it.copy(errorMessage = err.message ?: "Data jadwal PO tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.createPoSchedule(sanitized)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Jadwal PO berhasil dibuat"
                        )
                    }
                    loadPoSchedules()
                    onSuccess()
                }
                .onFailure { err ->
                    if (err is CancellationException) throw err
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal membuat jadwal PO"
                        )
                    }
                }
        }
    }

    fun updatePoSchedule(id: Int, request: PoScheduleRequest, onSuccess: () -> Unit = {}) {
        if (_uiState.value.isLoading) return
        if (id <= 0) {
            _uiState.update { it.copy(errorMessage = "ID jadwal PO tidak valid") }
            return
        }

        val existing = _uiState.value.schedules.find { it.idSchedule == id }
        val sanitized = validateAndSanitizeRequest(request, existingSchedule = existing).getOrElse { err ->
            _uiState.update { it.copy(errorMessage = err.message ?: "Data jadwal PO tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.updatePoSchedule(id, sanitized)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Jadwal PO berhasil diperbarui"
                        )
                    }
                    loadPoSchedules()
                    onSuccess()
                }
                .onFailure { err ->
                    if (err is CancellationException) throw err
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memperbarui jadwal PO"
                        )
                    }
                }
        }
    }

    fun deletePoSchedule(id: Int) {
        if (_uiState.value.isLoading) return
        if (id <= 0) {
            _uiState.update { it.copy(errorMessage = "ID jadwal PO tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.deletePoSchedule(id)
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = msg.ifBlank { "Jadwal PO berhasil dihapus" }
                        )
                    }
                    loadPoSchedules()
                }
                .onFailure { err ->
                    if (err is CancellationException) throw err
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal menghapus jadwal PO"
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun validateAndSanitizeRequest(
        request: PoScheduleRequest,
        existingSchedule: PoSchedule?
    ): Result<PoScheduleRequest> {
        val trimmedBatch = request.namaBatch.trim()
        if (trimmedBatch.isEmpty()) {
            return Result.failure(Exception("Nama batch PO wajib diisi"))
        }
        if (trimmedBatch.length > MAX_BATCH_NAME_LENGTH) {
            return Result.failure(Exception("Nama batch PO maksimal $MAX_BATCH_NAME_LENGTH karakter"))
        }

        val deadline = parseValidDeadline(request.batasPemesanan)
            ?: return Result.failure(Exception("Batas pemesanan harus berformat YYYY-MM-DD HH:MM yang valid"))

        val pickupDate = parseValidDateOnly(request.tanggalPengambilan)
            ?: return Result.failure(Exception("Tanggal pengambilan harus berformat YYYY-MM-DD yang valid"))

        if (pickupDate < deadline.second) {
            return Result.failure(Exception("Tanggal pengambilan tidak boleh lebih awal dari batas pemesanan"))
        }

        if (request.kuotaMaksimal <= 0) {
            return Result.failure(Exception("Kuota maksimal harus lebih dari 0"))
        }

        if (existingSchedule != null && request.kuotaMaksimal < existingSchedule.kuotaTerisi) {
            return Result.failure(
                Exception("Kuota maksimal tidak boleh kurang dari kuota terisi (${existingSchedule.kuotaTerisi})")
            )
        }

        val nextStatus = if (existingSchedule == null) {
            "OPEN"
        } else {
            val normalized = request.statusPo.trim().uppercase(Locale.ROOT)
                .ifBlank { existingSchedule.statusPo.trim().uppercase(Locale.ROOT).ifBlank { "OPEN" } }
            if (normalized !in ALLOWED_PO_STATUSES) {
                return Result.failure(Exception("Status jadwal PO harus OPEN, FULL, atau CLOSED"))
            }
            if (normalized == "OPEN" && existingSchedule.kuotaTerisi >= request.kuotaMaksimal) {
                "FULL"
            } else {
                normalized
            }
        }

        return Result.success(
            request.copy(
                namaBatch = trimmedBatch,
                batasPemesanan = deadline.first,
                tanggalPengambilan = pickupDate,
                statusPo = nextStatus
            )
        )
    }

    private fun isValidCalendarDate(year: Int, month: Int, day: Int): Boolean {
        if (month !in 1..12 || day !in 1..31) return false
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            fmt.parse(String.format(Locale.US, "%04d-%02d-%02d", year, month, day)) != null
        } catch (_: Exception) {
            false
        }
    }

    private fun parseValidDateOnly(raw: String): String? {
        val trimmed = raw.trim()
        val match = DATE_ONLY_REGEX.matchEntire(trimmed) ?: return null
        val year = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val day = match.groupValues[3].toIntOrNull() ?: return null
        if (!isValidCalendarDate(year, month, day)) return null
        return trimmed
    }

    private fun parseValidDeadline(raw: String): Pair<String, String>? {
        val trimmed = raw.trim().replace("T", " ")
        DATE_ONLY_REGEX.matchEntire(trimmed)?.let { match ->
            val year = match.groupValues[1].toIntOrNull() ?: return null
            val month = match.groupValues[2].toIntOrNull() ?: return null
            val day = match.groupValues[3].toIntOrNull() ?: return null
            if (!isValidCalendarDate(year, month, day)) return null
            return trimmed to trimmed
        }

        val match = DATETIME_REGEX.matchEntire(trimmed) ?: return null
        val year = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val day = match.groupValues[3].toIntOrNull() ?: return null
        val hour = match.groupValues[4].toIntOrNull() ?: return null
        val minute = match.groupValues[5].toIntOrNull() ?: return null
        val secondStr = match.groupValues[6]
        val second = if (secondStr.isNotEmpty()) secondStr.toIntOrNull() ?: return null else -1

        if (!isValidCalendarDate(year, month, day)) return null
        if (hour !in 0..23 || minute !in 0..59) return null
        if (secondStr.isNotEmpty() && second !in 0..59) return null

        val datePart = "${match.groupValues[1]}-${match.groupValues[2]}-${match.groupValues[3]}"
        val normalized = if (secondStr.isNotEmpty()) {
            "$datePart ${match.groupValues[4]}:${match.groupValues[5]}:$secondStr"
        } else {
            "$datePart ${match.groupValues[4]}:${match.groupValues[5]}"
        }
        return normalized to datePart
    }

    class Factory(private val repository: PoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PoViewModel::class.java)) {
                return PoViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}