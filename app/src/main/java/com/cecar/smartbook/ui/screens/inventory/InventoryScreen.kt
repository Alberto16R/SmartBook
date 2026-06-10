package com.cecar.smartbook.ui.screens.inventory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.cecar.smartbook.R
import com.cecar.smartbook.domain.model.Inventory
import com.cecar.smartbook.ui.components.loading.LoadingIndicator
import com.cecar.smartbook.ui.components.navigation.SmartBookTopBar
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.viewmodel.InventoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    navController: NavHostController
) {
    val viewModel: InventoryViewModel = viewModel()
    val state by viewModel.inventoryState.collectAsState()
    var loteQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadInventory()
    }

    Scaffold(
        topBar = {
            SmartBookTopBar(
                title = stringResource(R.string.inventory_management),
                actions = {
                    IconButton(onClick = { viewModel.loadInventory(loteQuery.toIntOrNull()) }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = loteQuery,
                onValueChange = { 
                    loteQuery = it
                    viewModel.loadInventory(it.toIntOrNull())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text(stringResource(R.string.filter_by_lot)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when (val result = state) {
                    is UiState.Loading -> LoadingIndicator(message = stringResource(R.string.loading_inventory))
                    is UiState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = result.message)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadInventory(loteQuery.toIntOrNull()) }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (result.data.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.no_inventory), color = MaterialTheme.colorScheme.secondary)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(result.data) { index, inventory ->
                                    val isAlternate = index % 2 != 0
                                    InventoryItem(
                                        inventory = inventory,
                                        containerColor = if (isAlternate) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface,
                                        contentColor = if (isAlternate) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
fun InventoryItem(
    inventory: Inventory,
    containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surface,
    contentColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = inventory.nombreLibro,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${inventory.nivelLibro} - ${inventory.edicionLibro} (${inventory.tipoLibro})",
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.7f)
            )
            Text(
                text = stringResource(R.string.label_lote_prefix, inventory.lote),
                style = MaterialTheme.typography.labelSmall,
                color = if (containerColor == MaterialTheme.colorScheme.surface) MaterialTheme.colorScheme.primary else contentColor
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InventoryMetric(
                    label = stringResource(R.string.units),
                    value = inventory.cantidadIngresada.toString(),
                    color = if (containerColor == MaterialTheme.colorScheme.surface) MaterialTheme.colorScheme.primary else contentColor
                )
                InventoryMetric(
                    label = stringResource(R.string.sold_stock),
                    value = inventory.cantidadVendida.toString(),
                    color = MaterialTheme.colorScheme.error
                )
                InventoryMetric(
                    label = stringResource(R.string.available_stock),
                    value = inventory.stockDisponible.toString(),
                    color = if (containerColor == MaterialTheme.colorScheme.surface) MaterialTheme.colorScheme.tertiary else contentColor
                )
            }
        }
    }
}

@Composable
fun InventoryMetric(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
    }
}
