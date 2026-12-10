package com.example.projectakhir.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.model.Product
import com.example.projectakhir.ui.viewmodel.PoViewModel
import com.example.projectakhir.ui.viewmodel.ProductViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePoScreen(
    productViewModel: ProductViewModel,
    poViewModel: PoViewModel,
    onLogout: () -> Unit
) {
    val productState by productViewModel.uiState.collectAsState()
    val poState by poViewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    val categories = listOf("ALL", "ROTI_MANIS", "PASTRY", "SOURDOUGH", "CAKE", "LAINNYA")

    // Muat data otomatis saat layar pertama kali dibuka
    LaunchedEffect(Unit) {
        poViewModel.loadPoSchedules(status = "OPEN")
        productViewModel.loadProducts()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("DailyBakery", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Pre-Order Roti & Pastry",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        poViewModel.loadPoSchedules(status = "OPEN")
                        productViewModel.loadProducts(search = searchQuery, kategori = productState.selectedCategory)
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            // 1. BAGIAN JADWAL OPEN PO
            item {
                Text(
                    text = "Jadwal Open PO Aktif",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                when {
                    poState.isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                    poState.schedules.isEmpty() -> {
                        Text(
                            text = "Belum ada jadwal PO yang sedang dibuka.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(poState.schedules) { schedule ->
                                PoScheduleCard(schedule = schedule)
                            }
                        }
                    }
                }
            }

            // 2. SEARCH BAR PRODUK
            item {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        productViewModel.loadProducts(
                            search = it,
                            kategori = productState.selectedCategory
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Cari roti, pastry, sourdough...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                    singleLine = true
                )
            }

            // 3. FILTER KATEGORI
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        FilterChip(
                            selected = productState.selectedCategory == category,
                            onClick = {
                                productViewModel.loadProducts(
                                    search = searchQuery,
                                    kategori = category
                                )
                            },
                            label = { Text(category.replace("_", " ")) }
                        )
                    }
                }
            }

            // 4. JUDUL KATALOG PRODUK
            item {
                Text(
                    text = "Katalog Menu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // 5. DAFTAR PRODUK
            if (productState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (productState.errorMessage != null) {
                item {
                    Text(
                        text = productState.errorMessage ?: "Terjadi kesalahan",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else if (productState.products.isEmpty()) {
                item {
                    Text(
                        text = "Menu tidak ditemukan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(productState.products) { product ->
                    ProductCatalogCard(product = product)
                }
            }
        }
    }
}

@Composable
private fun PoScheduleCard(schedule: PoSchedule) {
    ElevatedCard(
        modifier = Modifier.width(240.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = schedule.namaBatch,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = {},
                    label = { Text(schedule.statusPo, style = MaterialTheme.typography.labelSmall) }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ambil: ${schedule.tanggalPengambilan.take(10)}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Kuota: ${schedule.kuotaTerisi} / ${schedule.kuotaMaksimal}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ProductCatalogCard(product: Product) {
    val rupiahFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
            maximumFractionDigits = 0
        }
    }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.namaProduk,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = rupiahFormat.format(product.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = product.kategori.replace("_", " "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            if (!product.deskripsi.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (product.isAvailable) "Tersedia untuk PO" else "Stok Habis",
                style = MaterialTheme.typography.labelSmall,
                color = if (product.isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}