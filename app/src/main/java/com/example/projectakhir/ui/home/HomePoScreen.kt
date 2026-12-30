package com.example.projectakhir.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.projectakhir.R
import com.example.projectakhir.data.model.PoSchedule
import com.example.projectakhir.data.model.Product
import com.example.projectakhir.ui.theme.BakeryCaramel
import com.example.projectakhir.ui.theme.BakeryCaramelSoft
import com.example.projectakhir.ui.theme.BakeryCard
import com.example.projectakhir.ui.theme.BakeryDeepMaroon
import com.example.projectakhir.ui.theme.BakeryError
import com.example.projectakhir.ui.theme.BakeryErrorSoft
import com.example.projectakhir.ui.theme.BakeryEspresso
import com.example.projectakhir.ui.theme.BakeryMaroon
import com.example.projectakhir.ui.theme.BakerySoftRose
import com.example.projectakhir.ui.theme.BakerySuccess
import com.example.projectakhir.ui.theme.BakerySuccessSoft
import com.example.projectakhir.ui.theme.BakeryToastedCrust
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import com.example.projectakhir.ui.viewmodel.PoViewModel
import com.example.projectakhir.ui.viewmodel.ProductViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePoScreen(
    productViewModel: ProductViewModel,
    poViewModel: PoViewModel,
    orderViewModel: OrderViewModel,
    onNavigateToCart: () -> Unit,
    onNavigateToOrderHistory: () -> Unit,
    onOpenProductDetail: (productId: Int) -> Unit = {},
    onOpenReviews: (productId: Int, productName: String) -> Unit,
    onLogout: () -> Unit,
    userName: String = ""
) {
    val productState by productViewModel.uiState.collectAsState()
    val poState by poViewModel.uiState.collectAsState()
    val orderState by orderViewModel.uiState.collectAsState()

    val isDark = isSystemInDarkTheme()
    val cardColor = if (isDark) MaterialTheme.colorScheme.surface else BakeryCard
    val barBg = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFFCF4F0)
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val statusBarTopPx = WindowInsets.statusBars.getTop(density)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var isHomeRefreshing by remember { mutableStateOf(false) }
    val categories = remember {
        listOf("ALL", "ROTI_MANIS", "PASTRY", "SOURDOUGH", "CAKE", "LAINNYA")
    }
    val productRows = remember(productState.products) {
        productState.products.chunked(2)
    }
    val openSchedules = remember(poState.schedules) {
        poState.schedules.filter { it.statusPo.equals("OPEN", ignoreCase = true) }
    }
    val singleBatchRemainingQuota: Int? = if (openSchedules.size == 1) {
        val active = openSchedules.first()
        (active.kuotaMaksimal - active.kuotaTerisi).coerceAtLeast(0)
    } else {
        null
    }

    LaunchedEffect(Unit) {
        poViewModel.loadPoSchedules(status = "OPEN", search = "")
        productViewModel.loadProducts(search = "", kategori = "ALL")
    }

    LaunchedEffect(orderState.errorMessage) {
        orderState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            orderViewModel.clearMessages()
        }
    }

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            isHomeRefreshing = true
            poViewModel.loadPoSchedules(status = "OPEN", search = "")
            productViewModel.loadProducts(
                search = searchQuery.trim(),
                kategori = productState.selectedCategory
            )
            delay(500)
            isHomeRefreshing = false
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                FloatingCartBar(
                    visible = orderState.totalCartItems > 0,
                    totalQty = orderState.totalCartItems,
                    totalPrice = orderState.totalCartPrice,
                    onCheckoutClick = onNavigateToCart
                )
                BakeryBottomBar(
                    barBg = barBg,
                    isDark = isDark,
                    isRefreshing = isHomeRefreshing,
                    totalCartItems = orderState.totalCartItems,
                    onHomeClick = {
                        scope.launch {
                            listState.animateScrollToItem(0)
                        }
                        if (!isHomeRefreshing) {
                            refreshTrigger++
                        }
                    },
                    onCartClick = onNavigateToCart,
                    onHistoryClick = onNavigateToOrderHistory,
                    onLogoutClick = { showLogoutDialog = true }
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Index 0: HERO BANNER BERSIH
            item {
                HeroBanner(
                    onOrderClick = {
                        scope.launch {
                            listState.animateScrollToItem(
                                index = 2,
                                scrollOffset = -statusBarTopPx
                            )
                        }
                    }
                )
            }

            // Index 1: SAPAAN + JADWAL OPEN PO AKTIF
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (userName.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 14.dp)
                        ) {
                            Text(
                                text = "Halo, ${userName.trim()}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Selamat datang kembali, mau pesan apa hari ini?",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    SectionHeader(
                        title = "Jadwal Open PO Aktif",
                        badgeText = if (poState.schedules.isNotEmpty()) "${poState.schedules.size} Aktif" else null,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    when {
                        poState.isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = BakeryMaroon,
                                    strokeWidth = 2.5.dp
                                )
                            }
                        }
                        poState.schedules.isEmpty() -> {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardColor),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = "Belum ada jadwal PO yang sedang dibuka saat ini.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        else -> {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(poState.schedules, key = { it.idSchedule }) { schedule ->
                                    PoScheduleCard(
                                        schedule = schedule,
                                        cardColor = cardColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Index 2: MENU CARI & FILTER KATEGORI (DI BAWAH PO, DI ATAS KATALOG MENU)
            item {
                SearchAndFilterSection(
                    cardColor = cardColor,
                    searchQuery = searchQuery,
                    categories = categories,
                    selectedCategory = productState.selectedCategory,
                    onSearchChange = { query ->
                        searchQuery = query
                        productViewModel.loadProducts(
                            search = query.trim(),
                            kategori = productState.selectedCategory
                        )
                    },
                    onSearchSubmit = {
                        focusManager.clearFocus()
                        productViewModel.loadProducts(
                            search = searchQuery.trim(),
                            kategori = productState.selectedCategory
                        )
                        scope.launch {
                            listState.animateScrollToItem(
                                index = 2,
                                scrollOffset = -statusBarTopPx
                            )
                        }
                    },
                    onClearSearch = {
                        searchQuery = ""
                        productViewModel.loadProducts(
                            search = "",
                            kategori = productState.selectedCategory
                        )
                    },
                    onSelectCategory = { category ->
                        productViewModel.loadProducts(
                            search = searchQuery.trim(),
                            kategori = category
                        )
                    }
                )
            }

            // Index 3: JUDUL KATALOG PRODUK
            item {
                SectionHeader(
                    title = "Katalog Menu",
                    badgeText = if (!productState.isLoading && productState.products.isNotEmpty()) {
                        "${productState.products.size} Menu"
                    } else null,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Index 4+: GRID KATALOG PRODUK (2 KOLOM)
            if (productState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BakeryMaroon)
                    }
                }
            } else if (productState.errorMessage != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BakeryErrorSoft)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = productState.errorMessage ?: "Terjadi kesalahan",
                                color = BakeryError,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    productViewModel.loadProducts(
                                        search = searchQuery.trim(),
                                        kategori = productState.selectedCategory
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
            } else if (productState.products.isEmpty()) {
                val hasActiveFilter = searchQuery.isNotBlank() || productState.selectedCategory != "ALL"
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Menu tidak ditemukan. Coba ubah kata kunci atau kategori.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (hasActiveFilter) {
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(
                                    onClick = {
                                        searchQuery = ""
                                        productViewModel.loadProducts(search = "", kategori = "ALL")
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = BakeryMaroon)
                                ) {
                                    Text("Reset Filter", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            } else {
                items(
                    items = productRows,
                    key = { row -> row.joinToString("-") { it.idProduct.toString() } }
                ) { rowProducts ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowProducts.forEach { product ->
                            val qtyInCart = orderState.cart[product.idProduct]?.jumlah ?: 0
                            ProductCatalogCard(
                                product = product,
                                qtyInCart = qtyInCart,
                                cardColor = cardColor,
                                onOpenDetail = {
                                    onOpenProductDetail(product.idProduct)
                                },
                                onOpenReviews = {
                                    onOpenReviews(product.idProduct, product.namaProduk)
                                },
                                onAddToCart = {
                                    orderViewModel.addToCart(
                                        idProduct = product.idProduct,
                                        namaProduk = product.namaProduk,
                                        harga = product.harga,
                                        maxTotalItems = singleBatchRemainingQuota
                                    )
                                },
                                onDecreaseFromCart = {
                                    orderViewModel.decrementCart(product.idProduct)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowProducts.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = cardColor,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Keluar dari Akun?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Kamu perlu masuk kembali untuk memesan atau melihat riwayat pesanan.",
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
private fun FloatingCartBar(
    visible: Boolean,
    totalQty: Int,
    totalPrice: Double,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Tahan nilai terakhir saat animasi keluar agar tidak berkedip "0 item"
    var lastSummary by remember { mutableStateOf(totalQty to totalPrice) }
    LaunchedEffect(totalQty, totalPrice) {
        if (totalQty > 0) {
            lastSummary = totalQty to totalPrice
        }
    }
    val displayQty = if (totalQty > 0) totalQty else lastSummary.first
    val displayPrice = if (totalQty > 0) totalPrice else lastSummary.second

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
        exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            onClick = onCheckoutClick,
            shape = RoundedCornerShape(20.dp),
            color = BakeryMaroon,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "$displayQty item di keranjang",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                        Text(
                            text = formatRupiah(displayPrice),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Checkout",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = BakeryMaroon,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = BakeryMaroon,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BakeryBottomBar(
    barBg: Color,
    isDark: Boolean,
    isRefreshing: Boolean,
    totalCartItems: Int,
    onHomeClick: () -> Unit,
    onCartClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val activeIconColor = if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else BakeryMaroon
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = activeIconColor,
        selectedTextColor = if (isDark) MaterialTheme.colorScheme.primary else BakeryMaroon,
        indicatorColor = if (isDark) MaterialTheme.colorScheme.primaryContainer else BakerySoftRose,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        NavigationBar(
            containerColor = barBg,
            tonalElevation = 0.dp
        ) {
            NavigationBarItem(
                selected = true,
                onClick = onHomeClick,
                alwaysShowLabel = true,
                icon = {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = activeIconColor
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Beranda dan Muat Ulang"
                        )
                    }
                },
                label = {
                    Text(
                        text = "Beranda",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                },
                colors = itemColors
            )

            NavigationBarItem(
                selected = false,
                onClick = onCartClick,
                alwaysShowLabel = true,
                icon = {
                    BadgedBox(
                        badge = {
                            if (totalCartItems > 0) {
                                Badge(
                                    containerColor = BakeryCaramel,
                                    contentColor = BakeryEspresso
                                ) {
                                    Text("$totalCartItems")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Keranjang"
                        )
                    }
                },
                label = {
                    Text(
                        text = "Keranjang",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                },
                colors = itemColors
            )

            NavigationBarItem(
                selected = false,
                onClick = onHistoryClick,
                alwaysShowLabel = true,
                icon = {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Riwayat"
                    )
                },
                label = {
                    Text(
                        text = "Riwayat",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                },
                colors = itemColors
            )

            NavigationBarItem(
                selected = false,
                onClick = onLogoutClick,
                alwaysShowLabel = true,
                icon = {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Keluar",
                        tint = BakeryError
                    )
                },
                label = {
                    Text(
                        text = "Keluar",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = BakeryError,
                        maxLines = 1
                    )
                },
                colors = itemColors
            )
        }
    }
}

@Composable
private fun SearchAndFilterSection(
    cardColor: Color,
    searchQuery: String,
    categories: List<String>,
    selectedCategory: String,
    onSearchChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onClearSearch: () -> Unit,
    onSelectCategory: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(50))
                .background(cardColor)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(50)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp, end = 6.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Cari roti, pastry, sourdough...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(BakeryMaroon),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = onClearSearch,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Hapus pencarian",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(50.dp)
                    .background(BakeryMaroon)
                    .clickable { onSearchSubmit() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Cari",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(category) },
                    label = {
                        Text(
                            text = formatCategoryLabel(category),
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
    }
}

@Composable
private fun HeroBanner(
    onOrderClick: () -> Unit
) {
    val creamText = Color(0xFFFCF4F0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(BakeryMaroon, BakeryDeepMaroon)
                )
            )
    ) {
        // Croissant 1: Atas agak kiri (di antara jam dan lubang kamera)
        Image(
            painter = painterResource(id = R.drawable.logo_croissant),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(width = 96.dp, height = 68.dp)
                .offset(x = (-68).dp, y = (-26).dp)
                .graphicsLayer { rotationZ = -18f }
        )

        // Croissant 2: Pojok kiri bawah
        Image(
            painter = painterResource(id = R.drawable.logo_croissant),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(width = 112.dp, height = 80.dp)
                .offset(x = (-34).dp, y = 24.dp)
                .graphicsLayer { rotationZ = 22f }
        )

        // Croissant 3: Bawah agak kanan
        Image(
            painter = painterResource(id = R.drawable.logo_croissant),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(width = 104.dp, height = 74.dp)
                .offset(x = 46.dp, y = 32.dp)
                .graphicsLayer { rotationZ = -12f }
        )

        // Croissant 4: Tepi kanan
        Image(
            painter = painterResource(id = R.drawable.logo_croissant),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(width = 100.dp, height = 71.dp)
                .offset(x = 38.dp, y = 18.dp)
                .graphicsLayer { rotationZ = -34f }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Daily Bakery",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    letterSpacing = (-0.5).sp
                ),
                color = creamText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Roti & pastry hangat dari oven, siap dipesan.",
                style = MaterialTheme.typography.bodySmall,
                color = creamText.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                onClick = onOrderClick,
                shape = RoundedCornerShape(50),
                color = creamText,
                shadowElevation = 2.dp
            ) {
                Text(
                    text = "Pesan Sekarang",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = BakeryMaroon,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    badgeText: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(BakeryMaroon)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private val PO_ISO_DATE_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})""")
private val PO_ISO_DATETIME_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})(?:[T ](\d{2}):(\d{2}))?""")

private fun formatPoDate(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "-"
    val match = PO_ISO_DATE_REGEX.find(trimmed) ?: return trimmed.take(10)
    val (year, month, day) = match.destructured
    return "$day/$month/$year"
}

private fun formatPoDeadline(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "-"
    if (trimmed.endsWith("Z", ignoreCase = true)) {
        val patterns = listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = parser.parse(trimmed)
                if (parsed != null) {
                    val out = SimpleDateFormat("dd/MM/yyyy, HH:mm 'WIB'", Locale("id", "ID")).apply {
                        timeZone = TimeZone.getTimeZone("Asia/Jakarta")
                    }
                    return out.format(parsed)
                }
            } catch (_: Exception) {
                // lanjut ke fallback regex
            }
        }
    }
    val match = PO_ISO_DATETIME_REGEX.find(trimmed) ?: return trimmed.take(10)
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

@Composable
private fun PoScheduleCard(
    schedule: PoSchedule,
    cardColor: Color
) {
    val maxQuota = schedule.kuotaMaksimal.coerceAtLeast(1)
    val filledQuota = schedule.kuotaTerisi.coerceAtLeast(0)
    val remaining = (schedule.kuotaMaksimal - schedule.kuotaTerisi).coerceAtLeast(0)
    val progress = (filledQuota.toFloat() / maxQuota.toFloat()).coerceIn(0f, 1f)

    val rawStatus = schedule.statusPo.trim().uppercase(Locale.ROOT)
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
        modifier = Modifier.width(268.dp),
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
                    text = schedule.namaBatch.ifBlank { "Jadwal PO" },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ambil: ${formatPoDate(schedule.tanggalPengambilan)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "Batas pesan: ${formatPoDeadline(schedule.batasPemesanan)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 22.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Kuota: $filledQuota / ${schedule.kuotaMaksimal}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (remaining == 0) "Kuota penuh" else "Sisa $remaining slot",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (remaining <= 5) BakeryToastedCrust else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProductCatalogCard(
    product: Product,
    qtyInCart: Int,
    cardColor: Color,
    onOpenDetail: () -> Unit,
    onOpenReviews: () -> Unit,
    onAddToCart: () -> Unit,
    onDecreaseFromCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initialLetter = product.namaProduk
        .trim()
        .firstOrNull()
        ?.uppercaseChar()
        ?.toString()
        ?: "B"

    val imageUrl = remember(product.fotoUrl) { resolveProductImageUrl(product.fotoUrl) }
    var isImageLoaded by remember(imageUrl) { mutableStateOf(false) }

    Card(
        onClick = onOpenDetail,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(BakerySoftRose, BakeryCaramelSoft)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!isImageLoaded) {
                    Text(
                        text = initialLetter,
                        style = MaterialTheme.typography.headlineLarge,
                        fontFamily = FontFamily.Serif,
                        color = BakeryMaroon
                    )
                }
                if (imageUrl != null) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = product.namaProduk,
                        contentScale = ContentScale.Crop,
                        onLoading = { isImageLoaded = false },
                        onSuccess = { isImageLoaded = true },
                        onError = { isImageLoaded = false },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (product.isAvailable) BakerySuccessSoft else BakeryErrorSoft,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = if (product.isAvailable) "Tersedia" else "Habis",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = if (product.isAvailable) BakerySuccess else BakeryError,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = formatCategoryLabel(product.kategori),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = product.namaProduk,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = product.deskripsi?.takeIf { it.isNotBlank() } ?: " ",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatRupiah(product.harga),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenReviews() }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Ulasan",
                        tint = BakeryCaramel,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Ulasan",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (qtyInCart > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BakeryMaroon),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onDecreaseFromCart,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Kurangi jumlah",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = "$qtyInCart",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )

                    IconButton(
                        onClick = onAddToCart,
                        enabled = product.isAvailable,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah jumlah",
                            tint = Color.White.copy(alpha = if (product.isAvailable) 1f else 0.4f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                Button(
                    onClick = onAddToCart,
                    enabled = product.isAvailable,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BakeryMaroon,
                        contentColor = Color.White,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                ) {
                    if (product.isAvailable) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (product.isAvailable) "Keranjang" else "Habis",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun formatRupiah(amount: Double): String {
    val numberFormat = NumberFormat.getNumberInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }
    return "Rp ${numberFormat.format(amount)}"
}

private fun resolveProductImageUrl(fotoUrl: String?): String? {
    val raw = fotoUrl?.trim().orEmpty()
    if (raw.isEmpty()) return null
    if (raw.startsWith("http://", ignoreCase = true) ||
        raw.startsWith("https://", ignoreCase = true)
    ) {
        return raw
    }
    val path = if (raw.startsWith("/")) raw else "/$raw"
    return "http://127.0.0.1:3000$path"
}

private fun formatCategoryLabel(raw: String): String {
    return when (raw.uppercase(Locale.ROOT)) {
        "ALL" -> "Semua"
        "ROTI_MANIS" -> "Roti Manis"
        "PASTRY" -> "Pastry"
        "SOURDOUGH" -> "Sourdough"
        "CAKE" -> "Cake"
        "LAINNYA" -> "Lainnya"
        else -> raw.replace("_", " ")
    }
}