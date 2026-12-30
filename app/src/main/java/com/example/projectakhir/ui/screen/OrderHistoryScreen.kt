package com.example.projectakhir.ui.screen

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.projectakhir.data.local.ReceiptStorageHelper
import com.example.projectakhir.data.model.OrderResponse
import com.example.projectakhir.data.remote.RetrofitClient
import com.example.projectakhir.ui.theme.BakeryCaramel
import com.example.projectakhir.ui.theme.BakeryCaramelSoft
import com.example.projectakhir.ui.theme.BakeryCard
import com.example.projectakhir.ui.theme.BakeryError
import com.example.projectakhir.ui.theme.BakeryErrorSoft
import com.example.projectakhir.ui.theme.BakeryInfo
import com.example.projectakhir.ui.theme.BakeryInfoSoft
import com.example.projectakhir.ui.theme.BakeryMaroon
import com.example.projectakhir.ui.theme.BakerySoftRose
import com.example.projectakhir.ui.theme.BakerySuccess
import com.example.projectakhir.ui.theme.BakerySuccessSoft
import com.example.projectakhir.ui.theme.BakeryToastedCrust
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import com.example.projectakhir.ui.viewmodel.ReviewViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

private data class ReviewTarget(
    val orderId: Int,
    val productId: Int,
    val productName: String
)

private val CLOSED_ORDER_STATUSES_FOR_PAYMENT = setOf(
    "DIPROSES",
    "SIAP_DIAMBIL",
    "SELESAI",
    "DIBATALKAN"
)

