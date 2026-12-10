package com.example.projectakhir.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.projectakhir.data.local.SessionManager
import com.example.projectakhir.ui.admin.AdminDashboardScreen
import com.example.projectakhir.ui.auth.LoginScreen
import com.example.projectakhir.ui.auth.RegisterScreen
import com.example.projectakhir.ui.auth.SplashScreen
import com.example.projectakhir.ui.home.HomePoScreen
import com.example.projectakhir.ui.viewmodel.AuthViewModel
import com.example.projectakhir.ui.viewmodel.PoViewModel
import com.example.projectakhir.ui.viewmodel.ProductViewModel

@Composable
fun DailyBakeryNavGraph(
    navController: NavHostController,
    sessionManager: SessionManager,
    authViewModel: AuthViewModel,
    productViewModel: ProductViewModel,
    poViewModel: PoViewModel
) {
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                sessionManager = sessionManager,
                onNavigateToLogin = {
                    navController.navigate("login") { popUpTo("splash") { inclusive = true } }
                },
                onNavigateToHome = { role ->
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
                onLogout = {
                    authViewModel.logout {
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                }
            )
        }
        composable("admin_dashboard") {
            AdminDashboardScreen(
                productViewModel = productViewModel,
                poViewModel = poViewModel,
                onLogout = {
                    authViewModel.logout {
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                }
            )
        }
    }
}