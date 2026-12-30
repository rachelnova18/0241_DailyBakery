package com.example.projectakhir.ui.screen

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.projectakhir.data.model.OrderResponse
import com.example.projectakhir.data.remote.RetrofitClient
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
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private enum class AdminOrderActionType {
    VERIFY_AND_PROCESS,
    REJECT_DIALOG,
    MARK_READY,
    COMPLETE
}

private data class PendingAdminOrderAction(
    val order: OrderResponse,
    val type: AdminOrderActionType
)

private val ADMIN_ORDER_ISO_DATE_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})""")

@Composable
fun AdminOrdersTab(orderViewModel: OrderViewModel) {
    val uiState by orderViewModel.uiState.collectAsState()
    val isDark = isSystemInDarkTheme()
    val cardColor = if (isDark) MaterialTheme.colorScheme.surface else BakeryCard

    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var loadError by remember { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<PendingAdminOrderAction?>(null) }

    val filters = remember {
        listOf("ALL", "MENUNGGU_BAYAR", "DIPROSES", "SIAP_DIAMBIL", "SELESAI", "DIBATALKAN")
    }

    val filteredOrders = remember(uiState.orders, searchQuery) {
        val keyword = searchQuery.trim()
        if (keyword.isEmpty()) {
            uiState.orders
        } else {
            uiState.orders.filter { order ->
                order.kodeInvoice.contains(keyword, ignoreCase = true) ||
                        (order.namaPembeli?.contains(keyword, ignoreCase = true) == true) ||
                        (order.noHpPembeli?.contains(keyword, ignoreCase = true) == true) ||
                        (order.namaBatch?.contains(keyword, ignoreCase = true) == true)
            }
        }
    }
    val hasActiveFilter = searchQuery.isNotBlank() || selectedFilter != "ALL"

    LaunchedEffect(selectedFilter) {
        loadError = null
        orderViewModel.loadAllOrders(
            statusPesanan = if (selectedFilter == "ALL") null else selectedFilter
        )
    }

    LaunchedEffect(uiState.orders) {
        if (uiState.orders.isNotEmpty()) {
            loadError = null
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val msg = uiState.errorMessage
        if (!msg.isNullOrBlank() && uiState.orders.isEmpty()) {
            loadError = msg
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = { Text("Cari invoice, pembeli, atau batch...") },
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

        // Filter Chip Status
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { status ->
                val isSelected = selectedFilter == status
                FilterChip(
                    selected = isSelected,
                    enabled = !uiState.isLoading,
                    onClick = {
                        loadError = null
                        selectedFilter = status
                    },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BakeryMaroon,
                        selectedLabelColor = Color.White,
                        containerColor = cardColor,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    label = {
                        Text(
                            text = formatAdminOrderFilter(status),
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        if (uiState.isLoading && uiState.orders.isNotEmpty()) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                color = BakeryMaroon,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        uiState.successMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BakerySuccessSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = msg,
                    color = BakerySuccess,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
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
                                onClick = {
                                    loadError = null
                                    orderViewModel.loadAllOrders(
                                        statusPesanan = if (selectedFilter == "ALL") null else selectedFilter
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, BakeryError),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BakeryError)
                            ) {
                                Text("Coba Lagi", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                filteredOrders.isEmpty() -> {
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
                                text = if (searchQuery.isNotBlank()) {
                                    "Pesanan Tidak Ditemukan"
                                } else {
                                    "Belum Ada Pesanan"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) {
                                    "Tidak ada pesanan yang cocok dengan \"$searchQuery\"."
                                } else {
                                    "Belum ada pesanan pada status ini."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (hasActiveFilter) {
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = {
                                        searchQuery = ""
                                        loadError = null
                                        if (selectedFilter == "ALL") {
                                            orderViewModel.loadAllOrders(statusPesanan = null)
                                        } else {
                                            selectedFilter = "ALL"
                                        }
                                    }
                                ) {
                                    Text("Reset Filter", color = BakeryMaroon)
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredOrders, key = { it.idOrder }) { order ->
                            AdminOrderCard(
                                order = order,
                                cardColor = cardColor,
                                isBusy = uiState.isLoading,
                                onRequestAction = { actionType ->
                                    if (!uiState.isLoading) {
                                        pendingAction = PendingAdminOrderAction(
                                            order = order,
                                            type = actionType
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingAction?.let { action ->
        AdminOrderConfirmDialog(
            action = action,
            cardColor = cardColor,
            onDismiss = { pendingAction = null },
            onConfirm = { newOrderStatus, newPaymentStatus ->
                val targetId = action.order.idOrder
                pendingAction = null
                orderViewModel.updateOrderStatus(targetId, newOrderStatus, newPaymentStatus)
            }
        )
    }
}

@Composable
private fun AdminOrderConfirmDialog(
    action: PendingAdminOrderAction,
    cardColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (statusPesanan: String, statusPembayaran: String?) -> Unit
) {
    val order = action.order
    val invoiceLabel = order.kodeInvoice.ifBlank { "Order #${order.idOrder}" }
    val hasProof = !order.buktiBayarUrl.isNullOrBlank()
    val normalizedPaymentStatus = order.statusPembayaran.trim().uppercase(Locale.ROOT)
    val canRejectProofOnly = hasProof && normalizedPaymentStatus != "DITOLAK"
    var rejectAndCancel by remember(order.idOrder, canRejectProofOnly) {
        mutableStateOf(!canRejectProofOnly)
    }

    when (action.type) {
        AdminOrderActionType.VERIFY_AND_PROCESS -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = cardColor,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = "Verifikasi & Proses?",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pembayaran $invoiceLabel akan ditandai TERVERIFIKASI dan status pesanan berubah menjadi DIPROSES.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!hasProof) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BakeryErrorSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Perhatian: pembeli belum mengunggah bukti pembayaran untuk pesanan ini.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BakeryError,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onConfirm("DIPROSES", "TERVERIFIKASI") },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakeryMaroon,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Ya, Verifikasi", fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                }
            )
        }
        AdminOrderActionType.REJECT_DIALOG -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = cardColor,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = if (canRejectProofOnly) "Tolak Pembayaran" else "Batalkan Pesanan?",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (canRejectProofOnly) {
                            Text(
                                text = "Pilih tindakan untuk pesanan $invoiceLabel:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                onClick = { rejectAndCancel = false },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (!rejectAndCancel) BakeryMaroon else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = !rejectAndCancel,
                                        onClick = { rejectAndCancel = false },
                                        colors = RadioButtonDefaults.colors(selectedColor = BakeryMaroon)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tolak bukti bayar saja",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Pesanan tetap menunggu bayar agar pembeli dapat mengunggah ulang.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = { rejectAndCancel = true },
                                shape = RoundedCornerShape(12.dp),
                                color = BakeryErrorSoft.copy(alpha = 0.6f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (rejectAndCancel) BakeryError else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = rejectAndCancel,
                                        onClick = { rejectAndCancel = true },
                                        colors = RadioButtonDefaults.colors(selectedColor = BakeryError)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tolak & batalkan pesanan",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = BakeryError
                                        )
                                        Text(
                                            text = "Kuota PO akan dikembalikan dan pesanan tidak dapat diaktifkan lagi.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Pesanan $invoiceLabel akan ditandai DIBATALKAN dan pembayaran DITOLAK. Kuota PO akan dikembalikan otomatis dan status tidak dapat diaktifkan kembali.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (rejectAndCancel) {
                                onConfirm("DIBATALKAN", "DITOLAK")
                            } else {
                                onConfirm("MENUNGGU_BAYAR", "DITOLAK")
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakeryError,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (rejectAndCancel) "Batalkan Pesanan" else "Tolak Bukti",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Kembali")
                    }
                }
            )
        }
        AdminOrderActionType.MARK_READY -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = cardColor,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = "Tandai Siap Diambil?",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Text(
                        text = "Status pesanan $invoiceLabel akan diubah menjadi SIAP DIAMBIL.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { onConfirm("SIAP_DIAMBIL", null) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakeryMaroon,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Ya, Siap Diambil", fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                }
            )
        }
        AdminOrderActionType.COMPLETE -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = cardColor,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = "Selesaikan Pesanan?",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Text(
                        text = "Pesanan $invoiceLabel akan ditandai SELESAI. Status pesanan yang sudah selesai tidak dapat diubah kembali.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { onConfirm("SELESAI", null) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakerySuccess,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Ya, Selesaikan", fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: OrderResponse,
    cardColor: Color,
    isBusy: Boolean,
    onRequestAction: (AdminOrderActionType) -> Unit
) {
    val normalizedOrderStatus = order.statusPesanan.trim().uppercase(Locale.ROOT)
    val normalizedPaymentStatus = order.statusPembayaran.trim().uppercase(Locale.ROOT)
    val (orderBg, orderFg) = adminOrderStatusStyle(normalizedOrderStatus)
    val (payBg, payFg) = adminPaymentStatusStyle(normalizedPaymentStatus)
    val proofUrl = remember(order.buktiBayarUrl) { resolveAdminMediaUrl(order.buktiBayarUrl) }
    var isProofLoading by remember(proofUrl) { mutableStateOf(proofUrl != null) }
    var isProofError by remember(proofUrl) { mutableStateOf(false) }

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
                Text(
                    text = order.kodeInvoice.ifBlank { "Order #${order.idOrder}" },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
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
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${order.namaPembeli?.takeIf { it.isNotBlank() } ?: "-"} (${order.noHpPembeli?.takeIf { it.isNotBlank() } ?: "-"})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                val formattedPickup = order.tanggalPengambilan
                    ?.takeIf { it.isNotBlank() }
                    ?.let { " • Ambil: ${formatAdminOrderDate(it)}" }
                    .orEmpty()
                Text(
                    text = "Batch: ${order.namaBatch?.takeIf { it.isNotBlank() } ?: "-"}$formattedPickup",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "• ${item.namaProduk?.takeIf { it.isNotBlank() } ?: "Produk #${item.idProduct}"} × ${item.jumlah}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatAdminOrderRupiah(item.subtotal),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!order.catatan.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Catatan: ${order.catatan.trim()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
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
                    text = formatAdminOrderRupiah(order.totalHarga),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Tampilkan Bukti Pembayaran Pembeli
            Spacer(modifier = Modifier.height(12.dp))
            if (proofUrl != null) {
                Text(
                    text = "Bukti Pembayaran Pembeli",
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
                            .height(180.dp)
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
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BakeryErrorSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Belum ada bukti pembayaran",
                        style = MaterialTheme.typography.labelMedium,
                        color = BakeryError,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Tombol Aksi Cepat Admin sesuai status saat ini
            val hasActions = normalizedOrderStatus in listOf("MENUNGGU_BAYAR", "DIPROSES", "SIAP_DIAMBIL")
            if (hasActions) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (normalizedOrderStatus) {
                        "MENUNGGU_BAYAR" -> {
                            Button(
                                onClick = { onRequestAction(AdminOrderActionType.VERIFY_AND_PROCESS) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BakeryMaroon,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Verifikasi & Proses",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = { onRequestAction(AdminOrderActionType.REJECT_DIALOG) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, BakeryError),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BakeryError)
                            ) {
                                Text(
                                    text = if (proofUrl != null && normalizedPaymentStatus != "DITOLAK") {
                                        "Tolak"
                                    } else {
                                        "Batalkan"
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        "DIPROSES" -> {
                            Button(
                                onClick = { onRequestAction(AdminOrderActionType.MARK_READY) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BakeryMaroon,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Tandai Siap Diambil", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        "SIAP_DIAMBIL" -> {
                            Button(
                                onClick = { onRequestAction(AdminOrderActionType.COMPLETE) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BakerySuccess,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Selesaikan Pesanan", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatAdminOrderFilter(status: String): String {
    return when (status.uppercase(Locale.ROOT)) {
        "ALL" -> "Semua"
        "MENUNGGU_BAYAR" -> "Menunggu Bayar"
        "DIPROSES" -> "Diproses"
        "SIAP_DIAMBIL" -> "Siap Diambil"
        "SELESAI" -> "Selesai"
        "DIBATALKAN" -> "Dibatalkan"
        else -> status.replace("_", " ")
    }
}

private fun adminOrderStatusStyle(status: String): Pair<Color, Color> {
    return when (status.uppercase(Locale.ROOT)) {
        "MENUNGGU_BAYAR" -> BakeryCaramelSoft to BakeryToastedCrust
        "DIPROSES" -> BakeryInfoSoft to BakeryInfo
        "SIAP_DIAMBIL" -> BakerySoftRose to BakeryMaroon
        "SELESAI" -> BakerySuccessSoft to BakerySuccess
        "DIBATALKAN" -> BakeryErrorSoft to BakeryError
        else -> BakeryCaramelSoft to BakeryToastedCrust
    }
}

private fun adminPaymentStatusStyle(status: String): Pair<Color, Color> {
    return when (status.uppercase(Locale.ROOT)) {
        "TERVERIFIKASI" -> BakerySuccessSoft to BakerySuccess
        "MENUNGGU_VERIFIKASI" -> BakeryInfoSoft to BakeryInfo
        "DITOLAK" -> BakeryErrorSoft to BakeryError
        else -> BakeryCaramelSoft to BakeryToastedCrust
    }
}

private fun parseAdminOrderUtcIso(raw: String): Date? {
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

private fun formatAdminOrderDate(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "-"
    parseAdminOrderUtcIso(trimmed)?.let { date ->
        val out = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return out.format(date)
    }
    val match = ADMIN_ORDER_ISO_DATE_REGEX.find(trimmed) ?: return trimmed.take(10)
    val (year, month, day) = match.destructured
    return "$day/$month/$year"
}

private fun formatAdminOrderRupiah(amount: Double): String {
    val numberFormat = NumberFormat.getNumberInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }
    return "Rp ${numberFormat.format(amount)}"
}

private fun resolveAdminMediaUrl(url: String?): String? {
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