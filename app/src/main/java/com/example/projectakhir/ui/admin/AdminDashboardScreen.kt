package com.example.projectakhir.ui.admin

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.model.Product
import com.example.projectakhir.data.remote.PoScheduleRequest
import com.example.projectakhir.data.remote.ProductRequest
import com.example.projectakhir.ui.screen.AdminOrdersTab
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import com.example.projectakhir.ui.viewmodel.PoViewModel
import com.example.projectakhir.ui.viewmodel.ProductViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    productViewModel: ProductViewModel,
    poViewModel: PoViewModel,
    orderViewModel: OrderViewModel,
    onLogout: () -> Unit
) {
    val productState by productViewModel.uiState.collectAsState()
    val poState by poViewModel.uiState.collectAsState()
    val orderState by orderViewModel.uiState.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Produk", "Jadwal PO", "Pesanan")

    // State Dialog Produk
    var showProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }

    // State Dialog Jadwal PO
    var showPoDialog by remember { mutableStateOf(false) }
    var editingPo by remember { mutableStateOf<PoSchedule?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        productViewModel.loadProducts()
        poViewModel.loadPoSchedules()
        orderViewModel.loadAllOrders()
    }

    // Tampilkan notifikasi sukses/error di Snackbar
    LaunchedEffect(productState.successMessage, productState.errorMessage) {
        val msg = productState.successMessage ?: productState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            productViewModel.clearMessages()
        }
    }

    LaunchedEffect(poState.successMessage, poState.errorMessage) {
        val msg = poState.successMessage ?: poState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            poViewModel.clearMessages()
        }
    }

    LaunchedEffect(orderState.successMessage, orderState.errorMessage) {
        val msg = orderState.successMessage ?: orderState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            orderViewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Admin DailyBakery", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {
                        productViewModel.loadProducts()
                        poViewModel.loadPoSchedules()
                        orderViewModel.loadAllOrders()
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
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            editingProduct = null
                            showProductDialog = true
                        } else {
                            editingPo = null
                            showPoDialog = true
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminProductTab(
                    products = productState.products,
                    isLoading = productState.isLoading,
                    onSearch = { query -> productViewModel.loadProducts(search = query) },
                    onEdit = { product ->
                        editingProduct = product
                        showProductDialog = true
                    },
                    onDelete = { product ->
                        productViewModel.deleteProduct(product.idProduct)
                    }
                )
                1 -> AdminPoTab(
                    schedules = poState.schedules,
                    isLoading = poState.isLoading,
                    onEdit = { po ->
                        editingPo = po
                        showPoDialog = true
                    },
                    onDelete = { po ->
                        poViewModel.deletePoSchedule(po.idSchedule)
                    }
                )
                2 -> AdminOrdersTab(orderViewModel = orderViewModel)
            }
        }
    }

    if (showProductDialog) {
        ProductFormDialog(
            product = editingProduct,
            onDismiss = { showProductDialog = false },
            onSave = { request ->
                if (editingProduct == null) {
                    productViewModel.createProduct(request) { showProductDialog = false }
                } else {
                    productViewModel.updateProduct(editingProduct!!.idProduct, request) {
                        showProductDialog = false
                    }
                }
            }
        )
    }

    if (showPoDialog) {
        PoFormDialog(
            schedule = editingPo,
            onDismiss = { showPoDialog = false },
            onSave = { request ->
                if (editingPo == null) {
                    poViewModel.createPoSchedule(request) { showPoDialog = false }
                } else {
                    poViewModel.updatePoSchedule(editingPo!!.idSchedule, request) {
                        showPoDialog = false
                    }
                }
            }
        )
    }
}

