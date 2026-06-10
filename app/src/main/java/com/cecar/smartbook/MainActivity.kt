package com.cecar.smartbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cecar.smartbook.data.remote.api.HttpClientProvider
import com.cecar.smartbook.navigation.NavigationWrapper
import com.cecar.smartbook.navigation.Routes
import com.cecar.smartbook.ui.components.navigation.BottomNavBar
import com.cecar.smartbook.ui.theme.SmartBookTheme
import com.cecar.smartbook.utils.SessionManager
import com.cecar.smartbook.utils.TokenManager
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HttpClientProvider.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            SmartBookApp()
        }
    }
}

@Composable
fun SmartBookApp() {
    SmartBookTheme {
        val navController = rememberNavController()
        val context = LocalContext.current
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val showBottomBar = currentRoute in listOf(
            Routes.DASHBOARD,
            Routes.USERS,
            Routes.SALES,
            Routes.PROFILE,
            Routes.CLIENTS,
            Routes.BOOKS,
            Routes.INVENTORY,
            Routes.INCOME,
            Routes.MORE
        )

        LaunchedEffect(Unit) {
            SessionManager.onSessionExpired = {
                runBlocking {
                    TokenManager(context).clearToken()
                }
                navController.navigate(Routes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    BottomNavBar(navController = navController)
                }
            }
        ) { innerPadding ->
            NavigationWrapper(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}