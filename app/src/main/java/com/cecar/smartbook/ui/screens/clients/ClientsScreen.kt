package com.cecar.smartbook.ui.screens.clients

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.cecar.smartbook.R
import com.cecar.smartbook.domain.model.Client
import com.cecar.smartbook.ui.components.loading.LoadingIndicator
import com.cecar.smartbook.ui.components.navigation.SmartBookTopBar
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.viewmodel.ClientViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(
    navController: NavHostController
) {
    val viewModel: ClientViewModel = viewModel()
    val state by viewModel.clientsState.collectAsState()
    val operationState by viewModel.operationState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var selectedClient by remember { mutableStateOf<Client?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadClients()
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
                title = stringResource(R.string.clients_management),
                actions = {
                    IconButton(onClick = { viewModel.loadClients() }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedClient = null
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_client))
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
                    viewModel.loadClients(it)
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
                    is UiState.Loading -> LoadingIndicator(message = stringResource(R.string.loading_clients))
                    is UiState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = result.message)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadClients() }) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (result.data.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.no_clients), color = MaterialTheme.colorScheme.secondary)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 80.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(result.data) { client ->
                                    ClientItem(
                                        client = client,
                                        onEdit = {
                                            selectedClient = client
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
            ClientDialog(
                client = selectedClient,
                onDismiss = { showDialog = false },
                onConfirm = { clientData ->
                    if (selectedClient == null) {
                        viewModel.createClient(clientData) { }
                    } else {
                        viewModel.updateClient(selectedClient!!.identificacion, clientData) { }
                    }
                }
            )
        }
    }
}

@Composable
fun ClientItem(
    client: Client,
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
                    text = client.nombres.uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Badge,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.label_id_prefix, client.identificacion),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = client.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.label_cel_prefix, client.celular),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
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
fun ClientDialog(
    client: Client?,
    onDismiss: () -> Unit,
    onConfirm: (Client) -> Unit
) {
    var identificacion by remember { mutableStateOf(client?.identificacion ?: "") }
    var nombres by remember { mutableStateOf(client?.nombres ?: "") }
    var email by remember { mutableStateOf(client?.email ?: "") }
    var celular by remember { mutableStateOf(client?.celular ?: "") }
    var fechaNacimiento by remember { mutableStateOf(TextFieldValue(client?.fechaNacimiento ?: "")) }

    var emailError by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (client == null) stringResource(R.string.new_client) else stringResource(R.string.edit_client), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = identificacion,
                    onValueChange = { identificacion = it },
                    label = { Text(stringResource(R.string.identification)) },
                    enabled = client == null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = nombres,
                    onValueChange = { nombres = it },
                    label = { Text(stringResource(R.string.names)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { 
                        email = it
                        emailError = if (!it.contains("@")) context.getString(R.string.error_invalid_email) else null
                    },
                    label = { Text(stringResource(R.string.email)) },
                    modifier = Modifier.fillMaxWidth(),
                    isError = emailError != null,
                    supportingText = { emailError?.let { Text(it) } },
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = celular,
                    onValueChange = { celular = it },
                    label = { Text(stringResource(R.string.phone)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = fechaNacimiento,
                    onValueChange = { newVal ->
                        val input = newVal.text
                        if (input.length <= 10) {
                            val isDeleting = input.length < fechaNacimiento.text.length
                            val clean = input.filter { it.isDigit() }
                            val sb = StringBuilder()
                            
                            for (i in clean.indices) {
                                sb.append(clean[i])
                                if ((i == 3 || i == 5) && i < clean.length - 1) {
                                    sb.append("-")
                                }
                            }
                            
                            var finalText = sb.toString()
                            var cursorPosition = newVal.selection.start
                            
                            // Si estamos escribiendo y llegamos al punto de un guion, lo añadimos y movemos el cursor
                            if (!isDeleting) {
                                if (clean.length == 4 && !finalText.contains("-")) {
                                    finalText = "$finalText-"
                                    cursorPosition = 5
                                } else if (clean.length == 6 && finalText.count { it == '-' } == 1) {
                                    finalText = "$finalText-"
                                    cursorPosition = 8
                                }
                            }
                            
                            // Ajustar el cursor si se posicionó justo antes de un guion recién añadido
                            if (!isDeleting && (cursorPosition == 4 || cursorPosition == 7) && finalText.length > cursorPosition) {
                                if (finalText[cursorPosition] == '-') {
                                    cursorPosition++
                                }
                            }

                            fechaNacimiento = TextFieldValue(
                                text = finalText,
                                selection = TextRange(cursorPosition.coerceAtMost(finalText.length))
                            )
                        }
                    },
                    label = { Text(stringResource(R.string.birth_date)) },
                    placeholder = { Text(stringResource(R.string.placeholder_date_format)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (email.contains("@")) {
                        onConfirm(Client(
                            identificacion = identificacion,
                            nombres = nombres,
                            email = email,
                            celular = celular,
                            fechaNacimiento = fechaNacimiento.text
                        ))
                    } else {
                        emailError = context.getString(R.string.error_invalid_email)
                    }
                },
                enabled = email.isNotBlank() && nombres.isNotBlank() && identificacion.isNotBlank()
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