private val ORDER_HISTORY_ISO_DATE_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})""")

// Data rekening dummy khusus untuk demo
private const val STORE_BANK_NAME = "Bank BCA (Demo)"
private const val STORE_ACCOUNT_NUMBER = "1234567890"
private const val STORE_ACCOUNT_NUMBER_DISPLAY = "1234-5678-90"
private const val STORE_ACCOUNT_HOLDER = "DailyBakery Demo"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryScreen(
    orderViewModel: OrderViewModel,
    reviewViewModel: ReviewViewModel,
    buyerName: String = "",
    onNavigateToSavedReceipts: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by orderViewModel.uiState.collectAsState()
    val reviewUiState by reviewViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isDark = isSystemInDarkTheme()
    val cardColor = if (isDark) MaterialTheme.colorScheme.surface else BakeryCard

    var selectedOrderIdForUpload by rememberSaveable { mutableStateOf<Int?>(null) }
    var savingReceiptOrderId by remember { mutableStateOf<Int?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reviewTarget by remember { mutableStateOf<ReviewTarget?>(null) }
    var reviewDialogError by remember { mutableStateOf<String?>(null) }

    val copyToClipboard: (label: String, text: String) -> Unit = { label, text ->
        val copied = copyOrderTextToClipboard(context, label, text)
        scope.launch {
            snackbarHostState.showSnackbar(
                if (copied) "$label disalin." else "Gagal menyalin $label."
            )
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val orderId = selectedOrderIdForUpload
        selectedOrderIdForUpload = null
        if (uri != null && orderId != null && orderId > 0) {
            orderViewModel.uploadPaymentProof(context, orderId, uri)
        } else if (uri != null) {
            scope.launch {
                snackbarHostState.showSnackbar("Pesanan tidak valid untuk unggah bukti bayar.")
            }
        }
    }

    LaunchedEffect(Unit) {
        loadError = null
        orderViewModel.loadMyOrders()
    }

    LaunchedEffect(uiState.orders) {
        if (uiState.orders.isNotEmpty()) {
            loadError = null
        }
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            if (uiState.orders.isEmpty()) {
                loadError = msg
            }
            snackbarHostState.showSnackbar(msg)
            orderViewModel.clearMessages()
        }
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            orderViewModel.clearMessages()
        }
    }

    LaunchedEffect(reviewUiState.successMessage, reviewUiState.errorMessage) {
        reviewUiState.errorMessage?.let { msg ->
            if (reviewTarget != null) {
                reviewDialogError = msg
            } else {
                snackbarHostState.showSnackbar(msg)
            }
            reviewViewModel.clearMessages()
        }
        reviewUiState.successMessage?.let { msg ->
            reviewDialogError = null
            reviewTarget = null
            snackbarHostState.showSnackbar(msg)
            reviewViewModel.clearMessages()
        }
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
                            text = "Riwayat Pesanan",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Pantau status & simpan struk offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    Surface(
                        onClick = onNavigateToSavedReceipts,
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Struk",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            loadError = null
                            orderViewModel.loadMyOrders()
                        },
                        enabled = !uiState.isLoading
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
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
            if (uiState.isLoading && uiState.orders.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = BakeryMaroon,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    uiState.isLoading && uiState.orders.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = BakeryMaroon
                        )
                    }
                    uiState.orders.isEmpty() && loadError != null -> {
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
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = BakeryError,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Gagal Memuat Pesanan",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = loadError.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        loadError = null
                                        orderViewModel.loadMyOrders()
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BakeryMaroon,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Coba Lagi", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    uiState.orders.isEmpty() -> {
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
                                    text = "Belum Ada Pesanan",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Pesanan pre-order yang kamu buat akan muncul di halaman ini.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = {
                                        loadError = null
                                        orderViewModel.loadMyOrders()
                                    },
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, BakeryMaroon),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BakeryMaroon)
                                ) {
                                    Text("Muat Ulang", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(uiState.orders, key = { it.idOrder }) { order ->
                                OrderHistoryCard(
                                    order = order,
                                    cardColor = cardColor,
                                    isLoading = uiState.isLoading,
                                    isReviewLoading = reviewUiState.isLoading,
                                    isSavingThisReceipt = savingReceiptOrderId == order.idOrder,
                                    isAnyReceiptSaving = savingReceiptOrderId != null,
                                    onUploadClick = {
                                        if (!uiState.isLoading && order.idOrder > 0) {
                                            selectedOrderIdForUpload = order.idOrder
                                            try {
                                                galleryLauncher.launch("image/*")
                                            } catch (_: ActivityNotFoundException) {
                                                selectedOrderIdForUpload = null
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        "Aplikasi galeri tidak ditemukan di perangkat."
                                                    )
                                                }
                                            } catch (_: Exception) {
                                                selectedOrderIdForUpload = null
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        "Gagal membuka pemilih gambar."
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onSaveReceiptClick = {
                                        if (savingReceiptOrderId == null) {
                                            savingReceiptOrderId = order.idOrder
                                            scope.launch {
                                                try {
                                                    val resolvedBuyer = order.namaPembeli
                                                        ?.takeIf { it.isNotBlank() }
                                                        ?: buyerName.trim()
                                                    val result = withContext(Dispatchers.IO) {
                                                        ReceiptStorageHelper.saveOrderReceipt(
                                                            context = context,
                                                            order = order,
                                                            buyerName = resolvedBuyer
                                                        )
                                                    }
                                                    result.onSuccess { file ->
                                                        snackbarHostState.showSnackbar(
                                                            "Struk disimpan: ${file.name}"
                                                        )
                                                    }.onFailure { err ->
                                                        snackbarHostState.showSnackbar(
                                                            err.message ?: "Gagal menyimpan struk."
                                                        )
                                                    }
                                                } catch (e: CancellationException) {
                                                    throw e
                                                } catch (e: Exception) {
                                                    snackbarHostState.showSnackbar(
                                                        e.message ?: "Gagal menyimpan struk."
                                                    )
                                                } finally {
                                                    savingReceiptOrderId = null
                                                }
                                            }
                                        }
                                    },
                                    onReviewClick = { productId, productName ->
                                        if (order.idOrder > 0 && productId > 0) {
                                            reviewDialogError = null
                                            reviewTarget = ReviewTarget(
                                                orderId = order.idOrder,
                                                productId = productId,
                                                productName = productName
                                            )
                                        }
                                    },
                                    onCopyText = copyToClipboard
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Kirim Ulasan (REQ-31) — tampilkan error server langsung di dalam dialog
    reviewTarget?.let { target ->
        ReviewDialog(
            productName = target.productName,
            isLoading = reviewUiState.isLoading,
            serverError = reviewDialogError,
            onDismiss = {
                if (!reviewUiState.isLoading) {
                    reviewDialogError = null
                    reviewTarget = null
                }
            },
            onConfirm = { rating, comment ->
                if (rating !in 1..5) {
                    reviewDialogError = "Rating harus antara 1 sampai 5 bintang."
                } else {
                    reviewDialogError = null
                    reviewViewModel.submitReview(
                        orderId = target.orderId,
                        productId = target.productId,
                        rating = rating,
                        comment = comment,
                        onSuccess = {
                            reviewDialogError = null
                            reviewTarget = null
                        }
                    )
                }
            }
        )
    }
}

@Composable
private fun OrderHistoryCard(
    order: OrderResponse,
    cardColor: Color,
    isLoading: Boolean,
    isReviewLoading: Boolean,
    isSavingThisReceipt: Boolean,
    isAnyReceiptSaving: Boolean,
    onUploadClick: () -> Unit,
    onSaveReceiptClick: () -> Unit,
    onReviewClick: (productId: Int, productName: String) -> Unit,
    onCopyText: (label: String, text: String) -> Unit
) {
    val normalizedOrderStatus = order.statusPesanan.trim().uppercase(Locale.ROOT)
    val normalizedPaymentStatus = order.statusPembayaran.trim().uppercase(Locale.ROOT)
    val isPendingPayment = normalizedOrderStatus == "MENUNGGU_BAYAR"
    val canUploadProof = normalizedOrderStatus !in CLOSED_ORDER_STATUSES_FOR_PAYMENT &&
            normalizedPaymentStatus != "TERVERIFIKASI" &&
            (isPendingPayment || normalizedPaymentStatus == "DITOLAK")
    val canReviewOrder = normalizedOrderStatus == "SELESAI"

    val (orderBg, orderFg) = orderStatusStyle(normalizedOrderStatus)
    val (payBg, payFg) = paymentStatusStyle(normalizedPaymentStatus)
    val proofUrl = remember(order.buktiBayarUrl) { resolveMediaUrl(order.buktiBayarUrl) }
    var isProofLoading by remember(proofUrl) { mutableStateOf(proofUrl != null) }
    var isProofError by remember(proofUrl) { mutableStateOf(false) }

    val invoiceLabel = order.kodeInvoice.ifBlank { "Order #${order.idOrder}" }
    val pickupDate = order.tanggalPengambilan
        ?.takeIf { it.isNotBlank() }
        ?.let { formatOrderHistoryDate(it) }
    val batchSubtitle = when {
        !order.namaBatch.isNullOrBlank() && pickupDate != null ->
            "Batch: ${order.namaBatch} • Ambil: $pickupDate"
        !order.namaBatch.isNullOrBlank() -> "Batch: ${order.namaBatch}"
        pickupDate != null -> "Ambil: $pickupDate"
        else -> null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = invoiceLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    batchSubtitle?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = orderBg
                ) {
                    Text(
                        text = normalizedOrderStatus.ifBlank { "-" }.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = orderFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
            )

            if (order.items.isEmpty()) {
                Text(
                    text = "Rincian item tidak tersedia.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                order.items.forEach { item ->
                    val productName = item.namaProduk?.takeIf { it.isNotBlank() }
                        ?: "Produk #${item.idProduct}"
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$productName × ${item.jumlah}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatOrderHistoryRupiah(item.subtotal),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Tombol Beri Ulasan muncul per item jika pesanan sudah SELESAI (REQ-31)
                        if (canReviewOrder && item.idProduct > 0) {
                            TextButton(
                                onClick = { onReviewClick(item.idProduct, productName) },
                                enabled = !isReviewLoading,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = BakeryCaramel,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Beri Ulasan",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BakeryMaroon
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }

            if (!order.catatan.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Catatan: ${order.catatan.trim()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = payBg
                ) {
                    Text(
                        text = normalizedPaymentStatus.ifBlank { "-" }.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = payFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = formatOrderHistoryRupiah(order.totalHarga),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Instruksi transfer manual dengan rekening demo atau status verifikasi pembayaran
            if (canUploadProof) {
                Spacer(modifier = Modifier.height(12.dp))
                when (normalizedPaymentStatus) {
                    "MENUNGGU_VERIFIKASI" -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BakeryInfoSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Bukti bayar sedang menunggu verifikasi Admin. Kamu masih bisa mengganti foto jika salah unggah.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BakeryInfo,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                    else -> {
                        val isRejected = normalizedPaymentStatus == "DITOLAK"
                        val boxBg = if (isRejected) BakeryErrorSoft else BakeryCaramelSoft
                        val boxFg = if (isRejected) BakeryError else BakeryToastedCrust
                        val dividerColor = boxFg.copy(alpha = 0.2f)
                        val rawTotal = order.totalHarga.roundToLong().toString()

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = boxBg,
                            border = BorderStroke(1.dp, boxFg.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isRejected) {
                                        "Bukti Ditolak — Transfer & Upload Ulang"
                                    } else {
                                        "Instruksi Pembayaran"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = boxFg
                                )
                                Text(
                                    text = "Transfer ke rekening toko berikut sebelum mengunggah bukti bayar:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = boxFg
                                )

                                HorizontalDivider(color = dividerColor)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = STORE_BANK_NAME,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = boxFg.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = STORE_ACCOUNT_NUMBER_DISPLAY,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = boxFg
                                        )
                                        Text(
                                            text = "a.n. $STORE_ACCOUNT_HOLDER",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = boxFg
                                        )
                                    }
                                    TextButton(
                                        onClick = { onCopyText("Nomor rekening", STORE_ACCOUNT_NUMBER) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Salin",
                                            fontWeight = FontWeight.Bold,
                                            color = BakeryMaroon,
                                            maxLines = 1
                                        )
                                    }
                                }

                                HorizontalDivider(color = dividerColor)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Nominal: ${formatOrderHistoryRupiah(order.totalHarga)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = boxFg
                                        )
                                        Text(
                                            text = "Berita transfer: $invoiceLabel",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = boxFg
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    TextButton(
                                        onClick = { onCopyText("Nominal transfer", rawTotal) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Salin Nominal",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = BakeryMaroon,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tampilkan foto bukti bayar jika sudah diunggah
            if (proofUrl != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Bukti Pembayaran",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!isProofError) {
                            AsyncImage(
                                model = proofUrl,
                                contentDescription = "Bukti Bayar",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                onLoading = {
                                    isProofLoading = true
                                    isProofError = false
                                },
                                onSuccess = {
                                    isProofLoading = false
                                    isProofError = false
                                },
                                onError = {
                                    isProofLoading = false
                                    isProofError = true
                                }
                            )
                        }

                        if (isProofLoading && !isProofError) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = BakeryMaroon,
                                strokeWidth = 2.5.dp
                            )
                        } else if (isProofError) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Gagal memuat gambar bukti bayar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            if (canUploadProof) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onUploadClick,
                    enabled = !isLoading && order.idOrder > 0,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, BakeryMaroon),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BakeryMaroon),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (order.buktiBayarUrl.isNullOrBlank()) {
                            "Upload Bukti Bayar"
                        } else {
                            "Ganti Bukti Bayar"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Format JPG, PNG, atau WEBP • Maks. 2 MB",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Tombol Simpan Struk Lokal (REQ-37 & REQ-38)
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onSaveReceiptClick,
                enabled = !isAnyReceiptSaving,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSavingThisReceipt) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Menyimpan...",
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text = "Simpan Struk (Offline)",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun orderStatusStyle(status: String): Pair<Color, Color> {
    return when (status.uppercase(Locale.ROOT)) {
        "MENUNGGU_BAYAR" -> BakeryCaramelSoft to BakeryToastedCrust
        "DIPROSES" -> BakeryInfoSoft to BakeryInfo
        "SIAP_DIAMBIL" -> BakerySoftRose to BakeryMaroon
        "SELESAI" -> BakerySuccessSoft to BakerySuccess
        "DIBATALKAN" -> BakeryErrorSoft to BakeryError
        else -> BakeryCaramelSoft to BakeryToastedCrust
    }
}

private fun paymentStatusStyle(status: String): Pair<Color, Color> {
    return when (status.uppercase(Locale.ROOT)) {
        "TERVERIFIKASI" -> BakerySuccessSoft to BakerySuccess
        "MENUNGGU_VERIFIKASI" -> BakeryInfoSoft to BakeryInfo
        "DITOLAK" -> BakeryErrorSoft to BakeryError
        else -> BakeryCaramelSoft to BakeryToastedCrust
    }
}

private fun parseOrderHistoryUtcIso(raw: String): Date? {
    if (!raw.endsWith("Z", ignoreCase = true)) return null
    val patterns = listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
    for (pattern in patterns) {
        try {
            val parser = SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = parser.parse(raw)
            if (parsed != null) return parsed
        } catch (_: Exception) {
            // lanjut ke pola berikutnya
        }
    }
    return null
}

private fun formatOrderHistoryDate(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "-"
    parseOrderHistoryUtcIso(trimmed)?.let { date ->
        val out = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return out.format(date)
    }
    val match = ORDER_HISTORY_ISO_DATE_REGEX.find(trimmed) ?: return trimmed.take(10)
    val (year, month, day) = match.destructured
    return "$day/$month/$year"
}

private fun formatOrderHistoryRupiah(amount: Double): String {
    val numberFormat = NumberFormat.getNumberInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }
    return "Rp ${numberFormat.format(amount)}"
}

private fun resolveMediaUrl(url: String?): String? {
    val raw = url?.trim().orEmpty()
    if (raw.isEmpty()) return null
    if (raw.startsWith("http://", ignoreCase = true) ||
        raw.startsWith("https://", ignoreCase = true)
    ) {
        return raw
    }
    val path = if (raw.startsWith("/")) raw else "/$raw"
    return "${RetrofitClient.BASE_URL.trimEnd('/')}$path"
}

private fun copyOrderTextToClipboard(context: Context, label: String, text: String): Boolean {
    return try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        true
    } catch (_: Exception) {
        false
    }
}