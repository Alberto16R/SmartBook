package com.cecar.smartbook.ui.screens.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.cecar.smartbook.R
import com.cecar.smartbook.navigation.Routes
import com.cecar.smartbook.utils.AuthManager

data class MoreOption(
    val route: String,
    val titleResId: Int,
    val icon: ImageVector,
    val isAdminOnly: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(navController: NavHostController) {
    val context = LocalContext.current
    val authManager = remember { AuthManager(context) }
    var isAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isAdmin = authManager.isAdmin()
    }

    val options = listOf(
        MoreOption(Routes.LOTS, R.string.nav_lots, Icons.Default.Inventory),
        MoreOption(Routes.INCOME, R.string.nav_income, Icons.Default.AddBox),
        MoreOption(Routes.INVENTORY, R.string.nav_inventory, Icons.Default.Storage),
        MoreOption(Routes.USERS, R.string.nav_users, Icons.Default.Group, isAdminOnly = true),
        MoreOption(Routes.PROFILE, R.string.nav_profile, Icons.Default.Person)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_more)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    titleContentColor = MaterialTheme.colorScheme.onSecondary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(options) { option ->
                if (!option.isAdminOnly || isAdmin) {
                    ListItem(
                        headlineContent = { Text(stringResource(option.titleResId)) },
                        leadingContent = { 
                            Icon(
                                imageVector = option.icon, 
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            ) 
                        },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable {
                            navController.navigate(option.route)
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}