@Composable
private fun AdminProductTab(
    products: List<Product>,
    isLoading: Boolean,
    onSearch: (String) -> Unit,
    onEdit: (Product) -> Unit,
    onDelete: (Product) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val rupiahFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply { maximumFractionDigits = 0 }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                onSearch(it)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari produk...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (products.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada produk. Tekan + untuk menambah.")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(products) { product ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.namaProduk, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${product.kategori.replace("_", " ")} • ${rupiahFormat.format(product.harga)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (product.isAvailable) "Tersedia" else "Habis",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (product.isAvailable) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                                )
                            }
                            IconButton(onClick = { onEdit(product) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { onDelete(product) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Hapus",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPoTab(
    schedules: List<PoSchedule>,
    isLoading: Boolean,
    onEdit: (PoSchedule) -> Unit,
    onDelete: (PoSchedule) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (schedules.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada jadwal PO. Tekan + untuk membuat.")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(schedules) { po ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(po.namaBatch, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Ambil: ${po.tanggalPengambilan.take(10)} | Status: ${po.statusPo}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Kuota: ${po.kuotaTerisi} / ${po.kuotaMaksimal}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { onEdit(po) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { onDelete(po) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Hapus",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductFormDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onSave: (ProductRequest) -> Unit
) {
    val categories = listOf("ROTI_MANIS", "PASTRY", "SOURDOUGH", "CAKE", "LAINNYA")
    var nama by remember { mutableStateOf(product?.namaProduk ?: "") }
    var kategori by remember { mutableStateOf(product?.kategori ?: categories.first()) }
    var deskripsi by remember { mutableStateOf(product?.deskripsi ?: "") }
    var hargaText by remember { mutableStateOf(product?.harga?.toInt()?.toString() ?: "") }
    var isAvailable by remember { mutableStateOf(product?.isAvailable ?: true) }
    var expandedKategori by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (product == null) "Tambah Produk" else "Edit Produk") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Produk") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box {
                    OutlinedButton(
                        onClick = { expandedKategori = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kategori: ${kategori.replace("_", " ")}")
                    }
                    DropdownMenu(
                        expanded = expandedKategori,
                        onDismissRequest = { expandedKategori = false }
                    ) {
                        categories.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.replace("_", " ")) },
                                onClick = {
                                    kategori = item
                                    expandedKategori = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = hargaText,
                    onValueChange = { hargaText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (Opsional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isAvailable, onCheckedChange = { isAvailable = it })
                    Text("Tersedia untuk PO")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val harga = hargaText.toDoubleOrNull() ?: 0.0
                    if (nama.isNotBlank() && harga > 0) {
                        onSave(
                            ProductRequest(
                                namaProduk = nama.trim(),
                                kategori = kategori,
                                deskripsi = deskripsi.trim().ifBlank { null },
                                harga = harga,
                                isAvailable = isAvailable
                            )
                        )
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun PoFormDialog(
    schedule: PoSchedule?,
    onDismiss: () -> Unit,
    onSave: (PoScheduleRequest) -> Unit
) {
    val statuses = listOf("OPEN", "FULL", "CLOSED")
    var namaBatch by remember { mutableStateOf(schedule?.namaBatch ?: "") }
    var batasPemesanan by remember {
        mutableStateOf(schedule?.batasPemesanan?.take(16)?.replace("T", " ") ?: "2026-12-15 18:00")
    }
    var tanggalAmbil by remember {
        mutableStateOf(schedule?.tanggalPengambilan?.take(10) ?: "2026-12-16")
    }
    var kuotaText by remember { mutableStateOf(schedule?.kuotaMaksimal?.toString() ?: "30") }
    var statusPo by remember { mutableStateOf(schedule?.statusPo ?: "OPEN") }
    var expandedStatus by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (schedule == null) "Buat Jadwal PO" else "Edit Jadwal PO") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = namaBatch,
                    onValueChange = { namaBatch = it },
                    label = { Text("Nama Batch (cth: PO Batch 1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = batasPemesanan,
                    onValueChange = { batasPemesanan = it },
                    label = { Text("Batas Pesan (YYYY-MM-DD HH:MM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tanggalAmbil,
                    onValueChange = { tanggalAmbil = it },
                    label = { Text("Tanggal Ambil (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = kuotaText,
                    onValueChange = { kuotaText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Kuota Maksimal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (schedule != null) {
                    Box {
                        OutlinedButton(
                            onClick = { expandedStatus = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Status PO: $statusPo")
                        }
                        DropdownMenu(
                            expanded = expandedStatus,
                            onDismissRequest = { expandedStatus = false }
                        ) {
                            statuses.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        statusPo = item
                                        expandedStatus = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val kuota = kuotaText.toIntOrNull() ?: 0
                    if (namaBatch.isNotBlank() && kuota > 0) {
                        onSave(
                            PoScheduleRequest(
                                namaBatch = namaBatch.trim(),
                                batasPemesanan = batasPemesanan.trim(),
                                tanggalPengambilan = tanggalAmbil.trim(),
                                kuotaMaksimal = kuota,
                                statusPo = statusPo
                            )
                        )
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}