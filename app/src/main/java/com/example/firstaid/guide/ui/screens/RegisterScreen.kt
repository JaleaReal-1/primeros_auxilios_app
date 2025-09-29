package com.example.firstaid.guide.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firstaid.guide.data.UserEntity
import com.example.firstaid.guide.ui.auth.AuthViewModel
import com.example.firstaid.guide.ui.auth.AuthViewModelFactory
import com.example.firstaid.guide.ui.components.InputField
import com.example.firstaid.guide.ui.components.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(
            LocalContext.current.applicationContext as Application
        )
    )
) {
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var sexo by remember { mutableStateOf("") }
    var celular by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val registerSuccess by viewModel.registerSuccess.collectAsState()
    val registerError by viewModel.registerError.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Validaciones
    val isEmailValid = email.isNotEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    val isPasswordValid = password.length >= 6
    val isPasswordMatch = password == confirmPassword && confirmPassword.isNotEmpty()
    val isFormValid = nombres.isNotEmpty() && apellidos.isNotEmpty() && edad.isNotEmpty() &&
            sexo.isNotEmpty() && celular.isNotEmpty() && isEmailValid && isPasswordValid && isPasswordMatch

    LaunchedEffect(registerSuccess) {
        if (registerSuccess) {
            onRegisterSuccess()
        }
    }

    // Mostrar loading si está cargando
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Crear Cuenta",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackToLogin) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Imagen ilustrativa
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Registro",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(80.dp)
                    .padding(bottom = 24.dp)
            )

            // Campos de formulario
            InputField(
                value = nombres,
                onValueChange = { nombres = it },
                label = "Nombres",
                modifier = Modifier.padding(bottom = 12.dp),
                leadingIcon = { Icon(Icons.Default.Person, null) }
            )

            InputField(
                value = apellidos,
                onValueChange = { apellidos = it },
                label = "Apellidos",
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InputField(
                    value = edad,
                    onValueChange = { if (it.length <= 3) edad = it },
                    label = "Edad",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number
                )

                InputField(
                    value = sexo,
                    onValueChange = { if (it.length <= 1) sexo = it.uppercase() },
                    label = "Sexo (M/F)",
                    modifier = Modifier.weight(1f)
                )
            }

            InputField(
                value = celular,
                onValueChange = { celular = it },
                label = "Celular",
                modifier = Modifier.padding(bottom = 12.dp),
                keyboardType = KeyboardType.Phone,
                leadingIcon = { Icon(Icons.Default.Phone, null) }
            )

            InputField(
                value = email,
                onValueChange = { email = it },
                label = "Correo electrónico",
                modifier = Modifier.padding(bottom = 12.dp),
                keyboardType = KeyboardType.Email,
                isError = email.isNotEmpty() && !isEmailValid,
                errorMessage = if (email.isNotEmpty() && !isEmailValid) "Email no válido" else null,
                leadingIcon = { Icon(Icons.Default.Email, null) }
            )

            InputField(
                value = password,
                onValueChange = { password = it },
                label = "Contraseña",
                modifier = Modifier.padding(bottom = 12.dp),
                isPassword = true,
                isError = password.isNotEmpty() && !isPasswordValid,
                errorMessage = if (password.isNotEmpty() && !isPasswordValid) "Mínimo 6 caracteres" else null,
                leadingIcon = { Icon(Icons.Default.Lock, null) }
            )

            InputField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirmar contraseña",
                modifier = Modifier.padding(bottom = 16.dp),
                isPassword = true,
                isError = confirmPassword.isNotEmpty() && !isPasswordMatch,
                errorMessage = if (confirmPassword.isNotEmpty() && !isPasswordMatch) "Las contraseñas no coinciden" else null
            )

            if (!registerError.isNullOrEmpty()) {
                Text(
                    text = registerError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )
            }

            PrimaryButton(
                text = "Crear Cuenta",
                onClick = {
                    val user = UserEntity(
                        nombres = nombres,
                        apellidos = apellidos,
                        edad = edad.toIntOrNull() ?: 0,
                        sexo = sexo,
                        celular = celular,
                        email = email,
                        password = password
                    )
                    viewModel.register(user)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = isFormValid
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "¿Ya tienes cuenta?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            TextButton(
                onClick = onBackToLogin
            ) {
                Text("Iniciar sesión")
            }
        }
    }
}