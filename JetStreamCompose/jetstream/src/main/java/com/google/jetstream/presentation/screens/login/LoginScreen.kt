package com.google.jetstream.presentation.screens.login

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.tv.material3.*
import com.google.jetstream.data.repositories.XtreamRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: XtreamRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState = _uiState.asStateFlow()

    fun login(url: String, user: String, pass: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                val response = repository.login(url, user, pass)
                if (response.userInfo.auth == 1) {
                    _uiState.value = LoginUiState.Success
                } else {
                    _uiState.value = LoginUiState.Error(response.userInfo.message)
                }
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    object Success : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    var url by remember { mutableStateOf("http://") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is LoginUiState.Success) {
            onLoginSuccess()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.width(400.dp)
        ) {
            Text(text = "Xtream Codes Login", style = MaterialTheme.typography.headlineMedium)

            // Note: TvMaterial3 TextField is slightly different or experimental.
            // Using BasicTextField or similar might be needed if Material3 TextField behaves oddly on TV.
            // But let's try to simulate standard input fields.
            // Since TvMaterial3 doesn't have a TextField component identical to Mobile M3 yet,
            // we might need to rely on standard compose foundation or implement a custom one.
            // For simplicity in this environment, I'll use a placeholder structure or
            // standard Compose Material (non-TV) components if available, but I should stick to TV libraries if possible.
            // Actually, `androidx.tv.material3` doesn't have TextField yet.
            // Usually we use `androidx.compose.material3.TextField` or `androidx.compose.material.TextField`.
            // I'll assume I can use standard Material3 components for input fields.

            androidx.compose.material3.TextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Server URL (http://...)") },
                modifier = Modifier.fillMaxWidth()
            )

            androidx.compose.material3.TextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth()
            )

            androidx.compose.material3.TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState is LoginUiState.Error) {
                Text(
                    text = (uiState as LoginUiState.Error).message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = { viewModel.login(url, username, password) },
                enabled = uiState !is LoginUiState.Loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (uiState is LoginUiState.Loading) "Logging in..." else "Login")
            }
        }
    }
}
