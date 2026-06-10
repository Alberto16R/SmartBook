package com.cecar.smartbook.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.cecar.smartbook.ui.screens.books.BooksScreen
import com.cecar.smartbook.ui.screens.clients.ClientsScreen
import com.cecar.smartbook.ui.screens.dashboard.DashboardScreen
import com.cecar.smartbook.ui.screens.income.IncomeScreen
import com.cecar.smartbook.ui.screens.inventory.InventoryScreen
import com.cecar.smartbook.ui.screens.launcher.LauncherScreen
import com.cecar.smartbook.ui.screens.login.LoginScreen
import com.cecar.smartbook.ui.screens.lots.LotsScreen
import com.cecar.smartbook.ui.screens.more.MoreScreen
import com.cecar.smartbook.ui.screens.profile.ProfileScreen
import com.cecar.smartbook.ui.screens.sales.SalesScreen
import com.cecar.smartbook.ui.screens.users.UsersScreen
import com.cecar.smartbook.utils.TokenManager
import com.cecar.smartbook.viewmodel.AuthViewModel
import kotlinx.coroutines.runBlocking

@Composable
fun NavigationWrapper(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = Routes.LAUNCHER,
        modifier = modifier
    ) {
        composable(Routes.LAUNCHER) {
            LauncherScreen(
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LAUNCHER) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LAUNCHER) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            val authViewModel: AuthViewModel = viewModel()
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                navController = navController,
                onLogout = {
                    runBlocking {
                        TokenManager(context).clearToken()
                    }
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.USERS) {
            UsersScreen(navController = navController)
        }

        composable(Routes.PROFILE) {
            ProfileScreen(navController = navController)
        }

        composable(Routes.SALES) {
            SalesScreen(navController = navController)
        }

        composable(Routes.BOOKS) {
            BooksScreen(navController = navController)
        }

        composable(Routes.CLIENTS) {
            ClientsScreen(navController = navController)
        }

        composable(Routes.INVENTORY) {
            InventoryScreen(navController = navController)
        }

        composable(Routes.INCOME) {
            IncomeScreen(navController = navController)
        }

        composable(Routes.LOTS) {
            LotsScreen(navController = navController)
        }

        composable(Routes.MORE) {
            MoreScreen(navController = navController)
        }
    }
}