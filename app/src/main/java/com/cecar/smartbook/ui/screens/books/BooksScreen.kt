package com.cecar.smartbook.ui.screens.books

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.cecar.smartbook.domain.model.Book
import com.cecar.smartbook.ui.components.loading.LoadingIndicator
import com.cecar.smartbook.ui.components.navigation.SmartBookTopBar
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.utils.formatCurrency
import com.cecar.smartbook.viewmodel.BookViewModel
import com.cecar.smartbook.viewmodel.LotViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(
    navController: NavHostController
) {
    val viewModel: BookViewModel = viewModel()
    val state by viewModel.booksState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var selectedBook by remember { mutableStateOf<Book?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadBooks()
    }

    Scaffold(
        topBar = {
            SmartBookTopBar(
                title = stringResource(R.string.books_management),
                actions = {
                    IconButton(onClick = { viewModel.loadBooks() }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedBook = null
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_book))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    searchQuery = it
                    viewModel.loadBooks(nombre = it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text(stringResource(R.string.search)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when (val result = state) {
                    is UiState.Loading -> LoadingIndicator(message = stringResource(R.string.loading_books))
                    is UiState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = result.message)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadBooks() }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (result.data.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.no_books), color = MaterialTheme.colorScheme.secondary)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 80.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(result.data) { book ->
                                    BookItem(
                                        book = book,
                                        onEdit = {
                                            selectedBook = book
                                            showDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }

        if (showDialog) {
            BookDialog(
                book = selectedBook,
                onDismiss = { showDialog = false },
                onConfirm = { nombre, nivel, tipo, edicion, unidades, lote, vCompra, vVenta ->
                    if (selectedBook == null) {
                        viewModel.createBook(nombre, nivel, tipo, edicion, unidades, lote, vCompra, vVenta) {
                            showDialog = false
                        }
                    } else {
                        viewModel.updateBook(selectedBook!!.id!!, nombre, nivel, tipo, edicion) {
                            showDialog = false
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun BookItem(
    book: Book,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${book.nivel} • ${book.edicion}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = if (book.tipo == "Workbook") stringResource(R.string.label_workbook) else stringResource(R.string.label_students_book),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.label_stock_total, book.stockTotal ?: 0),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if ((book.stockTotal ?: 0) > 10) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = book.valorVentaPublico?.formatCurrency() ?: "$0",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            
            IconButton(
                onClick = onEdit,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDialog(
    book: Book?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, String, Int, Int, Double, Double) -> Unit
) {
    var nombre by remember { mutableStateOf(book?.nombre ?: "") }
    var nivel by remember { mutableStateOf(book?.nivel ?: "") }
    var edicion by remember { mutableStateOf(book?.edicion ?: "") }
    var tipo by remember { mutableIntStateOf(if (book?.tipo == "Workbook") 2 else 1) }
    
    var unidades by remember { mutableStateOf("0") }
    var selectedLoteId by remember { mutableStateOf<Int?>(null) }
    var valorCompra by remember { mutableStateOf("0") }
    var valorVenta by remember { mutableStateOf("0") }

    val lotViewModel: LotViewModel = viewModel()
    val lotsState by lotViewModel.lotsState.collectAsState()

    LaunchedEffect(Unit) {
        lotViewModel.loadLots()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(if (book == null) stringResource(R.string.new_book) else stringResource(R.string.edit_book), fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text(stringResource(R.string.book_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = nivel,
                    onValueChange = { nivel = it },
                    label = { Text(stringResource(R.string.level)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = edicion,
                    onValueChange = { edicion = it },
                    label = { Text(stringResource(R.string.edition)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                
                Text(stringResource(R.string.type), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = tipo == 1, onClick = { tipo = 1 })
                        Text(stringResource(R.string.label_students_book))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = tipo == 2, onClick = { tipo = 2 })
                        Text(stringResource(R.string.label_workbook))
                    }
                }

                if (book == null) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    Text(stringResource(R.string.initial_inventory_details), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    var expanded by remember { mutableStateOf(false) }
                    val defaultLoteText = stringResource(R.string.select_lot)
                    var selectedLoteText by remember { mutableStateOf(defaultLoteText) }

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedLoteText,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.lote)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            when (val state = lotsState) {
                                is UiState.Success -> {
                                    if (state.data.isEmpty()) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.no_lots_error)) },
                                            onClick = { expanded = false },
                                            enabled = false
                                        )
                                    } else {
                                        state.data.forEach { lot ->
                                            DropdownMenuItem(
                                                text = { Text(lot.lote.toString()) },
                                                onClick = {
                                                    selectedLoteId = lot.lote
                                                    selectedLoteText = lot.lote.toString()
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                is UiState.Error -> {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.error_loading_lots)) },
                                        onClick = { lotViewModel.loadLots() }
                                    )
                                }
                                is UiState.Loading -> {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.loading_lots)) },
                                        onClick = { },
                                        enabled = false
                                    )
                                }
                                else -> {}
                            }
                        }
                    }
                    
                    if (selectedLoteId == null) {
                        Text(
                            text = stringResource(R.string.lote_format_error),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    OutlinedTextField(
                        value = unidades,
                        onValueChange = { unidades = it },
                        label = { Text(stringResource(R.string.units)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )
                    OutlinedTextField(
                        value = valorCompra,
                        onValueChange = { valorCompra = it },
                        label = { Text(stringResource(R.string.purchase_value)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )
                    OutlinedTextField(
                        value = valorVenta,
                        onValueChange = { valorVenta = it },
                        label = { Text(stringResource(R.string.sale_value)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        nombre, nivel, tipo, edicion,
                        unidades.toIntOrNull() ?: 0,
                        selectedLoteId ?: 0,
                        valorCompra.toDoubleOrNull() ?: 0.0,
                        valorVenta.toDoubleOrNull() ?: 0.0
                    )
                },
                enabled = nombre.isNotBlank() && (book != null || selectedLoteId != null)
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
