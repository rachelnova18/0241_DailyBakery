package com.example.projectakhir.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class LoginSuccess(val role: String) : AuthUiState
    data object RegisterSuccess : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Email dan kata sandi wajib diisi")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.login(email.trim(), password)
                .onSuccess { role -> _uiState.value = AuthUiState.LoginSuccess(role) }
                .onFailure { err -> _uiState.value = AuthUiState.Error(err.message ?: "Login gagal") }
        }
    }

    fun register(namaLengkap: String, email: String, password: String, noHp: String) {
        if (namaLengkap.isBlank() || email.isBlank() || noHp.isBlank()) {
            _uiState.value = AuthUiState.Error("Seluruh kolom wajib diisi")
            return
        }
        if (password.length < 8) {
            _uiState.value = AuthUiState.Error("Kata sandi minimal 8 karakter")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.register(namaLengkap.trim(), email.trim(), password, noHp.trim())
                .onSuccess { _uiState.value = AuthUiState.RegisterSuccess }
                .onFailure { err -> _uiState.value = AuthUiState.Error(err.message ?: "Registrasi gagal") }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState.Idle
            onLoggedOut()
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}

class AuthViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}