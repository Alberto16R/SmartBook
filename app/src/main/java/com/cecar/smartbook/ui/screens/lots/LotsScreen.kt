package com.cecar.smartbook.ui.screens.lots

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.cecar.smartbook.R
import com.cecar.smartbook.domain.model.Lot
import com.cecar.smartbook.ui.components.loading.LoadingIndicator
import com.cecar.smartbook.ui.components.navigation.SmartBookTopBar
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.viewmodel.LotViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LotsScreen(
    navController: NavHostController
) {
    val viewModel: LotViewModel = viewModel()
    val state by viewModel.lotsState.collectAsState()
    val operationState by viewModel.operationState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadLots()
    }

    LaunchedEffect(operationState) {
        if (operationState is UiState.Success) {
            android.widget.Toast.makeText(context, (operationState as UiState.Success).data, android.widget.Toast.LENGTH_SHORT).show()
            showDialog = false
        } else if (operationState is UiState.Error) {
            android.widget.Toast.makeText(context, (operationState as UiState.Error).message, android.widget.Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            SmartBookTopBar(
                title = stringResource(R.string.nav_lots),
                actions = {
                    IconButton(onClick = { viewModel.loadLots() }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.nav_lots))
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val result = state) {
                is UiState.Loading -> LoadingIndicator(message = stringResource(R.string.loading_lots))
                is UiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = result.message)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadLots() }) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
                is UiState.Success -> {
                    if (result.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.no_lots_error), color = MaterialTheme.colorScheme.secondary)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(result.data) { lot ->
                                LotItem(lot = lot)
                            }
                        }
                    }
                }
                else -> {}
            }
        }

        if (showDialog) {
            NewLotDialog(
                onDismiss = { showDialog = false },
                onConfirm = { lote ->
                    viewModel.createLot(lote) {
                        showDialog = false
                    }
                }
            )
        }
    }
}

@Composable
fun LotItem(lot: Lot) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Lote: ${lot.lote}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.extraSmall
            ) {
                Text(
                    text = stringResource(R.string.user_active),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun NewLotDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var lote by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.nav_lots), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = lote,
                    onValueChange = { 
                        lote = it
                        error = if (it.isNotEmpty() && !it.matches(Regex("^\\d{4}[1-2]$"))) context.getString(R.string.lote_format_error) else null
                    },
                    label = { Text(stringResource(R.string.lote)) },
                    placeholder = { Text(stringResource(R.string.lote_placeholder)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = error != null,
                    supportingText = { error?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(lote.toInt()) },
                enabled = lote.matches(Regex("^\\d{4}[1-2]$"))
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
