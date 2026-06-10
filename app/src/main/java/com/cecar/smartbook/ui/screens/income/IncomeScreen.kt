package com.cecar.smartbook.ui.screens.income

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.cecar.smartbook.R
import com.cecar.smartbook.domain.model.Income
import com.cecar.smartbook.ui.components.loading.LoadingIndicator
import com.cecar.smartbook.ui.components.navigation.SmartBookTopBar
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.utils.formatCurrency
import com.cecar.smartbook.utils.formatDate
import com.cecar.smartbook.viewmodel.BookViewModel
import com.cecar.smartbook.viewmodel.IncomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeScreen(
    navController: NavHostController
) {
    val viewModel: IncomeViewModel = viewModel()
    val state by viewModel.incomesState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadIncomes()
    }

    var loteFilter by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            SmartBookTopBar(
                title = stringResource(R.string.income_management),
                actions = {
                    IconButton(onClick = { viewModel.loadIncomes(lote = loteFilter.toIntOrNull()) }) {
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
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_income))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = loteFilter,
                onValueChange = { 
                    loteFilter = it
                    viewModel.loadIncomes(lote = it.toIntOrNull())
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
                    is UiState.Loading -> LoadingIndicator(message = stringResource(R.string.loading_income))
                    is UiState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = result.message)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadIncomes() }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (result.data.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.no_income), color = MaterialTheme.colorScheme.secondary)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 80.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(result.data) { income ->
                                    IncomeItem(income = income)
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }

        if (showDialog) {
            NewIncomeDialog(
                onDismiss = { showDialog = false },
                onConfirm = { income ->
                    viewModel.createIncome(income) {
                        showDialog = false
                    }
                }
            )
        }
    }
}

@Composable
fun IncomeItem(income: Income) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = income.libroNombre ?: stringResource(R.string.label_income_record),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = income.fecha?.formatDate() ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(
                        text = stringResource(R.string.label_lote_prefix, income.lote),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.label_cant_prefix, income.unidades),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
            
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.label_costo_compra),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = income.valorCompra.formatCurrency(),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.label_valor_venta),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = income.valorVentaPublico.formatCurrency(),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewIncomeDialog(
    onDismiss: () -> Unit,
    onConfirm: (Income) -> Unit
) {
    var libroId by remember { mutableStateOf("") }
    var unidades by remember { mutableStateOf("") }
    var lote by remember { mutableStateOf("") }
    var valorCompra by remember { mutableStateOf("") }
    var valorVenta by remember { mutableStateOf("") }
    
    val bookViewModel: BookViewModel = viewModel()
    val booksState by bookViewModel.booksState.collectAsState()
    
    LaunchedEffect(Unit) {
        bookViewModel.loadBooks()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.new_income), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (booksState is UiState.Success) {
                    val books = (booksState as UiState.Success<List<com.cecar.smartbook.domain.model.Book>>).data
                    var expanded by remember { mutableStateOf(false) }
                    val defaultBookName = stringResource(R.string.select_book)
                    var selectedBookName by remember { mutableStateOf(defaultBookName) }

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedBookName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.label_libro)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            books.forEach { book ->
                                DropdownMenuItem(
                                    text = { Text(book.nombre) },
                                    onClick = {
                                        libroId = book.id.toString()
                                        selectedBookName = book.nombre
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = unidades,
                    onValueChange = { unidades = it },
                    label = { Text(stringResource(R.string.units)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lote,
                    onValueChange = { lote = it },
                    label = { Text(stringResource(R.string.lote)) },
                    placeholder = { Text(stringResource(R.string.lote_placeholder)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = valorCompra,
                    onValueChange = { valorCompra = it },
                    label = { Text(stringResource(R.string.purchase_value)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = valorVenta,
                    onValueChange = { valorVenta = it },
                    label = { Text(stringResource(R.string.sale_value)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(Income(
                        libroId = libroId.toIntOrNull(),
                        unidades = unidades.toIntOrNull() ?: 0,
                        lote = lote.toIntOrNull() ?: 0,
                        valorCompra = valorCompra.toDoubleOrNull() ?: 0.0,
                        valorVentaPublico = valorVenta.toDoubleOrNull() ?: 0.0
                    ))
                },
                enabled = libroId.isNotBlank() && unidades.isNotBlank() && lote.isNotBlank()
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
