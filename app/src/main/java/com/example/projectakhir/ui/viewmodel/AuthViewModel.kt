package com.example.projectakhir.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.projectakhir.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class LoginSuccess(val role: String) : AuthUiState
    data object RegisterSuccess : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    companion object {
        private const val MAX_NAME_LENGTH = 100
        private const val MAX_EMAIL_LENGTH = 100
        private const val MAX_PHONE_LENGTH = 20
        private const val MIN_PASSWORD_LENGTH = 8
        private const val MAX_PASSWORD_BYTES = 72

        private val EMAIL_REGEX = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]{2,}$""")
        private val PHONE_CHARS_REGEX = Regex("""^\+?[\d\s-]+$""")
    }

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var isLoggingOut = false

    fun login(email: String, password: String) {
        if (_uiState.value is AuthUiState.Loading) return

        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        if (cleanEmail.isEmpty() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Email dan kata sandi wajib diisi")
            return
        }
        if (cleanEmail.length > MAX_EMAIL_LENGTH) {
            _uiState.value = AuthUiState.Error("Email maksimal $MAX_EMAIL_LENGTH karakter")
            return
        }
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            _uiState.value = AuthUiState.Error("Format email tidak valid")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.login(cleanEmail, password)
                .onSuccess { role -> _uiState.value = AuthUiState.LoginSuccess(role) }
                .onFailure { err -> _uiState.value = AuthUiState.Error(err.message ?: "Login gagal") }
        }
    }

    fun register(namaLengkap: String, email: String, password: String, noHp: String) {
        if (_uiState.value is AuthUiState.Loading) return

        val cleanName = namaLengkap.trim()
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val cleanPhone = noHp.trim()

        val validationError = when {
            cleanName.isEmpty() -> "Nama lengkap wajib diisi"
            cleanName.length > MAX_NAME_LENGTH -> "Nama lengkap maksimal $MAX_NAME_LENGTH karakter"
            cleanEmail.isEmpty() -> "Email wajib diisi"
            cleanEmail.length > MAX_EMAIL_LENGTH -> "Email maksimal $MAX_EMAIL_LENGTH karakter"
            !EMAIL_REGEX.matches(cleanEmail) -> "Format email tidak valid"
            cleanPhone.isEmpty() -> "Nomor HP wajib diisi"
            cleanPhone.length > MAX_PHONE_LENGTH || !PHONE_CHARS_REGEX.matches(cleanPhone) ->
                "Format nomor HP tidak valid"
            cleanPhone.count { it.isDigit() } !in 8..15 ->
                "Nomor HP harus terdiri dari 8 sampai 15 digit"
            password.length < MIN_PASSWORD_LENGTH || password.isBlank() ->
                "Kata sandi minimal $MIN_PASSWORD_LENGTH karakter"
            password.toByteArray(Charsets.UTF_8).size > MAX_PASSWORD_BYTES ->
                "Kata sandi maksimal $MAX_PASSWORD_BYTES karakter"
            else -> null
        }

        if (validationError != null) {
            _uiState.value = AuthUiState.Error(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.register(cleanName, cleanEmail, password, cleanPhone)
                .onSuccess { _uiState.value = AuthUiState.RegisterSuccess }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(err.message ?: "Registrasi gagal")
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        if (isLoggingOut) return
        isLoggingOut = true
        viewModelScope.launch {
            try {
                repository.logout()
                _uiState.value = AuthUiState.Idle
                onLoggedOut()
            } finally {
                isLoggingOut = false
            }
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