package com.example.projectakhir.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.projectakhir.data.model.OrderResponse
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryScreen(
    orderViewModel: OrderViewModel,
    onBack: () -> Unit
) {
    val uiState by orderViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedOrderIdForUpload by remember { mutableStateOf<Int?>(null) }

    val formatter = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val orderId = selectedOrderIdForUpload
        if (uri != null && orderId != null) {
            orderViewModel.uploadPaymentProof(context, orderId, uri)
        }
    }

    LaunchedEffect(Unit) {
        orderViewModel.loadMyOrders()
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            orderViewModel.clearMessages()
        }
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            orderViewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Pesanan Saya") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { orderViewModel.loadMyOrders() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading && uiState.orders.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.orders.isEmpty() -> {
                    Text(
                        "Belum ada pesanan",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.orders, key = { it.idOrder }) { order ->
                            OrderHistoryCard(
                                order = order,
                                formatter = formatter,
                                isLoading = uiState.isLoading,
                                onUploadClick = {
                                    selectedOrderIdForUpload = order.idOrder
                                    galleryLauncher.launch("image/*")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(
    order: OrderResponse,
    formatter: NumberFormat,
    isLoading: Boolean,
    onUploadClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.kodeInvoice, fontWeight = FontWeight.Bold)
                AssistChip(
                    onClick = {},
                    label = { Text(order.statusPesanan, style = MaterialTheme.typography.labelSmall) }
                )
            }

            order.namaBatch?.let {
                Text(
                    "Batch: $it • Ambil: ${order.tanggalPengambilan?.take(10) ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            order.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${item.namaProduk ?: "Produk #${item.idProduct}"} x${item.jumlah}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(formatter.format(item.subtotal), style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (!order.catatan.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Catatan: ${order.catatan}", style = MaterialTheme.typography.bodySmall)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Bayar: ${order.statusPembayaran}", style = MaterialTheme.typography.labelMedium)
                Text(
                    formatter.format(order.totalHarga),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Tampilkan foto bukti bayar jika sudah diunggah
            if (!order.buktiBayarUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Bukti Pembayaran:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                AsyncImage(
                    model = "http://127.0.0.1:3000${order.buktiBayarUrl}",
                    contentDescription = "Bukti Bayar",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            // Tombol upload muncul selama pesanan masih MENUNGGU_BAYAR atau pembayaran DITOLAK
            if (order.statusPesanan == "MENUNGGU_BAYAR" || order.statusPembayaran == "DITOLAK") {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onUploadClick,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (order.buktiBayarUrl.isNullOrBlank()) "Upload Bukti Bayar" else "Ganti Bukti Bayar"
                    )
                }
            }
        }
    }
}