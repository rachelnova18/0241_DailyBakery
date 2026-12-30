package com.example.projectakhir.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.projectakhir.R
import com.example.projectakhir.ui.theme.BakeryBrickRed
import com.example.projectakhir.ui.theme.BakeryCard
import com.example.projectakhir.ui.theme.BakeryDeepMaroon
import com.example.projectakhir.ui.theme.BakeryError
import com.example.projectakhir.ui.theme.BakeryMaroon
import com.example.projectakhir.ui.viewmodel.AuthUiState
import com.example.projectakhir.ui.viewmodel.AuthViewModel
import java.util.Locale

private const val REGISTER_MAX_NAME_LENGTH = 100
private const val REGISTER_MAX_EMAIL_LENGTH = 100
private const val REGISTER_MAX_PHONE_LENGTH = 20
private const val REGISTER_MIN_PASSWORD_LENGTH = 8
private const val REGISTER_MAX_PASSWORD_BYTES = 72

private val REGISTER_EMAIL_REGEX = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]{2,}$""")
private val REGISTER_PHONE_CHARS_REGEX = Regex("""^\+?[\d\s-]+$""")

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateBackToLogin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val isDark = isSystemInDarkTheme()
    val cardColor = if (isDark) MaterialTheme.colorScheme.surface else BakeryCard
    val isLoading = uiState is AuthUiState.Loading

    var namaLengkap by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var noHp by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var namaError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var noHpError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by rememberSaveable { mutableStateOf(false) }

    val isPasswordBlank = password.isNotEmpty() && password.isBlank()
    val isPasswordTooShort = password.isNotEmpty() && password.length < REGISTER_MIN_PASSWORD_LENGTH
    val isPasswordTooLong = password.toByteArray(Charsets.UTF_8).size > REGISTER_MAX_PASSWORD_BYTES
    val activePasswordError = passwordError ?: when {
        isPasswordBlank -> "Kata sandi tidak boleh hanya berisi spasi."
        isPasswordTooShort -> "Minimal $REGISTER_MIN_PASSWORD_LENGTH karakter."
        isPasswordTooLong -> "Maksimal $REGISTER_MAX_PASSWORD_BYTES karakter."
        else -> null
    }

    val submitRegister: () -> Unit = {
        if (!isLoading && !showSuccessDialog) {
            val cleanName = namaLengkap.trim()
            val cleanEmail = email.trim().lowercase(Locale.ROOT)
            val cleanPhone = noHp.trim()

            val nextNamaError = when {
                cleanName.isEmpty() -> "Nama lengkap wajib diisi."
                cleanName.length > REGISTER_MAX_NAME_LENGTH ->
                    "Maksimal $REGISTER_MAX_NAME_LENGTH karakter."
                else -> null
            }
            val nextEmailError = when {
                cleanEmail.isEmpty() -> "Email wajib diisi."
                cleanEmail.length > REGISTER_MAX_EMAIL_LENGTH ->
                    "Email maksimal $REGISTER_MAX_EMAIL_LENGTH karakter."
                !REGISTER_EMAIL_REGEX.matches(cleanEmail) -> "Format email tidak valid."
                else -> null
            }
            val nextNoHpError = when {
                cleanPhone.isEmpty() -> "Nomor HP wajib diisi."
                cleanPhone.length > REGISTER_MAX_PHONE_LENGTH ||
                        !REGISTER_PHONE_CHARS_REGEX.matches(cleanPhone) ->
                    "Gunakan angka, spasi, +, atau - (maks. $REGISTER_MAX_PHONE_LENGTH karakter)."
                cleanPhone.count { it.isDigit() } !in 8..15 ->
                    "Nomor HP harus terdiri dari 8 sampai 15 digit."
                else -> null
            }
            val nextPasswordError = when {
                password.isEmpty() -> "Kata sandi wajib diisi."
                password.isBlank() -> "Kata sandi tidak boleh hanya berisi spasi."
                password.length < REGISTER_MIN_PASSWORD_LENGTH ->
                    "Kata sandi minimal $REGISTER_MIN_PASSWORD_LENGTH karakter."
                password.toByteArray(Charsets.UTF_8).size > REGISTER_MAX_PASSWORD_BYTES ->
                    "Kata sandi maksimal $REGISTER_MAX_PASSWORD_BYTES karakter."
                else -> null
            }

            namaError = nextNamaError
            emailError = nextEmailError
            noHpError = nextNoHpError
            passwordError = nextPasswordError

            if (
                nextNamaError == null &&
                nextEmailError == null &&
                nextNoHpError == null &&
                nextPasswordError == null
            ) {
                focusManager.clearFocus()
                viewModel.register(cleanName, cleanEmail, password, cleanPhone)
            }
        }
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthUiState.RegisterSuccess -> {
                focusManager.clearFocus()
                showSuccessDialog = true
                viewModel.resetState()
            }
            is AuthUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetState()
            }
            else -> Unit
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        errorBorderColor = BakeryError,
        errorLabelColor = BakeryError,
        errorLeadingIconColor = BakeryError,
        focusedContainerColor = cardColor,
        unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(
            alpha = if (isDark) 0.35f else 0.55f
        ),
        cursorColor = MaterialTheme.colorScheme.primary
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header gradasi merah bata / maroon (selaras dengan LoginScreen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(BakeryMaroon, BakeryBrickRed, BakeryDeepMaroon)
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 56.dp, y = (-40).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                )

                IconButton(
                    enabled = !isLoading,
                    onClick = {
                        viewModel.resetState()
                        onNavigateBackToLogin()
                    },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = 8.dp, top = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali ke Masuk",
                        tint = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_croissant),
                        contentDescription = "Logo Daily Bakery",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center,
                        modifier = Modifier.size(width = 132.dp, height = 94.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Daily Bakery",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = FontFamily.Serif
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Form card & tautan masuk
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-28).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp)
                    ) {
                        Text(
                            text = "Daftar Akun",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Lengkapi data di bawah ini untuk mulai pre-order.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = namaLengkap,
                            onValueChange = {
                                namaLengkap = it
                                namaError = null
                            },
                            enabled = !isLoading,
                            label = { Text("Nama Lengkap") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null)
                            },
                            isError = namaError != null,
                            supportingText = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = namaError ?: "Wajib diisi",
                                        color = if (namaError != null) {
                                            BakeryError
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Text(
                                        text = "${namaLengkap.trim().length}/$REGISTER_MAX_NAME_LENGTH",
                                        color = if (namaError != null) {
                                            BakeryError
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                emailError = null
                            },
                            enabled = !isLoading,
                            label = { Text("Email") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, contentDescription = null)
                            },
                            isError = emailError != null,
                            supportingText = emailError?.let { msg ->
                                { Text(msg, color = BakeryError) }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = noHp,
                            onValueChange = {
                                noHp = it
                                noHpError = null
                            },
                            enabled = !isLoading,
                            label = { Text("Nomor HP / WhatsApp") },
                            leadingIcon = {
                                Icon(Icons.Default.Phone, contentDescription = null)
                            },
                            isError = noHpError != null,
                            supportingText = {
                                Text(
                                    text = noHpError ?: "Contoh: 081234567890",
                                    color = if (noHpError != null) {
                                        BakeryError
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                passwordError = null
                            },
                            enabled = !isLoading,
                            label = { Text("Kata Sandi (Min. 8 Karakter)") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(
                                    enabled = !isLoading,
                                    onClick = { passwordVisible = !passwordVisible }
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Default.VisibilityOff
                                        } else {
                                            Icons.Default.Visibility
                                        },
                                        contentDescription = if (passwordVisible) {
                                            "Sembunyikan kata sandi"
                                        } else {
                                            "Tampilkan kata sandi"
                                        },
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            isError = activePasswordError != null,
                            supportingText = {
                                Text(
                                    text = activePasswordError ?: "Minimal 8 karakter",
                                    color = if (activePasswordError != null) {
                                        BakeryError
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { submitRegister() }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = submitRegister,
                            enabled = !isLoading && !showSuccessDialog,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BakeryMaroon,
                                contentColor = Color.White,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color.White
                                )
                            } else {
                                Text(
                                    text = "Daftar",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Sudah punya akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        viewModel.resetState()
                        onNavigateBackToLogin()
                    }
                ) {
                    Text(
                        text = "Masuk",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                viewModel.resetState()
                onNavigateBackToLogin()
            },
            containerColor = cardColor,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Registrasi Berhasil",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Akunmu sudah dibuat. Silakan masuk menggunakan email dan kata sandi yang baru didaftarkan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        viewModel.resetState()
                        onNavigateBackToLogin()
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BakeryMaroon,
                        contentColor = Color.White
                    )
                ) {
                    Text("Masuk", fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}