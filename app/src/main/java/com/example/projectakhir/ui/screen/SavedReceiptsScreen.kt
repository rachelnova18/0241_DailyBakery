package com.example.projectakhir.ui.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projectakhir.data.local.ReceiptStorageHelper
import com.example.projectakhir.data.local.SavedReceiptItem
import com.example.projectakhir.ui.theme.BakeryCaramelSoft
import com.example.projectakhir.ui.theme.BakeryCard
import com.example.projectakhir.ui.theme.BakeryCreamMuted
import com.example.projectakhir.ui.theme.BakeryError
import com.example.projectakhir.ui.theme.BakeryErrorSoft
import com.example.projectakhir.ui.theme.BakeryMaroon
import com.example.projectakhir.ui.theme.BakerySoftRose
import com.example.projectakhir.ui.theme.BakerySuccess
import com.example.projectakhir.ui.theme.BakerySuccessSoft
import com.example.projectakhir.ui.theme.BakeryToastedCrust
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedReceiptsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isDark = isSystemInDarkTheme()
    val cardColor = if (isDark) MaterialTheme.colorScheme.surface else BakeryCard
    val paperColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else BakeryCreamMuted

    var receipts by remember { mutableStateOf<List<SavedReceiptItem>>(emptyList()) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var hasLoadedOnce by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isOpeningReceipt by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }

    var selectedReceipt by remember { mutableStateOf<Pair<SavedReceiptItem, String>?>(null) }
    var receiptToDelete by remember { mutableStateOf<SavedReceiptItem?>(null) }

    val dateFormatter = remember {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
    }

    val filteredReceipts = remember(receipts, searchQuery) {
        val keyword = searchQuery.trim()
        if (keyword.isEmpty()) {
            receipts
        } else {
            receipts.filter { item ->
                item.fileName.removeSuffix(".txt").contains(keyword, ignoreCase = true)
            }
        }
    }

    val reloadReceipts: () -> Unit = {
        if (!isLoading) {
            scope.launch {
                isLoading = true
                loadError = null
                try {
                    val loaded = withContext(Dispatchers.IO) {
                        ReceiptStorageHelper.getSavedReceipts(context)
                    }
                    receipts = loaded
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    val msg = "Gagal membaca daftar struk tersimpan."
                    if (receipts.isEmpty()) {
                        loadError = msg
                    } else {
                        snackbarHostState.showSnackbar(msg)
                    }
                } finally {
                    isLoading = false
                    hasLoadedOnce = true
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        reloadReceipts()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BakeryMaroon,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(
                            text = "Struk Tersimpan",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Tersedia tanpa koneksi internet",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(
                        enabled = !isLoading && !isDeleting && !isOpeningReceipt,
                        onClick = reloadReceipts
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat Ulang"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if ((isLoading && receipts.isNotEmpty()) || isOpeningReceipt) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = BakeryMaroon,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            if (receipts.isNotEmpty()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                    placeholder = { Text("Cari kode invoice struk...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = cardColor,
                        unfocusedContainerColor = cardColor,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    (isLoading || !hasLoadedOnce) && receipts.isEmpty() && loadError == null -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = BakeryMaroon
                        )
                    }

                    receipts.isEmpty() && loadError != null -> {
                        Card(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = BakeryErrorSoft)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = BakeryError,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = loadError.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BakeryError,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = reloadReceipts,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, BakeryError),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = BakeryError
                                    )
                                ) {
                                    Text("Coba Lagi", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    receipts.isEmpty() -> {
                        Card(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(BakerySoftRose),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.List,
                                        contentDescription = null,
                                        tint = BakeryMaroon,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Belum Ada Struk Tersimpan",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tekan \"Simpan Struk (Offline)\" pada kartu pesanan di Riwayat Pesanan untuk menyimpannya di perangkat.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    filteredReceipts.isEmpty() -> {
                        Card(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Struk Tidak Ditemukan",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tidak ada struk yang cocok dengan \"$searchQuery\".",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(onClick = { searchQuery = "" }) {
                                    Text("Reset Pencarian", color = BakeryMaroon)
                                }
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = BakeryCaramelSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (searchQuery.isNotBlank()) {
                                            "Menampilkan ${filteredReceipts.size} dari ${receipts.size} struk tersimpan lokal."
                                        } else {
                                            "${receipts.size} struk tersimpan lokal — ketuk kartu untuk membaca isi struk."
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BakeryToastedCrust,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }

                            items(filteredReceipts, key = { it.file.absolutePath }) { item ->
                                val sizeLabel = remember(item.sizeBytes) {
                                    formatReceiptFileSize(item.sizeBytes)
                                }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isOpeningReceipt && !isDeleting) {
                                            isOpeningReceipt = true
                                            scope.launch {
                                                try {
                                                    val result = withContext(Dispatchers.IO) {
                                                        ReceiptStorageHelper.readReceiptContent(
                                                            context = context,
                                                            file = item.file
                                                        )
                                                    }
                                                    result.onSuccess { content ->
                                                        selectedReceipt = item to content
                                                    }.onFailure { err ->
                                                        snackbarHostState.showSnackbar(
                                                            err.message ?: "Gagal membuka struk."
                                                        )
                                                    }
                                                } catch (e: CancellationException) {
                                                    throw e
                                                } catch (_: Exception) {
                                                    snackbarHostState.showSnackbar(
                                                        "Gagal membuka struk."
                                                    )
                                                } finally {
                                                    isOpeningReceipt = false
                                                }
                                            }
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardColor),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(BakerySoftRose),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.List,
                                                contentDescription = null,
                                                tint = BakeryMaroon
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.fileName.removeSuffix(".txt"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = "Disimpan: ${dateFormatter.format(Date(item.lastModified))} WIB",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = BakerySuccessSoft
                                                ) {
                                                    Text(
                                                        text = "OFFLINE",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = BakerySuccess,
                                                        modifier = Modifier.padding(
                                                            horizontal = 8.dp,
                                                            vertical = 2.dp
                                                        )
                                                    )
                                                }
                                                if (sizeLabel.isNotEmpty()) {
                                                    Text(
                                                        text = sizeLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        IconButton(
                                            enabled = !isDeleting && !isOpeningReceipt,
                                            onClick = { receiptToDelete = item }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus Struk",
                                                tint = if (!isDeleting && !isOpeningReceipt) {
                                                    BakeryError
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Baca Isi Struk Offline (REQ-40)
    selectedReceipt?.let { (item, content) ->
        AlertDialog(
            onDismissRequest = { selectedReceipt = null },
            containerColor = cardColor,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = item.fileName.removeSuffix(".txt"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = paperColor,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = content,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val copied = copyReceiptToClipboard(context, content)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (copied) "Isi struk disalin ke papan klip." else "Gagal menyalin isi struk."
                            )
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = BakeryMaroon)
                ) {
                    Text("Salin", fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedReceipt = null },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BakeryMaroon,
                        contentColor = Color.White
                    )
                ) {
                    Text("Tutup", fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Struk
    receiptToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!isDeleting) receiptToDelete = null },
            containerColor = cardColor,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Hapus Struk?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "File ${target.fileName} akan dihapus dari penyimpanan lokal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    enabled = !isDeleting,
                    onClick = {
                        if (!isDeleting) {
                            val targetFile = target.file
                            val targetName = target.fileName
                            isDeleting = true
                            scope.launch {
                                try {
                                    val deleted = withContext(Dispatchers.IO) {
                                        ReceiptStorageHelper.deleteReceipt(context, targetFile)
                                    }
                                    receiptToDelete = null
                                    if (deleted) {
                                        receipts = withContext(Dispatchers.IO) {
                                            ReceiptStorageHelper.getSavedReceipts(context)
                                        }
                                        snackbarHostState.showSnackbar(
                                            "Struk $targetName berhasil dihapus."
                                        )
                                    } else {
                                        snackbarHostState.showSnackbar("Gagal menghapus struk.")
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (_: Exception) {
                                    receiptToDelete = null
                                    snackbarHostState.showSnackbar("Gagal menghapus struk.")
                                } finally {
                                    isDeleting = false
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BakeryError,
                        contentColor = Color.White
                    )
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text("Hapus", fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = { receiptToDelete = null }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

private fun formatReceiptFileSize(bytes: Long): String {
    if (bytes <= 0L) return ""
    return if (bytes < 1024L) {
        "$bytes B"
    } else {
        val kb = bytes.toDouble() / 1024.0
        "${String.format(Locale("id", "ID"), "%.1f", kb)} KB"
    }
}

private fun copyReceiptToClipboard(context: Context, text: String): Boolean {
    return try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText("Struk DailyBakery", text))
        true
    } catch (_: Exception) {
        false
    }
}