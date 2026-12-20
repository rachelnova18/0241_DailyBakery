package com.example.projectakhir.ui.screen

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.projectakhir.data.model.OrderResponse
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AdminOrdersTab(orderViewModel: OrderViewModel) {
    val uiState by orderViewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf("ALL") }
    val filters = listOf("ALL", "MENUNGGU_BAYAR", "DIPROSES", "SIAP_DIAMBIL", "SELESAI", "DIBATALKAN")

    val formatter = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }

    LaunchedEffect(selectedFilter) {
        orderViewModel.loadAllOrders(statusPesanan = if (selectedFilter == "ALL") null else selectedFilter)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Filter Chip Status
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { status ->
                FilterChip(
                    selected = selectedFilter == status,
                    onClick = { selectedFilter = status },
                    label = { Text(status) }
                )
            }
        }

        uiState.successMessage?.let { msg ->
            Text(
                msg,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                uiState.isLoading && uiState.orders.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.orders.isEmpty() -> {
                    Text(
                        "Belum ada pesanan pada status ini",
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
                            AdminOrderCard(
                                order = order,
                                formatter = formatter,
                                onUpdateStatus = { newStatus, newPayStatus ->
                                    orderViewModel.updateOrderStatus(order.idOrder, newStatus, newPayStatus)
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
private fun AdminOrderCard(
    order: OrderResponse,
    formatter: NumberFormat,
    onUpdateStatus: (statusPesanan: String, statusPembayaran: String?) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(order.kodeInvoice, fontWeight = FontWeight.Bold)
                Text(order.statusPesanan, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }

            Text(
                "Pembeli: ${order.namaPembeli ?: "-"} (${order.noHpPembeli ?: "-"})",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                "Batch: ${order.namaBatch ?: "-"} • Total: ${formatter.format(order.totalHarga)}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))
            order.items.forEach { item ->
                Text("• ${item.namaProduk ?: "Produk #${item.idProduct}"} x${item.jumlah}", style = MaterialTheme.typography.bodySmall)
            }

            // Tampilkan Bukti Pembayaran Pembeli
            Spacer(modifier = Modifier.height(8.dp))
            if (!order.buktiBayarUrl.isNullOrBlank()) {
                Text(
                    "Bukti Pembayaran Pembeli:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                AsyncImage(
                    model = "http://127.0.0.1:3000${order.buktiBayarUrl}",
                    contentDescription = "Bukti Bayar",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = "Belum ada bukti pembayaran",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tombol Aksi Cepat Admin sesuai status saat ini
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (order.statusPesanan) {
                    "MENUNGGU_BAYAR" -> {
                        Button(onClick = { onUpdateStatus("DIPROSES", "TERVERIFIKASI") }) {
                            Text("Verifikasi & Proses")
                        }
                        OutlinedButton(onClick = { onUpdateStatus("DIBATALKAN", "DITOLAK") }) {
                            Text("Tolak")
                        }
                    }
                    "DIPROSES" -> {
                        Button(onClick = { onUpdateStatus("SIAP_DIAMBIL", null) }) {
                            Text("Siap Diambil")
                        }
                    }
                    "SIAP_DIAMBIL" -> {
                        Button(onClick = { onUpdateStatus("SELESAI", null) }) {
                            Text("Selesaikan")
                        }
                    }
                }
            }
        }
    }
}