package com.cecar.smartbook.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.compose.ui.res.stringResource
import com.cecar.smartbook.R
import com.cecar.smartbook.navigation.Routes
import com.cecar.smartbook.ui.components.buttons.PrimaryButton
import com.cecar.smartbook.ui.components.cards.MetricCard
import com.cecar.smartbook.ui.components.cards.QuickActionCard
import com.cecar.smartbook.ui.components.loading.LoadingIndicator
import com.cecar.smartbook.ui.components.navigation.SmartBookTopBar
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.utils.AuthManager
import com.cecar.smartbook.utils.formatCurrency
import com.cecar.smartbook.utils.formatDate
import com.cecar.smartbook.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavHostController,
    onLogout: () -> Unit
) {
    val viewModel: DashboardViewModel = viewModel()
    val state by viewModel.uiState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val authManager = remember { AuthManager(context) }
    var isAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
        isAdmin = authManager.isAdmin()
    }

    Scaffold(
        topBar = {
            SmartBookTopBar(title = stringResource(R.string.dashboard_title))
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val result = state) {
                is UiState.Loading -> {
                    LoadingIndicator(message = stringResource(R.string.loading_dashboard))
                }

                is UiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = result.message, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        PrimaryButton(text = stringResource(R.string.retry), onClick = { viewModel.loadDashboard() })
                    }
                }

                is UiState.Success -> {
                    val data = result.data
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item {
                            Text(
                                text = stringResource(R.string.quick_actions),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    QuickActionCard(
                                        title = stringResource(R.string.action_sell),
                                        icon = Icons.Default.AddShoppingCart,
                                        onClick = { navController.navigate(Routes.SALES) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    QuickActionCard(
                                        title = stringResource(R.string.action_add_book),
                                        icon = Icons.Default.MenuBook,
                                        onClick = { navController.navigate(Routes.BOOKS) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (isAdmin) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        QuickActionCard(
                                            title = stringResource(R.string.nav_inventory),
                                            icon = Icons.Default.Inventory,
                                            onClick = { navController.navigate(Routes.INVENTORY) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        QuickActionCard(
                                            title = stringResource(R.string.nav_income),
                                            icon = Icons.Default.MoveToInbox,
                                            onClick = { navController.navigate(Routes.INCOME) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        QuickActionCard(
                                            title = stringResource(R.string.nav_lots),
                                            icon = Icons.Default.Inventory2,
                                            onClick = { navController.navigate(Routes.LOTS) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = stringResource(R.string.general_metrics),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MetricCard(
                                    title = stringResource(R.string.metric_books),
                                    value = data.totalLibros.toString(),
                                    icon = Icons.Default.MenuBook,
                                    modifier = Modifier.weight(1f).height(110.dp),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                MetricCard(
                                    title = stringResource(R.string.metric_clients),
                                    value = data.totalClientes.toString(),
                                    icon = Icons.Default.People,
                                    modifier = Modifier.weight(1f).height(110.dp),
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MetricCard(
                                    title = stringResource(R.string.metric_sales_month),
                                    value = data.cantVentasMes.toString(),
                                    icon = Icons.Default.ReceiptLong,
                                    modifier = Modifier.weight(1f).height(110.dp),
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                MetricCard(
                                    title = stringResource(R.string.metric_total_month),
                                    value = data.totalVentasMes.formatCurrency(),
                                    icon = Icons.Default.Payments,
                                    modifier = Modifier.weight(1f).height(110.dp),
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        item {
                            Text(
                                text = stringResource(R.string.recent_sales_today),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (data.ventasHoy.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = stringResource(R.string.no_sales_today),
                                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        } else {
                            items(data.ventasHoy) { venta ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(16.dp)
                                            .fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = stringResource(R.string.receipt_label, venta.numeroRecibo),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = venta.fecha.formatDate(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Text(
                                            text = venta.total.formatCurrency(),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}