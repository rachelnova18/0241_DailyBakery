package com.example.projectakhir.ui.admin

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.model.Product
import com.example.projectakhir.data.remote.PoScheduleRequest
import com.example.projectakhir.data.remote.ProductRequest
import com.example.projectakhir.data.remote.RetrofitClient
import com.example.projectakhir.ui.screen.AdminOrdersTab
import com.example.projectakhir.ui.theme.BakeryCaramel
import com.example.projectakhir.ui.theme.BakeryCaramelSoft
import com.example.projectakhir.ui.theme.BakeryCard
import com.example.projectakhir.ui.theme.BakeryError
import com.example.projectakhir.ui.theme.BakeryErrorSoft
import com.example.projectakhir.ui.theme.BakeryMaroon
import com.example.projectakhir.ui.theme.BakerySoftRose
import com.example.projectakhir.ui.theme.BakerySuccess
import com.example.projectakhir.ui.theme.BakerySuccessSoft
import com.example.projectakhir.ui.theme.BakeryToastedCrust
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import com.example.projectakhir.ui.viewmodel.PoViewModel
import com.example.projectakhir.ui.viewmodel.ProductViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val MAX_PRODUCT_NAME_LENGTH = 120
private const val MAX_PRODUCT_DESC_LENGTH = 2000
private const val MAX_PRODUCT_PRICE = 9999999999L // Aman dalam batas DECIMAL(12,2)
private const val MAX_PRODUCT_IMAGE_BYTES = 2L * 1024L * 1024L // Maksimal 2 MB
private const val MAX_BATCH_NAME_LENGTH = 100

private val ALLOWED_PRODUCT_IMAGE_MIMES = setOf(
    "image/jpeg",
    "image/jpg",
    "image/png",
    "image/webp"
)

