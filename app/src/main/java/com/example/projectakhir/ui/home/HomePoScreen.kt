package com.example.projectakhir.ui.home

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.model.Product
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import com.example.projectakhir.ui.viewmodel.PoViewModel
import com.example.projectakhir.ui.viewmodel.ProductViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePoScreen(
    productViewModel: ProductViewModel,
    poViewModel: PoViewModel,
    orderViewModel: OrderViewModel,
    onNavigateToCart: () -> Unit,
    onNavigateToOrderHistory: () -> Unit,
    onLogout: () -> Unit
) {
    val productState by productViewModel.uiState.collectAsState()
    val poState by poViewModel.uiState.collectAsState()
    val orderState by orderViewModel.uiState.collectAsState()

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
                    // Tombol Riwayat Pesanan
                    IconButton(onClick = onNavigateToOrderHistory) {
                        Icon(Icons.Default.List, contentDescription = "Riwayat Pesanan")
                    }
                    // Tombol Keranjang dengan Badge
                    IconButton(onClick = onNavigateToCart) {
                        BadgedBox(
                            badge = {
                                if (orderState.totalCartItems > 0) {
                                    Badge { Text("${orderState.totalCartItems}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Keranjang")
                        }
                    }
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
        },
        floatingActionButton = {
            if (orderState.totalCartItems > 0) {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToCart,
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    text = { Text("Keranjang (${orderState.totalCartItems})") }
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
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
                    val qtyInCart = orderState.cart[product.idProduct]?.jumlah ?: 0
                    ProductCatalogCard(
                        product = product,
                        qtyInCart = qtyInCart,
                        onAddToCart = {
                            orderViewModel.addToCart(
                                idProduct = product.idProduct,
                                namaProduk = product.namaProduk,
                                harga = product.harga.toDouble()
                            )
                        }
                    )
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
private fun ProductCatalogCard(
    product: Product,
    qtyInCart: Int,
    onAddToCart: () -> Unit
) {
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
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (product.isAvailable) "Tersedia untuk PO" else "Stok Habis",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (product.isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                FilledTonalButton(
                    onClick = onAddToCart,
                    enabled = product.isAvailable,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (qtyInCart > 0) "Keranjang ($qtyInCart)" else "Keranjang")
                }
            }
        }
    }
}