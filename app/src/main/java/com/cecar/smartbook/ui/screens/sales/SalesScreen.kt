package com.cecar.smartbook.ui.screens.sales

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.cecar.smartbook.R
import com.cecar.smartbook.domain.model.Sale
import com.cecar.smartbook.domain.model.SaleItem
import com.cecar.smartbook.ui.components.loading.LoadingIndicator
import com.cecar.smartbook.ui.components.navigation.SmartBookTopBar
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.utils.formatCurrency
import com.cecar.smartbook.utils.formatDate
import com.cecar.smartbook.viewmodel.BookViewModel
import com.cecar.smartbook.viewmodel.SaleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(
    navController: NavHostController
) {
    val viewModel: SaleViewModel = viewModel()
    val state by viewModel.salesState.collectAsState()
    val operationState by viewModel.operationState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadSales()
    }

    LaunchedEffect(operationState) {
        if (operationState is UiState.Success) {
            android.widget.Toast.makeText(context, (operationState as UiState.Success).data, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.resetOperationState()
            showDialog = false
        } else if (operationState is UiState.Error) {
            android.widget.Toast.makeText(context, (operationState as UiState.Error).message, android.widget.Toast.LENGTH_LONG).show()
            viewModel.resetOperationState()
        }
    }

    Scaffold(
        topBar = {
            SmartBookTopBar(
                title = stringResource(R.string.sales_management),
                actions = {
                    IconButton(onClick = { viewModel.loadSales() }) {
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
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.new_sale))
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val result = state) {
                is UiState.Loading -> LoadingIndicator(message = stringResource(R.string.loading_sales))
                is UiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = result.message)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadSales() }) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
                is UiState.Success -> {
                    if (result.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.no_sales), color = MaterialTheme.colorScheme.secondary)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(result.data) { sale ->
                                SaleItemRow(sale = sale)
                            }
                        }
                    }
                }
                else -> {}
            }
        }

        if (showDialog) {
            NewSaleDialog(
                onDismiss = { showDialog = false },
                onConfirm = { sale ->
                    viewModel.createSale(sale) {
                        showDialog = false
                    }
                }
            )
        }
    }
}

@Composable
fun SaleItemRow(sale: Sale) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.receipt_label, sale.numeroRecibo ?: sale.numeroComprobante ?: "N/A"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = sale.clienteNombre ?: "Cliente: ${sale.identificacionCliente ?: "Genérico"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = sale.fecha?.formatDate() ?: "Sin fecha",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_total_venta),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    text = sale.total?.formatCurrency() ?: "$0",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSaleDialog(
    onDismiss: () -> Unit,
    onConfirm: (Sale) -> Unit
) {
    var idCliente by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }
    var bookSearchQuery by remember { mutableStateOf("") }
    val items = remember { mutableStateListOf<SaleItem>() }
    
    val bookViewModel: BookViewModel = viewModel()
    val booksState by bookViewModel.booksState.collectAsState()
    
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        bookViewModel.loadBooks()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        title = { 
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(stringResource(R.string.new_sale), fontWeight = FontWeight.Black)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Parte Superior: Inputs
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = idCliente,
                            onValueChange = { idCliente = it },
                            label = { Text(stringResource(R.string.client_id_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = observaciones,
                            onValueChange = { observaciones = it },
                            label = { Text(stringResource(R.string.observations)) },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 1
                        )
                    }
                }

                OutlinedTextField(
                    value = bookSearchQuery,
                    onValueChange = { bookSearchQuery = it },
                    placeholder = { Text(stringResource(R.string.search_book_to_sell)) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = MaterialTheme.shapes.extraLarge,
                    singleLine = true
                )
                
                // Cuadro 1: Libros disponibles (Scrollable, weight 1)
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (booksState is UiState.Success) {
                        val filteredBooks = (booksState as UiState.Success<List<com.cecar.smartbook.domain.model.Book>>).data
                            .filter { 
                                it.nombre.contains(bookSearchQuery, ignoreCase = true) && 
                                (it.stockTotal ?: 0) > 0 
                            }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(filteredBooks) { book ->
                                ListItem(
                                    headlineContent = { Text(book.nombre, fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                                    supportingContent = { Text("Lote: ${book.lote} • Stock: ${book.stockTotal}", fontSize = 12.sp) },
                                    trailingContent = {
                                        Button(
                                            onClick = {
                                                val existing = items.find { it.libroId == book.id }
                                                if (existing == null) {
                                                    items.add(SaleItem(
                                                        libroId = book.id!!,
                                                        lote = book.lote ?: 0,
                                                        cantidad = 1,
                                                        libroNombre = book.nombre,
                                                        precioUnitario = book.valorVentaPublico
                                                    ))
                                                    android.widget.Toast.makeText(context, context.getString(R.string.book_added), android.widget.Toast.LENGTH_SHORT).show()
                                                } else {
                                                    android.widget.Toast.makeText(context, context.getString(R.string.already_in_list), android.widget.Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            shape = MaterialTheme.shapes.medium,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text(stringResource(R.string.add_label), fontSize = 10.sp)
                                        }
                                    },
                                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
                                )
                            }
                        }
                    } else if (booksState is UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Cuadro 2: Items añadidos (Scrollable, weight 1)
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (items.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.no_books_added), style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            itemsIndexed(items) { index, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.libroNombre ?: stringResource(R.string.label_libro), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = stringResource(R.string.label_unit_price_suffix, item.precioUnitario?.formatCurrency() ?: "$0"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { if(item.cantidad > 1) items[index] = item.copy(cantidad = item.cantidad - 1) }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                        Text(item.cantidad.toString(), fontWeight = FontWeight.Black, fontSize = 12.sp)
                                        IconButton(onClick = { items[index] = item.copy(cantidad = item.cantidad + 1) }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(onClick = { items.removeAt(index) }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Resumen Total
                if (items.isNotEmpty()) {
                    val totalCalculado = items.sumOf { (it.precioUnitario ?: 0.0) * it.cantidad }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(R.string.total).uppercase(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(totalCalculado.formatCurrency(), fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(Sale(
                        identificacionCliente = idCliente,
                        numeroComprobante = "", // Se genera en el ViewModel
                        observaciones = observaciones,
                        items = items.toList()
                    ))
                },
                enabled = idCliente.isNotBlank() && items.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(0.6f),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(stringResource(R.string.save).uppercase(), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