private val ADMIN_DATE_ONLY_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})$""")
private val ADMIN_DATETIME_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})(?::(\d{2}))?$""")
private val ADMIN_ISO_DATE_PREFIX_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})""")
private val ADMIN_ISO_DATETIME_PREFIX_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})(?:[T ](\d{2}):(\d{2}))?""")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    productViewModel: ProductViewModel,
    poViewModel: PoViewModel,
    orderViewModel: OrderViewModel,
    onOpenReviews: (productId: Int, productName: String) -> Unit,
    onLogout: () -> Unit
) {
    val productState by productViewModel.uiState.collectAsState()
    val poState by poViewModel.uiState.collectAsState()
    val orderState by orderViewModel.uiState.collectAsState()
    val context = LocalContext.current

    val isDark = isSystemInDarkTheme()
    val cardColor = if (isDark) MaterialTheme.colorScheme.surface else BakeryCard

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Produk", "Jadwal PO", "Pesanan")

    var productSearchQuery by rememberSaveable { mutableStateOf("") }
    var poSearchQuery by rememberSaveable { mutableStateOf("") }

    var productLoadError by remember { mutableStateOf<String?>(null) }
    var poLoadError by remember { mutableStateOf<String?>(null) }
    var productDialogError by remember { mutableStateOf<String?>(null) }
    var poDialogError by remember { mutableStateOf<String?>(null) }

    // State Dialog Produk
    var showProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    // State Dialog Jadwal PO
    var showPoDialog by remember { mutableStateOf(false) }
    var editingPo by remember { mutableStateOf<PoSchedule?>(null) }
    var poToDelete by remember { mutableStateOf<PoSchedule?>(null) }

    // State Dialog Logout
    var showLogoutDialog by remember { mutableStateOf(false) }

    val isAnyLoading = productState.isLoading || poState.isLoading || orderState.isLoading
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        productLoadError = null
        poLoadError = null
        productViewModel.loadProducts(
            search = productSearchQuery.trim(),
            kategori = "ALL"
        )
        poViewModel.loadPoSchedules(
            status = "ALL",
            search = poSearchQuery.trim()
        )
        orderViewModel.loadAllOrders()
    }

    LaunchedEffect(productState.products) {
        if (productState.products.isNotEmpty()) {
            productLoadError = null
        }
    }

    LaunchedEffect(poState.schedules) {
        if (poState.schedules.isNotEmpty()) {
            poLoadError = null
        }
    }

    LaunchedEffect(productState.successMessage, productState.errorMessage) {
        productState.errorMessage?.let { msg ->
            if (showProductDialog) {
                productDialogError = msg
            } else if (productState.products.isEmpty()) {
                productLoadError = msg
            }
            snackbarHostState.showSnackbar(msg)
            productViewModel.clearMessages()
        }
        productState.successMessage?.let { msg ->
            productLoadError = null
            snackbarHostState.showSnackbar(msg)
            productViewModel.clearMessages()
        }
    }

    LaunchedEffect(poState.successMessage, poState.errorMessage) {
        poState.errorMessage?.let { msg ->
            if (showPoDialog) {
                poDialogError = msg
            } else if (poState.schedules.isEmpty()) {
                poLoadError = msg
            }
            snackbarHostState.showSnackbar(msg)
            poViewModel.clearMessages()
        }
        poState.successMessage?.let { msg ->
            poLoadError = null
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
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BakeryMaroon,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(
                            text = "Admin DailyBakery",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Kelola produk, jadwal PO & pesanan",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    IconButton(
                        enabled = !isAnyLoading,
                        onClick = {
                            productLoadError = null
                            poLoadError = null
                            productViewModel.loadProducts(
                                search = productSearchQuery.trim(),
                                kategori = "ALL"
                            )
                            poViewModel.loadPoSchedules()
                            orderViewModel.loadAllOrders()
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0 && !productState.isLoading) {
                            editingProduct = null
                            productDialogError = null
                            showProductDialog = true
                        } else if (selectedTab == 1 && !poState.isLoading) {
                            editingPo = null
                            poDialogError = null
                            showPoDialog = true
                        }
                    },
                    containerColor = BakeryMaroon,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(18.dp)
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
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = cardColor,
                contentColor = BakeryMaroon,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = BakeryMaroon
                        )
                    }
                },
                divider = {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        selectedContentColor = BakeryMaroon,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                }
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminProductTab(
                    products = productState.products,
                    searchQuery = productSearchQuery,
                    isLoading = productState.isLoading,
                    loadError = productLoadError,
                    cardColor = cardColor,
                    onSearchChange = { query ->
                        productSearchQuery = query
                        productLoadError = null
                        productViewModel.loadProducts(search = query.trim())
                    },
                    onRetry = {
                        productLoadError = null
                        productViewModel.loadProducts(
                            search = productSearchQuery.trim(),
                            kategori = "ALL"
                        )
                    },
                    onOpenReviews = { product ->
                        onOpenReviews(product.idProduct, product.namaProduk)
                    },
                    onEdit = { product ->
                        editingProduct = product
                        productDialogError = null
                        showProductDialog = true
                    },
                    onDeleteRequest = { product ->
                        if (!productState.isLoading) {
                            productToDelete = product
                        }
                    }
                )
                1 -> AdminPoTab(
                    schedules = poState.schedules,
                    selectedStatus = poState.selectedStatus,
                    searchQuery = poSearchQuery,
                    isLoading = poState.isLoading,
                    loadError = poLoadError,
                    cardColor = cardColor,
                    onStatusSelect = { status ->
                        poLoadError = null
                        poViewModel.loadPoSchedules(
                            status = status,
                            search = poSearchQuery.trim()
                        )
                    },
                    onSearchChange = { query ->
                        poSearchQuery = query
                        poLoadError = null
                        poViewModel.loadPoSchedules(
                            status = poState.selectedStatus,
                            search = query.trim()
                        )
                    },
                    onRetry = {
                        poLoadError = null
                        poViewModel.loadPoSchedules(
                            status = poState.selectedStatus,
                            search = poSearchQuery.trim()
                        )
                    },
                    onResetFilter = {
                        poSearchQuery = ""
                        poLoadError = null
                        poViewModel.loadPoSchedules(status = "ALL", search = "")
                    },
                    onEdit = { po ->
                        editingPo = po
                        poDialogError = null
                        showPoDialog = true
                    },
                    onDeleteRequest = { po ->
                        if (!poState.isLoading) {
                            poToDelete = po
                        }
                    }
                )
                2 -> AdminOrdersTab(orderViewModel = orderViewModel)
            }
        }
    }

    if (showProductDialog) {
        val targetProduct = editingProduct
        ProductFormDialog(
            product = targetProduct,
            isSaving = productState.isLoading,
            serverError = productDialogError,
            cardColor = cardColor,
            onDismiss = {
                if (!productState.isLoading) {
                    showProductDialog = false
                    editingProduct = null
                    productDialogError = null
                }
            },
            onSave = { request, imageUri ->
                productDialogError = null
                if (targetProduct == null) {
                    if (imageUri != null) {
                        productViewModel.createProductWithPhoto(context, request, imageUri) {
                            showProductDialog = false
                            editingProduct = null
                        }
                    } else {
                        productViewModel.createProduct(request) {
                            showProductDialog = false
                            editingProduct = null
                        }
                    }
                } else {
                    if (imageUri != null) {
                        productViewModel.updateProductWithPhoto(
                            context,
                            targetProduct.idProduct,
                            request,
                            imageUri
                        ) {
                            showProductDialog = false
                            editingProduct = null
                        }
                    } else {
                        productViewModel.updateProduct(targetProduct.idProduct, request) {
                            showProductDialog = false
                            editingProduct = null
                        }
                    }
                }
            }
        )
    }

    if (showPoDialog) {
        val targetPo = editingPo
        PoFormDialog(
            schedule = targetPo,
            isSaving = poState.isLoading,
            serverError = poDialogError,
            cardColor = cardColor,
            onDismiss = {
                if (!poState.isLoading) {
                    showPoDialog = false
                    editingPo = null
                    poDialogError = null
                }
            },
            onSave = { request ->
                poDialogError = null
                if (targetPo == null) {
                    poViewModel.createPoSchedule(request) {
                        showPoDialog = false
                        editingPo = null
                    }
                } else {
                    poViewModel.updatePoSchedule(targetPo.idSchedule, request) {
                        showPoDialog = false
                        editingPo = null
                    }
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Produk (REQ-14)
    productToDelete?.let { product ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            containerColor = cardColor,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Hapus Produk?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Produk \"${product.namaProduk}\" akan dihapus permanen. Penghapusan akan ditolak jika produk sudah pernah dipesan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = product.idProduct
                        productToDelete = null
                        productViewModel.deleteProduct(id)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = BakeryError)
                ) {
                    Text("Hapus", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Jadwal PO (REQ-21)
    poToDelete?.let { po ->
        AlertDialog(
            onDismissRequest = { poToDelete = null },
            containerColor = cardColor,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Hapus Jadwal PO?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Jadwal \"${po.namaBatch}\" akan dihapus permanen. Penghapusan akan ditolak jika jadwal sudah memiliki pesanan terkait.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = po.idSchedule
                        poToDelete = null
                        poViewModel.deletePoSchedule(id)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = BakeryError)
                ) {
                    Text("Hapus", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { poToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Konfirmasi Logout Admin (REQ-7)
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = cardColor,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Keluar dari Akun Admin?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Kamu perlu masuk kembali untuk mengelola produk, jadwal PO, dan pesanan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = BakeryError)
                ) {
                    Text("Keluar", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun AdminProductTab(
    products: List<Product>,
    searchQuery: String,
    isLoading: Boolean,
    loadError: String?,
    cardColor: Color,
    onSearchChange: (String) -> Unit,
    onRetry: () -> Unit,
    onOpenReviews: (Product) -> Unit,
    onEdit: (Product) -> Unit,
    onDeleteRequest: (Product) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari produk...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Cari",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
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
        Spacer(modifier = Modifier.height(12.dp))

        when {
            isLoading && products.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BakeryMaroon)
                }
            }
            products.isEmpty() && loadError != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BakeryErrorSoft),
                        modifier = Modifier.fillMaxWidth()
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
                                text = loadError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BakeryError,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = onRetry,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, BakeryError),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BakeryError)
                            ) {
                                Text("Coba Lagi", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            products.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (searchQuery.isNotBlank()) {
                                    "Produk tidak ditemukan untuk \"$searchQuery\"."
                                } else {
                                    "Belum ada produk. Tekan + untuk menambah."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (searchQuery.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(onClick = { onSearchChange("") }) {
                                    Text("Reset Pencarian", color = BakeryMaroon)
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(products, key = { it.idProduct }) { product ->
                        val initial = product.namaProduk
                            .trim()
                            .firstOrNull()
                            ?.uppercaseChar()
                            ?.toString()
                            ?: "B"
                        val imageUrl = remember(product.fotoUrl) {
                            resolveAdminProductImageUrl(product.fotoUrl)
                        }
                        var isImageLoaded by remember(imageUrl) { mutableStateOf(false) }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(BakerySoftRose, BakeryCaramelSoft)
                                                )
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = MaterialTheme.colorScheme.outline,
                                                shape = RoundedCornerShape(14.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!isImageLoaded) {
                                            Text(
                                                text = initial,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontFamily = FontFamily.Serif,
                                                color = BakeryMaroon
                                            )
                                        }
                                        if (imageUrl != null) {
                                            AsyncImage(
                                                model = imageUrl,
                                                contentDescription = product.namaProduk,
                                                contentScale = ContentScale.Crop,
                                                onSuccess = { isImageLoaded = true },
                                                onLoading = { isImageLoaded = false },
                                                onError = { isImageLoaded = false },
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = formatAdminCategory(product.kategori),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (product.isAvailable) {
                                                    BakerySuccessSoft
                                                } else {
                                                    BakeryErrorSoft
                                                }
                                            ) {
                                                Text(
                                                    text = if (product.isAvailable) "Tersedia" else "Habis",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (product.isAvailable) {
                                                        BakerySuccess
                                                    } else {
                                                        BakeryError
                                                    },
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = product.namaProduk,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = formatAdminRupiah(product.harga),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { onOpenReviews(product) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Lihat & Moderasi Ulasan",
                                            tint = BakeryCaramel,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Moderasi Ulasan",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Row {
                                        IconButton(
                                            onClick = { onEdit(product) },
                                            enabled = !isLoading,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = if (!isLoading) BakeryMaroon else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteRequest(product) },
                                            enabled = !isLoading,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus",
                                                tint = if (!isLoading) BakeryError else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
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
}

@Composable
private fun AdminPoTab(
    schedules: List<PoSchedule>,
    selectedStatus: String,
    searchQuery: String,
    isLoading: Boolean,
    loadError: String?,
    cardColor: Color,
    onStatusSelect: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onRetry: () -> Unit,
    onResetFilter: () -> Unit,
    onEdit: (PoSchedule) -> Unit,
    onDeleteRequest: (PoSchedule) -> Unit
) {
    val statusFilters = remember { listOf("ALL", "OPEN", "FULL", "CLOSED") }
    val filteredSchedules = remember(schedules, searchQuery) {
        val keyword = searchQuery.trim()
        if (keyword.isEmpty()) {
            schedules
        } else {
            schedules.filter { it.namaBatch.contains(keyword, ignoreCase = true) }
        }
    }
    val hasActiveFilter = searchQuery.isNotBlank() || selectedStatus != "ALL"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari nama batch PO...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Cari",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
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

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(statusFilters) { status ->
                val isSelected = selectedStatus.equals(status, ignoreCase = true)
                FilterChip(
                    selected = isSelected,
                    onClick = { onStatusSelect(status) },
                    label = {
                        Text(
                            text = if (status == "ALL") "Semua" else status,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BakeryMaroon,
                        selectedLabelColor = Color.White,
                        containerColor = cardColor,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when {
            isLoading && schedules.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BakeryMaroon)
                }
            }
            schedules.isEmpty() && loadError != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BakeryErrorSoft),
                        modifier = Modifier.fillMaxWidth()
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
                                text = loadError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BakeryError,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = onRetry,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, BakeryError),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BakeryError)
                            ) {
                                Text("Coba Lagi", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            filteredSchedules.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (hasActiveFilter) {
                                    "Jadwal PO tidak ditemukan dengan filter saat ini."
                                } else {
                                    "Belum ada jadwal PO. Tekan + untuk membuat."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (hasActiveFilter) {
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(onClick = onResetFilter) {
                                    Text("Reset Filter", color = BakeryMaroon)
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredSchedules, key = { it.idSchedule }) { po ->
                        val maxQuota = po.kuotaMaksimal.coerceAtLeast(1)
                        val filledQuota = po.kuotaTerisi.coerceAtLeast(0)
                        val remaining = (po.kuotaMaksimal - po.kuotaTerisi).coerceAtLeast(0)
                        val progress = (filledQuota.toFloat() / maxQuota.toFloat()).coerceIn(0f, 1f)

                        val rawStatus = po.statusPo.trim().uppercase(Locale.ROOT)
                        val displayStatus = if (rawStatus == "OPEN" && remaining == 0) {
                            "FULL"
                        } else {
                            rawStatus.ifBlank { "-" }
                        }

                        val (statusBg, statusFg) = when (displayStatus) {
                            "OPEN" -> BakerySuccessSoft to BakerySuccess
                            "FULL" -> BakeryCaramelSoft to BakeryToastedCrust
                            else -> BakeryErrorSoft to BakeryError
                        }

                        val barColor = when {
                            progress >= 1f -> BakeryError
                            progress >= 0.8f -> BakeryCaramel
                            else -> BakeryMaroon
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = po.namaBatch.ifBlank { "Jadwal PO" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = statusBg
                                    ) {
                                        Text(
                                            text = displayStatus,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = statusFg,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Ambil: ${formatAdminPoDate(po.tanggalPengambilan)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = "Batas pesan: ${formatAdminPoDeadline(po.batasPemesanan)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 22.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = barColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Kuota: $filledQuota / ${po.kuotaMaksimal}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (remaining == 0) "Kuota penuh" else "Sisa $remaining slot",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (remaining <= 5) {
                                                BakeryToastedCrust
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }

                                    Row {
                                        IconButton(
                                            onClick = { onEdit(po) },
                                            enabled = !isLoading,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = if (!isLoading) BakeryMaroon else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteRequest(po) },
                                            enabled = !isLoading,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus",
                                                tint = if (!isLoading) BakeryError else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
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
}

@Composable
private fun ProductFormDialog(
    product: Product?,
    isSaving: Boolean,
    serverError: String?,
    cardColor: Color,
    onDismiss: () -> Unit,
    onSave: (request: ProductRequest, imageUri: Uri?) -> Unit
) {
    val context = LocalContext.current
    val categories = remember { listOf("ROTI_MANIS", "PASTRY", "SOURDOUGH", "CAKE", "LAINNYA") }
    val initialHarga = remember(product?.idProduct) {
        val h = product?.harga
        if (h != null && h > 0.0) h.toLong().toString() else ""
    }
    val existingImageUrl = remember(product?.idProduct, product?.fotoUrl) {
        resolveAdminProductImageUrl(product?.fotoUrl)
    }

    var nama by remember(product?.idProduct) { mutableStateOf(product?.namaProduk.orEmpty()) }
    var kategori by remember(product?.idProduct) {
        val initial = product?.kategori?.trim()?.uppercase(Locale.ROOT)
        mutableStateOf(if (initial in categories) initial!! else categories.first())
    }
    var deskripsi by remember(product?.idProduct) { mutableStateOf(product?.deskripsi.orEmpty()) }
    var hargaText by remember(product?.idProduct) { mutableStateOf(initialHarga) }
    var isAvailable by remember(product?.idProduct) { mutableStateOf(product?.isAvailable ?: true) }
    var expandedKategori by remember { mutableStateOf(false) }

    var selectedImageUri by remember(product?.idProduct) { mutableStateOf<Uri?>(null) }
    var removeCurrentPhoto by remember(product?.idProduct) { mutableStateOf(false) }
    var photoError by remember(product?.idProduct) { mutableStateOf<String?>(null) }

    val previewModel: Any? = selectedImageUri ?: if (!removeCurrentPhoto) existingImageUrl else null
    var isPreviewLoading by remember(previewModel) { mutableStateOf(previewModel != null) }
    var isPreviewError by remember(previewModel) { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val validationError = validatePickedProductImage(context, uri)
            if (validationError != null) {
                photoError = validationError
            } else {
                photoError = null
                selectedImageUri = uri
                removeCurrentPhoto = false
            }
        }
    }

    var namaError by remember(product?.idProduct) { mutableStateOf<String?>(null) }
    var hargaError by remember(product?.idProduct) { mutableStateOf<String?>(null) }
    var deskripsiError by remember(product?.idProduct) { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = cardColor,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (product == null) "Tambah Produk" else "Edit Produk",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                serverError?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BakeryErrorSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = BakeryError,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Bagian Foto Produk (Opsional)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Foto Produk (Opsional)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (photoError != null) {
                                BakeryError
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(BakerySoftRose, BakeryCaramelSoft)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (previewModel != null && !isPreviewError) {
                                AsyncImage(
                                    model = previewModel,
                                    contentDescription = "Preview Foto Produk",
                                    contentScale = ContentScale.Crop,
                                    onLoading = {
                                        isPreviewLoading = true
                                        isPreviewError = false
                                    },
                                    onSuccess = {
                                        isPreviewLoading = false
                                        isPreviewError = false
                                    },
                                    onError = {
                                        isPreviewLoading = false
                                        isPreviewError = true
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )

                                if (isPreviewLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.5.dp,
                                        color = BakeryMaroon
                                    )
                                }

                                if (selectedImageUri != null) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = BakeryMaroon.copy(alpha = 0.9f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = "Foto baru",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            } else if (previewModel != null && isPreviewError) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = BakeryMaroon,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Gagal memuat gambar",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BakeryMaroon,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = BakeryMaroon.copy(alpha = 0.75f),
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (removeCurrentPhoto && existingImageUrl != null) {
                                            "Foto akan dihapus saat disimpan"
                                        } else {
                                            "Belum ada foto produk"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BakeryMaroon.copy(alpha = 0.8f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            enabled = !isSaving,
                            onClick = {
                                if (!isSaving) {
                                    try {
                                        galleryLauncher.launch("image/*")
                                    } catch (_: ActivityNotFoundException) {
                                        photoError = "Aplikasi galeri tidak ditemukan di perangkat."
                                    } catch (_: Exception) {
                                        photoError = "Gagal membuka pemilih gambar."
                                    }
                                }
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, BakeryMaroon),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BakeryMaroon),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (previewModel == null) "Pilih Foto" else "Ganti Foto",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }

                        when {
                            selectedImageUri != null -> {
                                TextButton(
                                    enabled = !isSaving,
                                    onClick = {
                                        selectedImageUri = null
                                        photoError = null
                                    }
                                ) {
                                    Text("Batalkan", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            existingImageUrl != null && !removeCurrentPhoto -> {
                                TextButton(
                                    enabled = !isSaving,
                                    onClick = {
                                        removeCurrentPhoto = true
                                        photoError = null
                                    }
                                ) {
                                    Text("Hapus Foto", color = BakeryError)
                                }
                            }
                            existingImageUrl != null && removeCurrentPhoto -> {
                                TextButton(
                                    enabled = !isSaving,
                                    onClick = {
                                        removeCurrentPhoto = false
                                        photoError = null
                                    }
                                ) {
                                    Text("Urungkan", color = BakeryMaroon)
                                }
                            }
                        }
                    }

                    Text(
                        text = photoError ?: if (removeCurrentPhoto && existingImageUrl != null && selectedImageUri == null) {
                            "Foto lama akan dihapus setelah menekan Simpan."
                        } else {
                            "Format JPG, PNG, atau WEBP • Maks. 2 MB"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (photoError != null || (removeCurrentPhoto && existingImageUrl != null && selectedImageUri == null)) {
                            BakeryError
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        namaError = null
                    },
                    enabled = !isSaving,
                    label = { Text("Nama Produk") },
                    isError = namaError != null,
                    supportingText = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = namaError ?: "Wajib diisi")
                            Text(text = "${nama.trim().length}/$MAX_PRODUCT_NAME_LENGTH")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Box {
                    OutlinedButton(
                        onClick = { if (!isSaving) expandedKategori = true },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kategori: ${formatAdminCategory(kategori)}")
                    }
                    DropdownMenu(
                        expanded = expandedKategori,
                        onDismissRequest = { expandedKategori = false },
                        modifier = Modifier.background(cardColor)
                    ) {
                        categories.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(formatAdminCategory(item)) },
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
                    onValueChange = { input ->
                        hargaText = input.filter { ch -> ch.isDigit() }.take(10)
                        hargaError = null
                    },
                    enabled = !isSaving,
                    label = { Text("Harga (Rp)") },
                    isError = hargaError != null,
                    supportingText = {
                        Text(text = hargaError ?: "Harus lebih dari 0")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = {
                        deskripsi = it
                        deskripsiError = null
                    },
                    enabled = !isSaving,
                    label = { Text("Deskripsi (Opsional)") },
                    isError = deskripsiError != null,
                    supportingText = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = deskripsiError ?: "Opsional")
                            Text(text = "${deskripsi.trim().length}/$MAX_PRODUCT_DESC_LENGTH")
                        }
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isAvailable,
                        onCheckedChange = { if (!isSaving) isAvailable = it },
                        enabled = !isSaving,
                        colors = CheckboxDefaults.colors(
                            checkedColor = BakeryMaroon,
                            checkmarkColor = Color.White
                        )
                    )
                    Text(
                        text = "Tersedia untuk PO",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    val trimmedNama = nama.trim()
                    val trimmedDesc = deskripsi.trim()
                    val parsedHarga = hargaText.toLongOrNull()

                    val nextNamaError = when {
                        trimmedNama.isEmpty() -> "Nama produk wajib diisi."
                        trimmedNama.length > MAX_PRODUCT_NAME_LENGTH ->
                            "Maksimal $MAX_PRODUCT_NAME_LENGTH karakter."
                        else -> null
                    }
                    val nextHargaError = when {
                        hargaText.isBlank() || parsedHarga == null -> "Harga wajib diisi."
                        parsedHarga <= 0L -> "Harga harus lebih dari 0."
                        parsedHarga > MAX_PRODUCT_PRICE -> "Harga melebihi batas maksimal."
                        else -> null
                    }
                    val nextDescError = if (trimmedDesc.length > MAX_PRODUCT_DESC_LENGTH) {
                        "Deskripsi maksimal $MAX_PRODUCT_DESC_LENGTH karakter."
                    } else {
                        null
                    }

                    namaError = nextNamaError
                    hargaError = nextHargaError
                    deskripsiError = nextDescError

                    if (nextNamaError == null && nextHargaError == null && nextDescError == null) {
                        // null = pertahankan foto lama (diabaikan Gson); "" = hapus foto lama di backend
                        val resolvedFotoUrl = when {
                            selectedImageUri != null -> null
                            removeCurrentPhoto -> ""
                            else -> null
                        }
                        onSave(
                            ProductRequest(
                                namaProduk = trimmedNama,
                                kategori = kategori,
                                deskripsi = trimmedDesc.ifBlank { null },
                                harga = parsedHarga!!.toDouble(),
                                fotoUrl = resolvedFotoUrl,
                                isAvailable = isAvailable
                            ),
                            selectedImageUri
                        )
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BakeryMaroon,
                    contentColor = Color.White
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text("Simpan", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun PoFormDialog(
    schedule: PoSchedule?,
    isSaving: Boolean,
    serverError: String?,
    cardColor: Color,
    onDismiss: () -> Unit,
    onSave: (PoScheduleRequest) -> Unit
) {
    val statuses = remember { listOf("OPEN", "FULL", "CLOSED") }
    val defaults = remember(schedule?.idSchedule) { defaultPoDates() }

    var namaBatch by remember(schedule?.idSchedule) { mutableStateOf(schedule?.namaBatch.orEmpty()) }
    var batasPemesanan by remember(schedule?.idSchedule) {
        mutableStateOf(
            if (schedule != null) formatForEditDeadline(schedule.batasPemesanan) else defaults.first
        )
    }
    var tanggalAmbil by remember(schedule?.idSchedule) {
        mutableStateOf(
            if (schedule != null) formatForEditDate(schedule.tanggalPengambilan) else defaults.second
        )
    }
    var kuotaText by remember(schedule?.idSchedule) {
        mutableStateOf(schedule?.kuotaMaksimal?.toString() ?: "30")
    }
    var statusPo by remember(schedule?.idSchedule) {
        val initial = schedule?.statusPo?.trim()?.uppercase(Locale.ROOT)
        mutableStateOf(if (initial in statuses) initial!! else "OPEN")
    }
    var expandedStatus by remember { mutableStateOf(false) }

    var namaBatchError by remember(schedule?.idSchedule) { mutableStateOf<String?>(null) }
    var batasError by remember(schedule?.idSchedule) { mutableStateOf<String?>(null) }
    var tanggalAmbilError by remember(schedule?.idSchedule) { mutableStateOf<String?>(null) }
    var kuotaError by remember(schedule?.idSchedule) { mutableStateOf<String?>(null) }

    val filledQuota = schedule?.kuotaTerisi?.coerceAtLeast(0) ?: 0
    val parsedKuotaLive = kuotaText.toIntOrNull() ?: 0
    val willAutoFull = schedule != null &&
            statusPo == "OPEN" &&
            parsedKuotaLive > 0 &&
            filledQuota >= parsedKuotaLive

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = cardColor,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (schedule == null) "Buat Jadwal PO" else "Edit Jadwal PO",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                serverError?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BakeryErrorSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = BakeryError,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = namaBatch,
                    onValueChange = {
                        namaBatch = it
                        namaBatchError = null
                    },
                    enabled = !isSaving,
                    label = { Text("Nama Batch (cth: PO Batch 1)") },
                    isError = namaBatchError != null,
                    supportingText = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = namaBatchError ?: "Wajib diisi")
                            Text(text = "${namaBatch.trim().length}/$MAX_BATCH_NAME_LENGTH")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = batasPemesanan,
                    onValueChange = {
                        batasPemesanan = it
                        batasError = null
                        tanggalAmbilError = null
                    },
                    enabled = !isSaving,
                    label = { Text("Batas Pesan (YYYY-MM-DD HH:MM)") },
                    isError = batasError != null,
                    supportingText = {
                        Text(text = batasError ?: "Format: 2026-12-31 18:00")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tanggalAmbil,
                    onValueChange = {
                        tanggalAmbil = it
                        tanggalAmbilError = null
                    },
                    enabled = !isSaving,
                    label = { Text("Tanggal Ambil (YYYY-MM-DD)") },
                    isError = tanggalAmbilError != null,
                    supportingText = {
                        Text(text = tanggalAmbilError ?: "Tidak boleh sebelum batas pesan")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = kuotaText,
                    onValueChange = { input ->
                        kuotaText = input.filter { ch -> ch.isDigit() }.take(9)
                        kuotaError = null
                    },
                    enabled = !isSaving,
                    label = { Text("Kuota Maksimal") },
                    isError = kuotaError != null,
                    supportingText = {
                        Text(
                            text = kuotaError ?: if (schedule != null) {
                                "Kuota terisi saat ini: $filledQuota"
                            } else {
                                "Minimal 1 slot"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (schedule != null) {
                    Box {
                        OutlinedButton(
                            onClick = { if (!isSaving) expandedStatus = true },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Status PO: $statusPo")
                        }
                        DropdownMenu(
                            expanded = expandedStatus,
                            onDismissRequest = { expandedStatus = false },
                            modifier = Modifier.background(cardColor)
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

                    if (willAutoFull) {
                        Text(
                            text = "Status otomatis diubah menjadi FULL karena kuota sudah penuh.",
                            style = MaterialTheme.typography.labelSmall,
                            color = BakeryToastedCrust
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    val trimmedBatch = namaBatch.trim()
                    val parsedDeadline = parseValidDeadline(batasPemesanan)
                    val parsedPickupDate = parseValidDateOnly(tanggalAmbil)
                    val parsedKuota = kuotaText.toIntOrNull()

                    val nextBatchError = when {
                        trimmedBatch.isEmpty() -> "Nama batch wajib diisi."
                        trimmedBatch.length > MAX_BATCH_NAME_LENGTH ->
                            "Maksimal $MAX_BATCH_NAME_LENGTH karakter."
                        else -> null
                    }
                    val nextBatasError = when {
                        batasPemesanan.isBlank() -> "Batas pemesanan wajib diisi."
                        parsedDeadline == null -> "Gunakan format YYYY-MM-DD HH:MM yang valid."
                        else -> null
                    }
                    val nextPickupError = when {
                        tanggalAmbil.isBlank() -> "Tanggal pengambilan wajib diisi."
                        parsedPickupDate == null -> "Gunakan format YYYY-MM-DD yang valid."
                        parsedDeadline != null && parsedPickupDate < parsedDeadline.second ->
                            "Tidak boleh lebih awal dari batas pemesanan."
                        else -> null
                    }
                    val nextKuotaError = when {
                        kuotaText.isBlank() || parsedKuota == null -> "Kuota wajib diisi."
                        parsedKuota <= 0 -> "Kuota maksimal harus lebih dari 0."
                        schedule != null && parsedKuota < filledQuota ->
                            "Tidak boleh kurang dari kuota terisi ($filledQuota)."
                        else -> null
                    }

                    namaBatchError = nextBatchError
                    batasError = nextBatasError
                    tanggalAmbilError = nextPickupError
                    kuotaError = nextKuotaError

                    if (
                        nextBatchError == null &&
                        nextBatasError == null &&
                        nextPickupError == null &&
                        nextKuotaError == null
                    ) {
                        val effectiveStatus = if (schedule == null) {
                            "OPEN"
                        } else if (statusPo == "OPEN" && filledQuota >= parsedKuota!!) {
                            "FULL"
                        } else {
                            statusPo
                        }
                        onSave(
                            PoScheduleRequest(
                                namaBatch = trimmedBatch,
                                batasPemesanan = parsedDeadline!!.first,
                                tanggalPengambilan = parsedPickupDate!!,
                                kuotaMaksimal = parsedKuota!!,
                                statusPo = effectiveStatus
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BakeryMaroon,
                    contentColor = Color.White
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text("Simpan", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private fun validatePickedProductImage(context: Context, uri: Uri): String? {
    val contentResolver = context.contentResolver
    val mime = contentResolver.getType(uri)?.trim()?.lowercase(Locale.ROOT)
    if (mime.isNullOrEmpty() || mime !in ALLOWED_PRODUCT_IMAGE_MIMES) {
        return "Format foto harus JPG, PNG, atau WEBP."
    }
    return try {
        contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    val sizeBytes = cursor.getLong(sizeIndex)
                    if (sizeBytes > MAX_PRODUCT_IMAGE_BYTES) {
                        return "Ukuran foto produk maksimal 2 MB."
                    }
                    if (sizeBytes == 0L) {
                        return "File gambar kosong."
                    }
                }
            }
        }
        null
    } catch (_: Exception) {
        // Lanjutkan; batas ukuran tetap diverifikasi saat stream dibaca di repository
        null
    }
}

private fun defaultPoDates(): Pair<String, String> {
    val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, 1)
    val deadline = "${dateFmt.format(cal.time)} 18:00"
    cal.add(Calendar.DAY_OF_YEAR, 1)
    val pickup = dateFmt.format(cal.time)
    return deadline to pickup
}

private fun isValidCalendarDate(year: Int, month: Int, day: Int): Boolean {
    if (month !in 1..12 || day !in 1..31) return false
    return try {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }
        val formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        fmt.parse(formatted) != null
    } catch (_: Exception) {
        false
    }
}

private fun parseValidDateOnly(raw: String): String? {
    val trimmed = raw.trim()
    val match = ADMIN_DATE_ONLY_REGEX.matchEntire(trimmed) ?: return null
    val year = match.groupValues[1].toIntOrNull() ?: return null
    val month = match.groupValues[2].toIntOrNull() ?: return null
    val day = match.groupValues[3].toIntOrNull() ?: return null
    if (!isValidCalendarDate(year, month, day)) return null
    return trimmed
}

private fun parseValidDeadline(raw: String): Pair<String, String>? {
    val trimmed = raw.trim().replace("T", " ")
    val match = ADMIN_DATETIME_REGEX.matchEntire(trimmed) ?: return null
    val year = match.groupValues[1].toIntOrNull() ?: return null
    val month = match.groupValues[2].toIntOrNull() ?: return null
    val day = match.groupValues[3].toIntOrNull() ?: return null
    val hour = match.groupValues[4].toIntOrNull() ?: return null
    val minute = match.groupValues[5].toIntOrNull() ?: return null
    val secondStr = match.groupValues[6]
    val second = if (secondStr.isNotEmpty()) secondStr.toIntOrNull() ?: return null else -1

    if (!isValidCalendarDate(year, month, day)) return null
    if (hour !in 0..23 || minute !in 0..59) return null
    if (secondStr.isNotEmpty() && second !in 0..59) return null

    val datePart = "${match.groupValues[1]}-${match.groupValues[2]}-${match.groupValues[3]}"
    val normalized = if (secondStr.isNotEmpty()) {
        "$datePart ${match.groupValues[4]}:${match.groupValues[5]}:$secondStr"
    } else {
        "$datePart ${match.groupValues[4]}:${match.groupValues[5]}"
    }
    return normalized to datePart
}

private fun parseUtcIsoToJakarta(raw: String): Date? {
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

private fun formatForEditDeadline(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return ""
    parseUtcIsoToJakarta(trimmed)?.let { date ->
        val out = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return out.format(date)
    }
    return trimmed.replace("T", " ").take(16)
}

private fun formatForEditDate(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return ""
    parseUtcIsoToJakarta(trimmed)?.let { date ->
        val out = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return out.format(date)
    }
    return trimmed.take(10)
}

private fun formatAdminPoDate(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "-"
    parseUtcIsoToJakarta(trimmed)?.let { date ->
        val out = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return out.format(date)
    }
    val match = ADMIN_ISO_DATE_PREFIX_REGEX.find(trimmed) ?: return trimmed.take(10)
    val (year, month, day) = match.destructured
    return "$day/$month/$year"
}

private fun formatAdminPoDeadline(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "-"
    parseUtcIsoToJakarta(trimmed)?.let { date ->
        val out = SimpleDateFormat("dd/MM/yyyy, HH:mm 'WIB'", Locale("id", "ID")).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return out.format(date)
    }
    val match = ADMIN_ISO_DATETIME_PREFIX_REGEX.find(trimmed) ?: return trimmed.take(10)
    val year = match.groupValues[1]
    val month = match.groupValues[2]
    val day = match.groupValues[3]
    val hour = match.groupValues[4]
    val minute = match.groupValues[5]
    return if (hour.isNotEmpty() && minute.isNotEmpty()) {
        "$day/$month/$year, $hour:$minute WIB"
    } else {
        "$day/$month/$year"
    }
}

private fun formatAdminRupiah(amount: Double): String {
    val numberFormat = NumberFormat.getNumberInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }
    return "Rp ${numberFormat.format(amount)}"
}

private fun formatAdminCategory(raw: String): String {
    return when (raw.uppercase(Locale.ROOT)) {
        "ROTI_MANIS" -> "Roti Manis"
        "PASTRY" -> "Pastry"
        "SOURDOUGH" -> "Sourdough"
        "CAKE" -> "Cake"
        "LAINNYA" -> "Lainnya"
        else -> raw.replace("_", " ")
    }
}

private fun resolveAdminProductImageUrl(fotoUrl: String?): String? {
    val raw = fotoUrl?.trim().orEmpty()
    if (raw.isEmpty()) return null
    if (raw.startsWith("http://", ignoreCase = true) ||
        raw.startsWith("https://", ignoreCase = true)
    ) {
        return raw
    }
    val path = if (raw.startsWith("/")) raw else "/$raw"
    return "${RetrofitClient.BASE_URL.trimEnd('/')}$path"
}