package com.example.projectakhir.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.remote.PoScheduleRequest
import com.example.projectakhir.data.repository.PoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PoUiState(
    val schedules: List<PoSchedule> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val selectedStatus: String = "ALL"
)

class PoViewModel(private val repository: PoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PoUiState())
    val uiState: StateFlow<PoUiState> = _uiState.asStateFlow()

    fun loadPoSchedules(status: String = _uiState.value.selectedStatus) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, selectedStatus = status)
            }
            repository.getPoSchedules(status = status)
                .onSuccess { list ->
                    _uiState.update { it.copy(schedules = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun createPoSchedule(request: PoScheduleRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.createPoSchedule(request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Jadwal PO berhasil dibuat") }
                    loadPoSchedules()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updatePoSchedule(id: Int, request: PoScheduleRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.updatePoSchedule(id, request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Jadwal PO berhasil diperbarui") }
                    loadPoSchedules()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun deletePoSchedule(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.deletePoSchedule(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, successMessage = msg) }
                    loadPoSchedules()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    class Factory(private val repository: PoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PoViewModel(repository) as T
        }
    }
}