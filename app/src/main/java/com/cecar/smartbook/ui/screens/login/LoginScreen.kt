package com.cecar.smartbook.ui.screens.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.cecar.smartbook.R
import com.cecar.smartbook.ui.components.buttons.PrimaryButton
import com.cecar.smartbook.ui.components.textfields.PrimaryTextField
import com.cecar.smartbook.ui.state.UiState
import com.cecar.smartbook.ui.theme.TextSecondary
import com.cecar.smartbook.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val state by authViewModel.loginState.collectAsState()

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    val isLoading = state is UiState.Loading

    LaunchedEffect(state) {
        if (state is UiState.Error) {
            Toast.makeText(context, (state as UiState.Error).message, Toast.LENGTH_SHORT).show()
            authViewModel.resetState()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo SmartBooks",
            modifier = Modifier.size(160.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))

        PrimaryTextField(
            value = email,
            onValueChange = { email = it },
            label = stringResource(R.string.email_placeholder),
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        PrimaryTextField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.password_placeholder),
            isPasswordField = true,
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }
        )

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            TextButton(onClick = { }) {
                Text(
                    text = stringResource(R.string.forgot_password),
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        PrimaryButton(
            text = if (isLoading) stringResource(R.string.logging_in) else stringResource(R.string.login_button),
            onClick = { authViewModel.login(email, password, onLoginSuccess) },
            enabled = !isLoading
        )
    }
}