package com.example.projectakhir.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.projectakhir.data.local.SessionManager
import com.example.projectakhir.ui.auth.LoginScreen
import com.example.projectakhir.ui.auth.RegisterScreen
import com.example.projectakhir.ui.auth.SplashScreen
import com.example.projectakhir.ui.viewmodel.AuthViewModel

@Composable
fun DailyBakeryNavGraph(
    navController: NavHostController,
    sessionManager: SessionManager,
    authViewModel: AuthViewModel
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
            RolePlaceholderScreen(
                title = "HomePoScreen (Pembeli)",
                onLogout = {
                    authViewModel.logout {
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                }
            )
        }
        composable("admin_dashboard") {
            RolePlaceholderScreen(
                title = "AdminDashboardScreen (Admin)",
                onLogout = {
                    authViewModel.logout {
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                }
            )
        }
    }
}

@Composable
private fun RolePlaceholderScreen(title: String, onLogout: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onLogout) {
            Text("Logout")
        }
    }
}