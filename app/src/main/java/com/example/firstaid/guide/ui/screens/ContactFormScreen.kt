package com.example.firstaid.guide.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.example.firstaid.guide.data.repository.ContactRepository
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.example.firstaid.guide.data.local.entity.Contact
import com.example.firstaid.guide.ui.ContactViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactFormScreen(
    navController: NavController,
    viewModel: ContactViewModel,
    contactId: Int?
) {
    val coroutineScope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    // Si estamos editando, cargar los datos del contacto
    if (contactId != null) {
        LaunchedEffect(contactId) {
            viewModel.getContactById(contactId)
        }

        val currentContact by viewModel.currentContact.collectAsState()
        LaunchedEffect(currentContact) {
            currentContact?.let {
                name = it.name
                phone = it.phone
                email = it.email
                address = it.address ?: ""
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (contactId == null) "Agregar Contacto" else "Editar Contacto") },
                navigationIcon = {
                    IconButton(onClick = {
                        // Regresar a la lista de contactos
                        navController.popBackStack()
                    }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Teléfono") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Dirección") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank()) {
                            val contact = Contact(
                                id = contactId ?: 0,
                                name = name,
                                phone = phone,
                                email = email,
                                address = address.ifBlank { null }
                            )

                            coroutineScope.launch {
                                if (contactId == null) {
                                    viewModel.insert(contact)
                                } else {
                                    viewModel.update(contact)
                                }
                                navController.popBackStack()
                            }
                        }
                    },
                    enabled = name.isNotBlank() && phone.isNotBlank()
                ) {
                    Text(if (contactId == null) "Agregar" else "Actualizar")
                }
            }
        }
    }
}