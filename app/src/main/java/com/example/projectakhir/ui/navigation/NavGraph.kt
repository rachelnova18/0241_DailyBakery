package com.example.projectakhir.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.projectakhir.data.local.SessionManager
import com.example.projectakhir.ui.admin.AdminDashboardScreen
import com.example.projectakhir.ui.auth.LoginScreen
import com.example.projectakhir.ui.auth.RegisterScreen
import com.example.projectakhir.ui.auth.SplashScreen
import com.example.projectakhir.ui.home.HomePoScreen
import com.example.projectakhir.ui.screen.CartScreen
import com.example.projectakhir.ui.screen.OrderHistoryScreen
import com.example.projectakhir.ui.screen.ProductDetailScreen
import com.example.projectakhir.ui.screen.ProductReviewsScreen
import com.example.projectakhir.ui.screen.SavedReceiptsScreen
import com.example.projectakhir.ui.viewmodel.AuthViewModel
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import com.example.projectakhir.ui.viewmodel.PoViewModel
import com.example.projectakhir.ui.viewmodel.ProductViewModel
import com.example.projectakhir.ui.viewmodel.ReviewViewModel

@Composable
fun DailyBakeryNavGraph(
    navController: NavHostController,
    sessionManager: SessionManager,
    authViewModel: AuthViewModel,
    productViewModel: ProductViewModel,
    poViewModel: PoViewModel,
    orderViewModel: OrderViewModel,
    reviewViewModel: ReviewViewModel
) {
    var currentUserRole by rememberSaveable { mutableStateOf("") }
    val storedRole by sessionManager.userRoleFlow.collectAsState(initial = "")
    val currentUserId by sessionManager.userIdFlow.collectAsState(initial = 0)
    val currentUserName by sessionManager.userNameFlow.collectAsState(initial = "")
    val effectiveRole = currentUserRole.ifBlank { storedRole.orEmpty() }

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                sessionManager = sessionManager,
                onNavigateToLogin = {
                    currentUserRole = ""
                    navController.navigate("login") { popUpTo("splash") { inclusive = true } }
                },
                onNavigateToHome = { role ->
                    currentUserRole = role
                    val target = if (role == "ADMIN") "admin_dashboard" else "home_po"
                    navController.navigate(target) { popUpTo("splash") { inclusive = true } }
                }
            )
        }
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { role ->
                    currentUserRole = role
                    val target = if (role == "ADMIN") "admin_dashboard" else "home_po"
                    navController.navigate(target) { popUpTo("login") { inclusive = true } }
                }
            )
        }
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateBackToLogin = { navController.popBackStack() }
            )
        }
        composable("home_po") {
            HomePoScreen(
                productViewModel = productViewModel,
                poViewModel = poViewModel,
                orderViewModel = orderViewModel,
                onNavigateToCart = { navController.navigate("cart") },
                onNavigateToOrderHistory = { navController.navigate("order_history") },
                onOpenProductDetail = { productId ->
                    if (productId > 0) {
                        navController.navigate("product_detail/$productId")
                    }
                },
                onOpenReviews = { productId, productName ->
                    val encodedName = Uri.encode(productName.ifBlank { "Produk" })
                    navController.navigate("product_reviews/$productId/$encodedName")
                },
                onLogout = {
                    authViewModel.logout {
                        currentUserRole = ""
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                },
                userName = currentUserName
            )
        }
        composable(
            route = "product_detail/{productId}",
            arguments = listOf(
                navArgument("productId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            if (productId <= 0) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
                return@composable
            }

            ProductDetailScreen(
                productId = productId,
                productViewModel = productViewModel,
                poViewModel = poViewModel,
                orderViewModel = orderViewModel,
                reviewViewModel = reviewViewModel,
                onOpenReviews = { id, productName ->
                    val encodedName = Uri.encode(productName.ifBlank { "Produk" })
                    navController.navigate("product_reviews/$id/$encodedName")
                },
                onNavigateToCart = { navController.navigate("cart") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("cart") {
            val poState by poViewModel.uiState.collectAsState()
            val openSchedules = poState.schedules
                .filter {
                    it.statusPo.equals("OPEN", ignoreCase = true) &&
                            (it.kuotaMaksimal - it.kuotaTerisi) > 0
                }
                .map { schedule ->
                    val sisa = (schedule.kuotaMaksimal - schedule.kuotaTerisi).coerceAtLeast(0)
                    schedule.idSchedule to "${schedule.namaBatch} (Sisa: $sisa)"
                }

            CartScreen(
                orderViewModel = orderViewModel,
                openSchedules = openSchedules,
                onBack = { navController.popBackStack() },
                onCheckoutSuccess = {
                    navController.navigate("order_history") {
                        popUpTo("cart") { inclusive = true }
                    }
                }
            )
        }
        composable("order_history") {
            OrderHistoryScreen(
                orderViewModel = orderViewModel,
                reviewViewModel = reviewViewModel,
                buyerName = currentUserName,
                onNavigateToSavedReceipts = { navController.navigate("saved_receipts") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("saved_receipts") {
            SavedReceiptsScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "product_reviews/{productId}/{productName}",
            arguments = listOf(
                navArgument("productId") { type = NavType.IntType },
                navArgument("productName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            if (productId <= 0) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
                return@composable
            }
            val productName = Uri.decode(
                backStackEntry.arguments?.getString("productName").orEmpty()
            ).ifBlank { "Produk" }

            ProductReviewsScreen(
                productId = productId,
                productName = productName,
                currentUserId = currentUserId,
                currentUserRole = effectiveRole,
                reviewViewModel = reviewViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("admin_dashboard") {
            AdminDashboardScreen(
                productViewModel = productViewModel,
                poViewModel = poViewModel,
                orderViewModel = orderViewModel,
                onOpenReviews = { productId, productName ->
                    val encodedName = Uri.encode(productName.ifBlank { "Produk" })
                    navController.navigate("product_reviews/$productId/$encodedName")
                },
                onLogout = {
                    authViewModel.logout {
                        currentUserRole = ""
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                }
            )
        }
    }
}