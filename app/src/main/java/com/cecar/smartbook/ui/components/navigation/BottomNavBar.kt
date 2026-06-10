package com.cecar.smartbook.ui.components.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.cecar.smartbook.R
import com.cecar.smartbook.navigation.Routes

data class BottomNavItem(
    val route: String,
    val titleResId: Int,
    val icon: ImageVector
)

@Composable
fun BottomNavBar(
    navController: NavHostController
) {
    val items = listOf(
        BottomNavItem(
            route = Routes.DASHBOARD,
            titleResId = R.string.nav_dashboard,
            icon = Icons.Default.Dashboard
        ),
        BottomNavItem(
            route = Routes.CLIENTS,
            titleResId = R.string.nav_clients,
            icon = Icons.Default.People
        ),
        BottomNavItem(
            route = Routes.BOOKS,
            titleResId = R.string.nav_books,
            icon = Icons.Default.MenuBook
        ),
        BottomNavItem(
            route = Routes.SALES,
            titleResId = R.string.nav_sales,
            icon = Icons.Default.ReceiptLong
        ),
        BottomNavItem(
            route = Routes.MORE,
            titleResId = R.string.nav_more,
            icon = Icons.Default.MoreHoriz
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { item ->
            val title = stringResource(item.titleResId)
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(Routes.DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = title
                    )
                },
                label = {
                    Text(text = title)
                }
            )
        }
    }
}