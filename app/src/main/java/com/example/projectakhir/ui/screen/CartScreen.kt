package com.example.projectakhir.ui.screen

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projectakhir.ui.theme.BakeryCaramelSoft
import com.example.projectakhir.ui.theme.BakeryCard
import com.example.projectakhir.ui.theme.BakeryCreamMuted
import com.example.projectakhir.ui.theme.BakeryError
import com.example.projectakhir.ui.theme.BakeryErrorSoft
import com.example.projectakhir.ui.theme.BakeryMaroon
import com.example.projectakhir.ui.theme.BakerySoftRose
import com.example.projectakhir.ui.viewmodel.CartItem
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.util.Locale

private const val MAX_NOTE_LENGTH = 250
private val REMAINING_QUOTA_REGEX = Regex("""\(Sisa:\s*(\d+)\)\s*$""", RegexOption.IGNORE_CASE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    orderViewModel: OrderViewModel,
    openSchedules: List<Pair<Int, String>>, // Pair(idSchedule, "Nama Batch (Sisa: X)")
    onBack: () -> Unit,
    onCheckoutSuccess: () -> Unit
) {
    val uiState by orderViewModel.uiState.collectAsState()
    val isDark = isSystemInDarkTheme()
    val cardColor = if (isDark) MaterialTheme.colorScheme.surface else BakeryCard
    val pillColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else BakeryCreamMuted
    val focusManager = LocalFocusManager.current

    var catatan by rememberSaveable { mutableStateOf("") }
    var expandedDropdown by remember { mutableStateOf(false) }
    var showClearCartDialog by remember { mutableStateOf(false) }

    val selectedSchedule = openSchedules.find { it.first == uiState.selectedScheduleId }
    val selectedScheduleLabel = selectedSchedule?.second ?: "Pilih Jadwal Pre-Order"
    val isStaleSelection = uiState.selectedScheduleId != null && selectedSchedule == null
    val selectedScheduleQuota = remember(selectedSchedule?.second) {
        parseRemainingQuota(selectedSchedule?.second)
    }

    val cartList = uiState.cart.values.toList()
    val isQuotaExceeded = selectedScheduleQuota != null && uiState.totalCartItems > selectedScheduleQuota
    val isQuotaReached = selectedScheduleQuota != null && uiState.totalCartItems >= selectedScheduleQuota
    val canCheckout = !uiState.isLoading &&
            cartList.isNotEmpty() &&
            selectedSchedule != null &&
            !isQuotaExceeded

    val checkoutButtonLabel = when {
        cartList.isEmpty() -> "Keranjang Kosong"
        openSchedules.isEmpty() -> "Tidak Ada Jadwal PO Aktif"
        selectedSchedule == null -> "Pilih Jadwal Pre-Order"
        isQuotaExceeded -> "Melebihi Sisa Kuota PO"
        else -> "Buat Pesanan Pre-Order"
    }

    val formatter = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply { maximumFractionDigits = 0 }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedContainerColor = cardColor,
        unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(
            alpha = if (isDark) 0.35f else 0.55f
        ),
        cursorColor = MaterialTheme.colorScheme.primary
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BakeryMaroon,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(
                            text = "Keranjang Pre-Order",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "${uiState.totalCartItems} item dipilih",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = cardColor,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    uiState.errorMessage?.let { error ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BakeryErrorSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = error,
                                    color = BakeryError,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 4.dp)
                                )
                                IconButton(
                                    onClick = { orderViewModel.clearMessages() },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Tutup pesan error",
                                        tint = BakeryError,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total Pembayaran",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${uiState.totalCartItems} item",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = formatter.format(uiState.totalCartPrice),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            orderViewModel.checkout(
                                catatan = catatan.trim(),
                                maxQuota = selectedScheduleQuota,
                                onSuccess = onCheckoutSuccess
                            )
                        },
                        enabled = canCheckout,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakeryMaroon,
                            contentColor = Color.White,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = checkoutButtonLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Pemilih Jadwal PO
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(BakeryMaroon)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Jadwal Pre-Order",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        ExposedDropdownMenuBox(
                            expanded = expandedDropdown,
                            onExpandedChange = {
                                if (!uiState.isLoading) {
                                    expandedDropdown = !expandedDropdown
                                }
                            }
                        ) {
                            OutlinedTextField(
                                value = selectedScheduleLabel,
                                onValueChange = {},
                                readOnly = true,
                                enabled = !uiState.isLoading,
                                isError = isStaleSelection || isQuotaExceeded,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = expandedDropdown
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedDropdown,
                                onDismissRequest = { expandedDropdown = false },
                                modifier = Modifier.background(cardColor)
                            ) {
                                if (openSchedules.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Tidak ada jadwal PO yang OPEN") },
                                        onClick = { expandedDropdown = false }
                                    )
                                } else {
                                    openSchedules.forEach { (id, label) ->
                                        val isSelected = id == uiState.selectedScheduleId
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = label,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) BakeryMaroon else MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                orderViewModel.selectSchedule(id)
                                                expandedDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        val scheduleNotice: Pair<String, Boolean>? = when {
                            openSchedules.isEmpty() ->
                                "Belum ada jadwal Open PO dengan sisa kuota tersedia." to true
                            isStaleSelection ->
                                "Jadwal PO sebelumnya sudah tutup atau penuh. Silakan pilih jadwal lain." to true
                            isQuotaExceeded ->
                                "Total item (${uiState.totalCartItems}) melebihi sisa kuota jadwal ini ($selectedScheduleQuota slot). Kurangi item atau pilih jadwal lain." to true
                            selectedScheduleQuota != null && isQuotaReached ->
                                "Jumlah item sudah mencapai batas sisa kuota batch ini ($selectedScheduleQuota slot)." to false
                            selectedScheduleQuota != null ->
                                "Sisa kuota batch terpilih: $selectedScheduleQuota slot" to false
                            else -> null
                        }

                        scheduleNotice?.let { (message, isErrorNotice) ->
                            Spacer(modifier = Modifier.height(8.dp))
                            if (isErrorNotice) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BakeryErrorSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = BakeryError,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BakeryError
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Daftar Item atau Empty State
            if (cartList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(BakerySoftRose),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = null,
                                    tint = BakeryMaroon,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Keranjang Masih Kosong",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tambahkan roti atau pastry favoritmu dari katalog Open PO terlebih dahulu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onBack,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BakeryMaroon,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = "Lihat Katalog Menu",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(BakeryMaroon)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Item Pesanan",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${cartList.size} Jenis",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            TextButton(
                                onClick = { showClearCartDialog = true },
                                enabled = !uiState.isLoading,
                                colors = ButtonDefaults.textButtonColors(contentColor = BakeryError),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Kosongkan",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                items(cartList, key = { it.idProduct }) { item ->
                    CartItemRow(
                        item = item,
                        cardColor = cardColor,
                        pillColor = pillColor,
                        formatter = formatter,
                        isBusy = uiState.isLoading,
                        canAddMore = !isQuotaReached,
                        onAdd = {
                            orderViewModel.addToCart(
                                idProduct = item.idProduct,
                                namaProduk = item.namaProduk,
                                harga = item.harga,
                                maxTotalItems = selectedScheduleQuota
                            )
                        },
                        onDecrement = { orderViewModel.decrementCart(item.idProduct) }
                    )
                }

                // 3. Catatan Pesanan
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Catatan Pesanan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = catatan,
                                onValueChange = { input ->
                                    if (input.length <= MAX_NOTE_LENGTH) {
                                        catatan = input
                                    }
                                },
                                enabled = !uiState.isLoading,
                                placeholder = { Text("Contoh: Tolong dipotong-potong ya") },
                                supportingText = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Opsional",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                        Text(
                                            text = "${catatan.length}/$MAX_NOTE_LENGTH",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 3
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearCartDialog && cartList.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showClearCartDialog = false },
            containerColor = cardColor,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Kosongkan Keranjang?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Semua ${uiState.totalCartItems} item di dalam keranjang akan dihapus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearCartDialog = false
                        orderViewModel.clearCart()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = BakeryError)
                ) {
                    Text("Kosongkan", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCartDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    cardColor: Color,
    pillColor: Color,
    formatter: NumberFormat,
    isBusy: Boolean,
    canAddMore: Boolean,
    onAdd: () -> Unit,
    onDecrement: () -> Unit
) {
    val initial = item.namaProduk.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "B"
    val addEnabled = !isBusy && canAddMore

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(BakerySoftRose, BakeryCaramelSoft)
                        )
                    )
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Serif,
                    color = BakeryMaroon
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.namaProduk,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${formatter.format(item.harga)} / pcs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatter.format(item.harga * item.jumlah),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Kontrol jumlah model pill
            Surface(
                shape = RoundedCornerShape(50),
                color = pillColor,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    IconButton(
                        onClick = onDecrement,
                        enabled = !isBusy,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(cardColor)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Kurangi",
                            tint = if (!isBusy) BakeryMaroon else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = "${item.jumlah}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )

                    IconButton(
                        onClick = onAdd,
                        enabled = addEnabled,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                if (addEnabled) BakeryMaroon else MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah",
                            tint = if (addEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun parseRemainingQuota(scheduleLabel: String?): Int? {
    if (scheduleLabel.isNullOrBlank()) return null
    return REMAINING_QUOTA_REGEX.find(scheduleLabel)?.groupValues?.getOrNull(1)?.toIntOrNull()
}