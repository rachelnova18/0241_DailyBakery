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
import com.example.projectakhir.data.repository.OrderRepository
import com.example.projectakhir.data.repository.PoRepository
import com.example.projectakhir.data.repository.ProductRepository
import com.example.projectakhir.data.repository.ReviewRepository
import com.example.projectakhir.ui.navigation.DailyBakeryNavGraph
import com.example.projectakhir.ui.theme.ProjectAkhirTheme
import com.example.projectakhir.ui.viewmodel.AuthViewModel
import com.example.projectakhir.ui.viewmodel.AuthViewModelFactory
import com.example.projectakhir.ui.viewmodel.OrderViewModel
import com.example.projectakhir.ui.viewmodel.PoViewModel
import com.example.projectakhir.ui.viewmodel.ProductViewModel
import com.example.projectakhir.ui.viewmodel.ReviewViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val apiService = RetrofitClient.create(sessionManager)
        val authRepository = AuthRepository(apiService, sessionManager)
        val productRepository = ProductRepository(apiService)
        val poRepository = PoRepository(apiService)
        val orderRepository = OrderRepository(apiService)
        val reviewRepository = ReviewRepository(apiService)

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
                val orderViewModel: OrderViewModel = viewModel(
                    factory = OrderViewModel.Factory(orderRepository)
                )
                val reviewViewModel: ReviewViewModel = viewModel(
                    factory = ReviewViewModel.Factory(reviewRepository)
                )

                DailyBakeryNavGraph(
                    navController = navController,
                    sessionManager = sessionManager,
                    authViewModel = authViewModel,
                    productViewModel = productViewModel,
                    poViewModel = poViewModel,
                    orderViewModel = orderViewModel,
                    reviewViewModel = reviewViewModel
                )
            }
        }
    }
}