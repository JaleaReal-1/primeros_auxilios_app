package com.example.firstaid.guide.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.firstaid.guide.data.ContentDao
import com.example.firstaid.guide.data.ContentEntity

import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentScreen(categoryId: Int,categoryName: String ,contentDao: ContentDao, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    var contents by remember { mutableStateOf(listOf<ContentEntity>()) }

    // Cargar contenidos al iniciar
    LaunchedEffect(Unit) {
        contents = contentDao.getByCategory(categoryId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(categoryName) },
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = steps,
                onValueChange = { steps = it },
                label = { Text("Pasos / Descripción") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Button(
                onClick = {
                    scope.launch {
                        contentDao.insert(ContentEntity(categoryId = categoryId, title = title, steps = steps))
                        contents = contentDao.getByCategory(categoryId)
                        title = ""
                        steps = ""
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Agregar Guía")
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(contents) { content ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(content.title, style = MaterialTheme.typography.titleMedium)
                            Text(content.steps, style = MaterialTheme.typography.bodyMedium)

                            Row {
                                Button(onClick = {
                                    scope.launch {
                                        contentDao.delete(content)
                                        contents = contentDao.getByCategory(categoryId)
                                    }
                                }) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
