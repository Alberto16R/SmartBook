package com.cecar.smartbook.ui.screens.users

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.cecar.smartbook.R
import com.cecar.smartbook.domain.model.User
import com.cecar.smartbook.ui.components.feedback.EmptyState
import com.cecar.smartbook.ui.components.loading.LoadingIndicator
import com.cecar.smartbook.ui.components.navigation.SmartBookTopBar
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(
    navController: NavHostController
) {
    val viewModel: UserViewModel = viewModel()
    val state by viewModel.usersState.collectAsState()
    val operationState by viewModel.operationState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var selectedUser by remember { mutableStateOf<User?>(null) }
    
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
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
                title = stringResource(R.string.users_management),
                actions = {
                    IconButton(onClick = { viewModel.loadUsers() }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedUser = null
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_user))
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val result = state) {
                is UiState.Loading -> LoadingIndicator(message = stringResource(R.string.loading_users))
                is UiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = result.message)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadUsers() }) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
                is UiState.Success -> {
                    if (result.data.isEmpty()) {
                        EmptyState(message = stringResource(R.string.no_users))
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(result.data) { user ->
                                UserItem(
                                    user = user,
                                    onEdit = {
                                        selectedUser = user
                                        showDialog = true
                                    },
                                    onToggleStatus = {
                                        viewModel.changeUserStatus(user.id)
                                    }
                                )
                            }
                        }
                    }
                }
                else -> {}
            }
        }

        if (showDialog) {
            UserDialog(
                user = selectedUser,
                onDismiss = { showDialog = false },
                onConfirm = { id, iden, nom, email, pass, rol, act ->
                    if (id == null) {
                        viewModel.createUser(iden, nom, email, pass!!, rol) {
                            showDialog = false
                        }
                    } else {
                        viewModel.updateUser(id, nom, email, rol, act) {
                            showDialog = false
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun UserItem(
    user: User,
    onEdit: () -> Unit,
    onToggleStatus: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = user.nombres, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (user.rol.uppercase() == "ADMIN") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = user.rol,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (user.activo) stringResource(R.string.user_active) else stringResource(R.string.user_inactive),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (user.activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                    Switch(
                        checked = user.activo,
                        onCheckedChange = { onToggleStatus() },
                        modifier = Modifier.graphicsLayer(scaleX = 0.7f, scaleY = 0.7f)
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit), tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDialog(
    user: User?,
    onDismiss: () -> Unit,
    onConfirm: (Int?, String, String, String, String?, Int, Boolean) -> Unit
) {
    var identificacion by remember { mutableStateOf(user?.identificacion ?: "") }
    var nombres by remember { mutableStateOf(user?.nombres ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var password by remember { mutableStateOf("") }
    
    val initialRol = if (user?.rol?.uppercase() == "ADMIN") 1 else 2
    var rol by remember { mutableIntStateOf(initialRol) }
    var activo by remember { mutableStateOf(user?.activo ?: true) }

    var emailError by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (user == null) stringResource(R.string.new_user) else stringResource(R.string.edit_user), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = identificacion,
                    onValueChange = { identificacion = it },
                    label = { Text(stringResource(R.string.identification)) },
                    enabled = user == null,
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
                        emailError = if (!it.endsWith("@yopmail.com")) context.getString(R.string.error_email_yopmail) else null
                    },
                    label = { Text(stringResource(R.string.email)) },
                    modifier = Modifier.fillMaxWidth(),
                    isError = emailError != null,
                    supportingText = { emailError?.let { Text(it) } },
                    shape = MaterialTheme.shapes.medium
                )
                if (user == null) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.password_placeholder)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )
                }
                Text(stringResource(R.string.user_role), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = rol == 1, onClick = { rol = 1 })
                        Text(stringResource(R.string.admin))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = rol == 2, onClick = { rol = 2 })
                        Text(stringResource(R.string.seller))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (email.endsWith("@yopmail.com")) {
                        onConfirm(user?.id, identificacion, nombres, email, if (user == null) password else null, rol, activo)
                    } else {
                        emailError = context.getString(R.string.error_email_yopmail)
                    }
                },
                enabled = email.isNotBlank() && nombres.isNotBlank() && identificacion.isNotBlank() && (user != null || password.isNotBlank())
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
