package com.example.firstaid.guide.ui

import android.R.attr.contentDescription
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.firstaid.guide.R
import com.example.firstaid.guide.data.ContentDao
import com.example.firstaid.guide.data.ContentEntity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyMainScreen(navController: NavController, contentDao: ContentDao? = null) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.emergency),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Imagen de fondo sutil
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_background), // Asegúrate de tener este recurso
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.05f),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Banner de emergencia
                EmergencyBanner()

                Spacer(modifier = Modifier.height(24.dp))

                // Sección: Contacto de emergencia
                EmergencyContactSection(navController)

                Spacer(modifier = Modifier.height(24.dp))

                // Sección: Evaluación de emergencia
                EmergencyAssessmentSection(navController)

                Spacer(modifier = Modifier.height(24.dp))

                // Sección: Guías rápidas de primeros auxilios
                FirstAidQuickGuides(navController = navController, contentDao = contentDao)

                Spacer(modifier = Modifier.height(24.dp))

                // Sección: Números de emergencia
                EmergencyNumbersSection()
            }
        }
    }
}

@Composable
fun EmergencyBanner() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = "Emergencia",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(40.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "¡EMERGENCIA!",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp
                )
                Text(
                    "Mantén la calma y sigue las instrucciones",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun EmergencyContactSection(navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = "Contactos",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Contactos de Emergencia",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Accede rápidamente a tus contactos de emergencia en caso de necesidad",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.navigate("contactList") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Gestionar Contactos", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EmergencyAssessmentSection(navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = "Evaluación",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Evaluación de Emergencia",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Realiza una evaluación guiada para determinar los pasos a seguir en una situación de emergencia",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.navigate("emergencyAssessment") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Iniciar evaluación", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun FirstAidQuickGuides(navController: NavController, contentDao: ContentDao?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        val items = remember { mutableStateListOf<ContentEntity>() }

        LaunchedEffect(contentDao) {
            val preferredOrder = listOf(
                "RCP básico",
                "Hemorragia nasal",
                "Quemadura leve",
                "Descarga eléctrica"
            )

            val all = try { contentDao?.getTop(50) ?: emptyList() } catch (e: Exception) { emptyList() }

            // Ordena por prioridad definida y completa hasta 4 elementos
            val prioritized = all.sortedBy { c ->
                val idx = preferredOrder.indexOfFirst { it.equals(c.title, ignoreCase = true) }
                if (idx == -1) Int.MAX_VALUE else idx
            }
            val selected = prioritized.take(4).ifEmpty { all.take(4) }

            items.clear()
            items.addAll(selected)
        }

        val isDark = isSystemInDarkTheme()
        val sectionTitleColor = MaterialTheme.colorScheme.onSurface

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.Favorite,
                    contentDescription = "Primeros auxilios",
                    tint = sectionTitleColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.quick_guides),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = sectionTitleColor
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjetas de guías rápidas dinámicas (hasta 4)
            val colors = listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary,
                MaterialTheme.colorScheme.tertiary,
                MaterialTheme.colorScheme.primary
            )

            val cardTitleColor = MaterialTheme.colorScheme.onSurface

            for (rowIndex in 0 until 2) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (colIndex in 0 until 2) {
                        val i = rowIndex * 2 + colIndex
                        val item = items.getOrNull(i)
                        if (item != null) {
                            QuickGuideCard(
                                title = item.title,
                                description = stringResource(R.string.view_steps),
                                color = colors[i % colors.size],
                                modifier = Modifier.weight(1f),
                                titleColorOverride = cardTitleColor
                            ) {
                                navController.navigate("steps/${item.id}")
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        if (colIndex == 0) Spacer(modifier = Modifier.width(12.dp))
                    }
                }
                if (rowIndex == 0) Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun QuickGuideCard(
    title: String,
    description: String,
    color: Color,
    modifier: Modifier = Modifier,
    titleColorOverride: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp),
        onClick = { onClick?.invoke() }
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = if (titleColorOverride == Color.Unspecified) color else titleColorOverride,
                textAlign = TextAlign.Center,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                color = color,
                textAlign = TextAlign.Center,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun EmergencyNumbersSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.emergency_numbers),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Números de emergencia
            EmergencyNumberItem("Policía Nacional", "105")
            Spacer(modifier = Modifier.height(8.dp))
            EmergencyNumberItem("Bomberos", "116")
            Spacer(modifier = Modifier.height(8.dp))
            EmergencyNumberItem("Emergencias Médicas", "117")
            Spacer(modifier = Modifier.height(8.dp))
            EmergencyNumberItem("Defensa Civil", "115")
        }
    }
}

@Composable
fun EmergencyNumberItem(service: String, number: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.take(2),
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = service,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = number,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            )
        }

        Text(
            text = "LLAMAR",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}