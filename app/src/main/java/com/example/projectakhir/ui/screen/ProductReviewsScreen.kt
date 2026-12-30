package com.example.projectakhir.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projectakhir.R
import com.example.projectakhir.data.model.ReviewItem
import com.example.projectakhir.ui.theme.BakeryCaramel
import com.example.projectakhir.ui.theme.BakeryCaramelSoft
import com.example.projectakhir.ui.theme.BakeryCard
import com.example.projectakhir.ui.theme.BakeryDeepMaroon
import com.example.projectakhir.ui.theme.BakeryError
import com.example.projectakhir.ui.theme.BakeryErrorSoft
import com.example.projectakhir.ui.theme.BakeryMaroon
import com.example.projectakhir.ui.theme.BakerySoftRose
import com.example.projectakhir.ui.viewmodel.ReviewViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

private const val MAX_REVIEW_SEARCH_LENGTH = 100
private val REVIEW_ISO_DATE_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})""")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductReviewsScreen(
    productId: Int,
    productName: String,
    currentUserId: Int,
    currentUserRole: String,
    reviewViewModel: ReviewViewModel,
    onBack: () -> Unit
) {
    val uiState by reviewViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val isDark = isSystemInDarkTheme()
    val cardColor = if (isDark) MaterialTheme.colorScheme.surface else BakeryCard
    val stripColor = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFFCF4F0)
    val statValueColor = if (isDark) MaterialTheme.colorScheme.primary else BakeryMaroon

    var searchInput by rememberSaveable(productId) { mutableStateOf("") }
    var activeSearchQuery by rememberSaveable(productId) { mutableStateOf("") }
    var searchError by remember(productId) { mutableStateOf<String?>(null) }
    var loadError by remember(productId) { mutableStateOf<String?>(null) }

    var reviewToEdit by remember { mutableStateOf<ReviewItem?>(null) }
    var awaitingEditResult by remember { mutableStateOf(false) }
    var editDialogError by remember { mutableStateOf<String?>(null) }
    var reviewToDelete by remember { mutableStateOf<ReviewItem?>(null) }

    // Snapshot statistik penuh saat filter "Semua" & pencarian kosong
    var hasUnfilteredSnapshot by remember(productId) { mutableStateOf(false) }
    var satisfiedPercent by remember(productId) { mutableIntStateOf(0) }
    var fiveStarCount by remember(productId) { mutableIntStateOf(0) }

    val triggerSearch: (Int?) -> Unit = { ratingFilter ->
        val query = searchInput.trim()
        if (query.length > MAX_REVIEW_SEARCH_LENGTH) {
            searchError = "Kata kunci pencarian maksimal $MAX_REVIEW_SEARCH_LENGTH karakter."
        } else {
            searchError = null
            loadError = null
            activeSearchQuery = query
            focusManager.clearFocus()
            reviewViewModel.loadProductReviews(
                productId = productId,
                rating = ratingFilter,
                search = query
            )
        }
    }

    val hasActiveFilter = uiState.selectedRatingFilter != null || activeSearchQuery.isNotBlank()

    LaunchedEffect(productId) {
        loadError = null
        searchError = null
        hasUnfilteredSnapshot = false
        reviewViewModel.loadProductReviews(
            productId = productId,
            rating = null,
            search = activeSearchQuery
        )
    }

    LaunchedEffect(uiState.reviews) {
        if (uiState.reviews.isNotEmpty()) {
            loadError = null
        }
    }

    LaunchedEffect(
        uiState.reviews,
        uiState.selectedRatingFilter,
        activeSearchQuery,
        uiState.isLoading,
        loadError
    ) {
        if (
            !uiState.isLoading &&
            loadError == null &&
            uiState.selectedRatingFilter == null &&
            activeSearchQuery.isBlank()
        ) {
            val allReviews = uiState.reviews
            fiveStarCount = allReviews.count { it.rating == 5 }
            satisfiedPercent = if (allReviews.isNotEmpty()) {
                ((allReviews.count { it.rating >= 4 }.toDouble() / allReviews.size) * 100.0).roundToInt()
            } else {
                0
            }
            hasUnfilteredSnapshot = true
        }
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let { msg ->
            loadError = null
            if (awaitingEditResult) {
                awaitingEditResult = false
                editDialogError = null
                reviewToEdit = null
            }
            snackbarHostState.showSnackbar(msg)
            reviewViewModel.clearMessages()
        }
        uiState.errorMessage?.let { err ->
            if (awaitingEditResult) {
                awaitingEditResult = false
                editDialogError = err
            } else if (uiState.reviews.isEmpty()) {
                loadError = err
            }
            snackbarHostState.showSnackbar(err)
            reviewViewModel.clearMessages()
        }
    }

    val filterOptions = remember { listOf<Int?>(null, 5, 4, 3, 2, 1) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BakeryMaroon,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Text(
                        text = "Ulasan Produk",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(
                        enabled = !uiState.isLoading,
                        onClick = { triggerSearch(uiState.selectedRatingFilter) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat Ulang"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading && uiState.reviews.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = BakeryMaroon,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Hero Banner Maroon + Croissant & Strip Statistik Krem (REQ-33)
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ReviewHeroBanner(
                            productName = productName,
                            averageRating = uiState.averageRating
                        )
                        ReviewStatsStrip(
                            stripColor = stripColor,
                            valueColor = statValueColor,
                            averageRating = uiState.averageRating,
                            totalReviews = uiState.totalReviews,
                            hasSnapshot = hasUnfilteredSnapshot,
                            satisfiedPercent = satisfiedPercent,
                            fiveStarCount = fiveStarCount
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }

                // Pencarian & Filter Bintang (REQ-34)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)
                    ) {
                        OutlinedTextField(
                            value = searchInput,
                            onValueChange = {
                                searchInput = it
                                searchError = null
                            },
                            placeholder = { Text("Cari komentar atau nama pembeli...") },
                            isError = searchError != null,
                            supportingText = searchError?.let { msg ->
                                { Text(msg, color = BakeryError) }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                errorBorderColor = BakeryError,
                                focusedContainerColor = cardColor,
                                unfocusedContainerColor = cardColor,
                                cursorColor = MaterialTheme.colorScheme.primary
                            ),
                            leadingIcon = {
                                IconButton(
                                    enabled = !uiState.isLoading,
                                    onClick = { triggerSearch(uiState.selectedRatingFilter) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Cari",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            trailingIcon = {
                                if (searchInput.isNotEmpty()) {
                                    IconButton(
                                        enabled = !uiState.isLoading,
                                        onClick = {
                                            searchInput = ""
                                            searchError = null
                                            activeSearchQuery = ""
                                            loadError = null
                                            reviewViewModel.loadProductReviews(
                                                productId = productId,
                                                rating = uiState.selectedRatingFilter,
                                                search = ""
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (!uiState.isLoading) {
                                        triggerSearch(uiState.selectedRatingFilter)
                                    }
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filterOptions) { ratingOption ->
                                val isSelected = uiState.selectedRatingFilter == ratingOption
                                FilterChip(
                                    selected = isSelected,
                                    enabled = !uiState.isLoading,
                                    onClick = { triggerSearch(ratingOption) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BakeryMaroon,
                                        selectedLabelColor = Color.White,
                                        containerColor = cardColor,
                                        labelColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    label = {
                                        Text(
                                            text = if (ratingOption == null) "Semua" else "$ratingOption ★",
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Daftar Ulasan / State Loading, Error & Kosong
                when {
                    uiState.isLoading && uiState.reviews.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = BakeryMaroon)
                            }
                        }
                    }

                    uiState.reviews.isEmpty() && loadError != null -> {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 24.dp),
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
                                        onClick = { triggerSearch(uiState.selectedRatingFilter) },
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, BakeryError),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = BakeryError
                                        )
                                    ) {
                                        Text("Coba Lagi", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    uiState.reviews.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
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
                                                "Tidak ada ulasan yang cocok dengan filter saat ini."
                                            } else {
                                                "Belum ada ulasan untuk produk ini."
                                            },
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        if (hasActiveFilter) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            TextButton(
                                                onClick = {
                                                    searchInput = ""
                                                    searchError = null
                                                    activeSearchQuery = ""
                                                    loadError = null
                                                    reviewViewModel.loadProductReviews(
                                                        productId = productId,
                                                        rating = null,
                                                        search = ""
                                                    )
                                                }
                                            ) {
                                                Text("Reset Filter", color = BakeryMaroon)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        items(uiState.reviews, key = { it.idReview }) { review ->
                            val isOwner = review.idUser == currentUserId
                            val canDelete = isOwner || currentUserRole.equals("ADMIN", ignoreCase = true)

                            ReviewCard(
                                review = review,
                                cardColor = cardColor,
                                canEdit = isOwner,
                                canDelete = canDelete,
                                isBusy = uiState.isLoading,
                                onEdit = {
                                    if (!uiState.isLoading) {
                                        editDialogError = null
                                        awaitingEditResult = false
                                        reviewToEdit = review
                                    }
                                },
                                onDelete = {
                                    if (!uiState.isLoading) {
                                        reviewToDelete = review
                                    }
                                },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog Edit Ulasan (REQ-35) — tetap terbuka jika API menolak agar draf komentar tidak hilang
    reviewToEdit?.let { target ->
        ReviewDialog(
            title = "Edit Ulasan",
            productName = productName,
            initialRating = target.rating,
            initialComment = target.komentar.orEmpty(),
            confirmButtonText = "Simpan Perubahan",
            isLoading = uiState.isLoading,
            serverError = editDialogError,
            onDismiss = {
                if (!uiState.isLoading) {
                    awaitingEditResult = false
                    editDialogError = null
                    reviewToEdit = null
                }
            },
            onConfirm = { newRating, newComment ->
                editDialogError = null
                awaitingEditResult = true
                reviewViewModel.updateReview(
                    reviewId = target.idReview,
                    productId = productId,
                    rating = newRating,
                    comment = newComment
                )
            }
        )
    }

    // Dialog Konfirmasi Hapus Ulasan (REQ-36)
    reviewToDelete?.let { target ->
        val reviewerLabel = target.namaPembeli?.takeIf { it.isNotBlank() } ?: "Pembeli"
        AlertDialog(
            onDismissRequest = { if (!uiState.isLoading) reviewToDelete = null },
            containerColor = cardColor,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Hapus Ulasan?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Ulasan dari \"$reviewerLabel\" (${target.rating}/5) akan dihapus permanen dan tidak dapat dikembalikan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    enabled = !uiState.isLoading,
                    onClick = {
                        val targetReviewId = target.idReview
                        reviewToDelete = null
                        reviewViewModel.deleteReview(
                            reviewId = targetReviewId,
                            productId = productId
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BakeryError,
                        contentColor = Color.White
                    )
                ) {
                    Text("Hapus", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !uiState.isLoading,
                    onClick = { reviewToDelete = null }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ReviewHeroBanner(
    productName: String,
    averageRating: Double
) {
    val roundedStars = averageRating.roundToInt().coerceIn(0, 5)
    val idLocale = remember { Locale("id", "ID") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clipToBounds()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BakeryMaroon, BakeryDeepMaroon)
                )
            )
    ) {
        // Aksen croissant di keempat sudut banner
        Image(
            painter = painterResource(id = R.drawable.logo_croissant),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(width = 112.dp, height = 80.dp)
                .offset(x = (-28).dp, y = (-24).dp)
                .graphicsLayer { rotationZ = -18f }
        )
        Image(
            painter = painterResource(id = R.drawable.logo_croissant),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(width = 98.dp, height = 70.dp)
                .offset(x = 30.dp, y = (-22).dp)
                .graphicsLayer {
                    rotationZ = 22f
                    alpha = 0.9f
                }
        )
        Image(
            painter = painterResource(id = R.drawable.logo_croissant),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(width = 128.dp, height = 91.dp)
                .offset(x = (-32).dp, y = 30.dp)
                .graphicsLayer { rotationZ = 16f }
        )
        Image(
            painter = painterResource(id = R.drawable.logo_croissant),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(width = 116.dp, height = 83.dp)
                .offset(x = 28.dp, y = 26.dp)
                .graphicsLayer { rotationZ = -16f }
        )

        // Lapisan lembut di tengah agar judul tetap kontras di layar sempit
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            BakeryDeepMaroon.copy(alpha = 0.55f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 36.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = productName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Ulasan asli dari pelanggan",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Pill ringkasan rating (non-interaktif, sesuai REQ-31)
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFFCF4F0)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    for (star in 1..5) {
                        Icon(
                            imageVector = if (star <= roundedStars) {
                                Icons.Default.Star
                            } else {
                                Icons.Default.StarBorder
                            },
                            contentDescription = null,
                            tint = if (star <= roundedStars) {
                                BakeryCaramel
                            } else {
                                BakeryMaroon.copy(alpha = 0.35f)
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${String.format(idLocale, "%.1f", averageRating)} / 5",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = BakeryMaroon
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewStatsStrip(
    stripColor: Color,
    valueColor: Color,
    averageRating: Double,
    totalReviews: Int,
    hasSnapshot: Boolean,
    satisfiedPercent: Int,
    fiveStarCount: Int
) {
    val idLocale = remember { Locale("id", "ID") }

    Surface(
        color = stripColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReviewStatItem(
                value = String.format(idLocale, "%.1f", averageRating),
                label = "Rata-rata",
                valueColor = valueColor,
                modifier = Modifier.weight(1f)
            )
            ReviewStatItem(
                value = "$totalReviews",
                label = "Total Ulasan",
                valueColor = valueColor,
                modifier = Modifier.weight(1f)
            )
            ReviewStatItem(
                value = if (hasSnapshot) "$satisfiedPercent%" else "—",
                label = "Puas 4–5★",
                valueColor = valueColor,
                modifier = Modifier.weight(1f)
            )
            ReviewStatItem(
                value = if (hasSnapshot) "$fiveStarCount" else "—",
                label = "Bintang 5",
                valueColor = valueColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ReviewStatItem(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun ReviewCard(
    review: ReviewItem,
    cardColor: Color,
    canEdit: Boolean,
    canDelete: Boolean,
    isBusy: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayName = review.namaPembeli?.takeIf { it.isNotBlank() } ?: "Pembeli"
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"

    Card(
        modifier = modifier.fillMaxWidth(),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(BakerySoftRose, BakeryCaramelSoft)
                                )
                            )
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            color = BakeryMaroon
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!review.createdAt.isNullOrBlank()) {
                            Text(
                                text = formatReviewDate(review.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (canEdit || canDelete) {
                    Row {
                        if (canEdit) {
                            IconButton(
                                onClick = onEdit,
                                enabled = !isBusy,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit ulasan",
                                    tint = if (!isBusy) {
                                        BakeryMaroon
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (canDelete) {
                            IconButton(
                                onClick = onDelete,
                                enabled = !isBusy,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus ulasan",
                                    tint = if (!isBusy) {
                                        BakeryError
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                for (star in 1..5) {
                    Icon(
                        imageVector = if (star <= review.rating) {
                            Icons.Default.Star
                        } else {
                            Icons.Default.StarBorder
                        },
                        contentDescription = null,
                        tint = BakeryCaramel,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${review.rating}/5",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!review.komentar.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = review.komentar,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun parseReviewUtcIso(raw: String): Date? {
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

private fun formatReviewDate(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "-"
    parseReviewUtcIso(trimmed)?.let { date ->
        val out = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return out.format(date)
    }
    val match = REVIEW_ISO_DATE_REGEX.find(trimmed) ?: return trimmed.take(10)
    val (year, month, day) = match.destructured
    return "$day/$month/$year"
}