package com.example.firstaid.guide.ui.emergency

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyContactListScreen(
    navController: NavController,
    viewModel: EmergencyContactViewModel
) {
    val contacts = viewModel.contacts.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Contactos de emergencia") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("emergencyContactForm") }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            LazyColumn(Modifier.weight(1f)) {
                items(contacts.value) { contact ->
                    ListItem(
                        headlineContent = { Text(contact.name) },
                        supportingContent = { Text(contact.phone) },
                        trailingContent = {
                            IconButton(onClick = { viewModel.deleteContact(contact) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Borrar")
                            }
                        }
                    )
                    Divider()
                }
            }

            Text(
                text = "(${contacts.value.size}/3 contactos)",
                modifier = Modifier.padding(16.dp)
            )

            if (contacts.value.isNotEmpty()) {
                Button(
                    onClick = { viewModel.sendEmergencyAlert(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("🚨 Enviar alerta rápida")
                }
            }
        }
    }
}
