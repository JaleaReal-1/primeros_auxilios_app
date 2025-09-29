package com.example.firstaid.guide.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.firstaid.guide.data.UserDao
import com.example.firstaid.guide.data.UserEntity
import androidx.compose.foundation.text.KeyboardOptions

@Composable
fun PerfilScreen(userDao: UserDao) {
    val scope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf<UserEntity?>(null) }
    var authMessage by remember { mutableStateOf<String?>(null) }

    if (currentUser == null) {
        AuthScreen(
            authMessage = authMessage,
            onLogin = { email, pass ->
                scope.launch {
                    val user = userDao.login(email.trim(), pass)
                    if (user != null) {
                        currentUser = user
                        authMessage = null
                    } else {
                        authMessage = "Correo o contraseña inválidos."
                    }
                }
            },
            onRegister = { nuevo ->
                scope.launch {
                    val existing = userDao.getByEmail(nuevo.email.trim())
                    if (existing != null) {
                        authMessage = "El correo ya está registrado."
                        return@launch
                    }
                    val id = userDao.insert(nuevo).toInt()
                    val saved = userDao.getById(id)
                    currentUser = saved
                    authMessage = null
                }
            }
        )
    } else {
        ProfileView(
            user = currentUser!!,
            onLogout = {
                currentUser = null
                authMessage = null
            }
        )
    }
}

@Composable
private fun AuthScreen(
    authMessage: String?,
    onLogin: (String, String) -> Unit,
    onRegister: (UserEntity) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Iniciar sesión", "Crear cuenta")

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        when (selectedTab) {
            0 -> LoginForm(onSubmit = onLogin)
            1 -> RegisterForm(onSubmit = onRegister)
        }

        if (!authMessage.isNullOrBlank()) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = authMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun LoginForm(onSubmit: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                if (email.isNotBlank() && password.isNotBlank()) {
                    onSubmit(email, password)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Iniciar sesión")
        }
    }
}

@Composable
private fun RegisterForm(onSubmit: (UserEntity) -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var edadText by remember { mutableStateOf("") }
    var sexo by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var celular by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var sexoMenuExpanded by remember { mutableStateOf(false) }
    val opcionesSexo = listOf("Masculino", "Femenino", "Otro")

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it },
                label = { Text("Nombre") }, modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = apellido, onValueChange = { apellido = it },
                label = { Text("Apellido") }, modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = edadText,
                onValueChange = { edadText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Edad") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )

            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = sexo,
                    onValueChange = {},
                    label = { Text("Sexo") },
                    readOnly = true,
                    trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { sexoMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = sexoMenuExpanded,
                    onDismissRequest = { sexoMenuExpanded = false }
                ) {
                    opcionesSexo.forEach { opt ->
                        DropdownMenuItem(
                            text = { Text(opt) },
                            onClick = {
                                sexo = opt
                                sexoMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = dni, onValueChange = { dni = it.filter { ch -> ch.isDigit() } },
                label = { Text("DNI") }, modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = celular, onValueChange = { celular = it.filter { ch -> ch.isDigit() } },
                label = { Text("Celular") }, modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                val edad = edadText.toIntOrNull()
                if (edad != null && nombre.isNotBlank() && apellido.isNotBlank()
                    && sexo.isNotBlank() && dni.isNotBlank()
                    && celular.isNotBlank() && email.isNotBlank()
                    && password.isNotBlank()
                ) {
                    onSubmit(
                        UserEntity(
                            nombre = nombre.trim(),
                            apellido = apellido.trim(),
                            edad = edad,
                            sexo = sexo,
                            dni = dni.trim(),
                            celular = celular.trim(),
                            email = email.trim(),
                            password = password
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crear cuenta")
        }
    }
}

@Composable
private fun ProfileView(user: UserEntity, onLogout: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.titleLarge)
        ProfileRow("Nombre", "${user.nombre} ${user.apellido}")
        ProfileRow("Edad", "${user.edad}")
        ProfileRow("Sexo", user.sexo)
        ProfileRow("DNI", user.dni)
        ProfileRow("Celular", user.celular)
        ProfileRow("Correo", user.email)

        Spacer(Modifier.height(24.dp))

        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Cerrar sesión")
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
