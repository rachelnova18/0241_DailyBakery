package com.example.projectakhir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.projectakhir.data.local.SessionManager
import com.example.projectakhir.data.remote.RetrofitClient
import com.example.projectakhir.data.repository.AuthRepository
import com.example.projectakhir.data.repository.PoRepository
import com.example.projectakhir.data.repository.ProductRepository
import com.example.projectakhir.ui.navigation.DailyBakeryNavGraph
import com.example.projectakhir.ui.theme.ProjectAkhirTheme
import com.example.projectakhir.ui.viewmodel.AuthViewModel
import com.example.projectakhir.ui.viewmodel.AuthViewModelFactory
import com.example.projectakhir.ui.viewmodel.PoViewModel
import com.example.projectakhir.ui.viewmodel.ProductViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val apiService = RetrofitClient.create(sessionManager)
        val authRepository = AuthRepository(apiService, sessionManager)
        val productRepository = ProductRepository(apiService)
        val poRepository = PoRepository(apiService)

        setContent {
            ProjectAkhirTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(authRepository)
                )
                val productViewModel: ProductViewModel = viewModel(
                    factory = ProductViewModel.Factory(productRepository)
                )
                val poViewModel: PoViewModel = viewModel(
                    factory = PoViewModel.Factory(poRepository)
                )

                DailyBakeryNavGraph(
                    navController = navController,
                    sessionManager = sessionManager,
                    authViewModel = authViewModel,
                    productViewModel = productViewModel,
                    poViewModel = poViewModel
                )
            }
        }
    }
}