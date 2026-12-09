package com.example.ucp2pam.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.data.local.SessionManager
import com.example.ucp2pam.data.remote.RetrofitClient
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.data.repository.HewanRepository
import com.example.ucp2pam.ui.screen.HewanFormScreen
import com.example.ucp2pam.ui.screen.HomeScreen
import com.example.ucp2pam.ui.screen.LoginScreen
import com.example.ucp2pam.ui.screen.RegisterScreen
import com.example.ucp2pam.ui.viewmodel.AuthViewModel
import com.example.ucp2pam.ui.viewmodel.HewanViewModel

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object HewanForm : Screen("hewan_form?hewanId={hewanId}") {
        fun createRoute(hewanId: Int? = null): String {
            return if (hewanId != null) "hewan_form?hewanId=$hewanId" else "hewan_form"
        }
    }
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current

    // Inisialisasi DataStore & Retrofit
    val sessionManager = SessionManager(context)
    val apiService = RetrofitClient.getApiService(context)

    // Inisialisasi Repositories
    val authRepository = AuthRepository(apiService, sessionManager)
    val hewanRepository = HewanRepository(apiService)

    // Inisialisasi ViewModels
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(authRepository)
    )
    val hewanViewModel: HewanViewModel = viewModel(
        factory = HewanViewModel.Factory(hewanRepository)
    )

    val authState by authViewModel.uiState.collectAsState()
    val startDestination = if (authState.isLoggedIn) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigateUp()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                hewanViewModel = hewanViewModel,
                authViewModel = authViewModel,
                onNavigateToAddHewan = {
                    navController.navigate(Screen.HewanForm.createRoute())
                },
                onNavigateToEditHewan = { id ->
                    navController.navigate(Screen.HewanForm.createRoute(id))
                },
                onLogoutSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.HewanForm.route,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val hewanIdArg = backStackEntry.arguments?.getInt("hewanId") ?: -1
            val hewanId = if (hewanIdArg != -1) hewanIdArg else null

            HewanFormScreen(
                hewanViewModel = hewanViewModel,
                hewanId = hewanId,
                onNavigateBack = {
                    navController.navigateUp()
                }
            )
        }
    }
}
