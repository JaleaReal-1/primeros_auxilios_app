package com.example.firstaid.guide.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.app.Activity
import com.example.firstaid.guide.R
import com.example.firstaid.guide.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracionScreen() {
    val viewModel: ConfiguracionViewModel = viewModel()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val language by viewModel.language.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    val context = LocalContext.current

    // Mostrar diálogos según el tipo
    when (showDialog) {
        "language" -> LanguageDialog(
            selected = language,
            onSelect = { viewModel.setLanguage(it) },
            onDismiss = { viewModel.hideDialog() }
        )
        "country" -> CountryDialog { viewModel.hideDialog() }
        "notifications" -> NotificationsDialog { viewModel.hideDialog() }
        "faq" -> FAQDialog { viewModel.hideDialog() }
        "support" -> SupportDialog { viewModel.hideDialog() }
        "terms" -> TermsDialog { viewModel.hideDialog() }
        "privacy" -> PrivacyDialog { viewModel.hideDialog() }
        "logout" -> {
            val activity = LocalContext.current as? Activity
            LogoutDialog(
                onConfirm = {
                    viewModel.hideDialog()
                    activity?.finishAffinity()
                },
                onDismiss = { viewModel.hideDialog() }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Título
        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.padding(16.dp)
        )

        // Sección: Preferencias de la aplicación
        SettingSection(title = stringResource(R.string.app_prefs)) {
            SettingItem(
                icon = Icons.Default.Notifications,
                title = "Notificaciones",
                subtitle = "Configurar notificaciones",
                onClick = { viewModel.showDialog("notifications") }
            )

            SettingItem(
                icon = Icons.Default.DarkMode,
                title = stringResource(R.string.dark_mode),
                subtitle = stringResource(R.string.dark_mode_desc)
            ) {
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = { viewModel.toggleDarkTheme() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurface,
                        uncheckedTrackColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        }

        // Separador
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Sección: Idioma y región
        SettingSection(title = stringResource(R.string.language_region)) {
            SettingItem(
                icon = Icons.Default.Language,
                title = stringResource(R.string.change_language),
                subtitle = when (language) { "es" -> stringResource(R.string.spanish); "en" -> stringResource(R.string.english); else -> stringResource(R.string.system) },
                onClick = { viewModel.showDialog("language") }
            )

            SettingItem(
                icon = Icons.Default.Public,
                title = "Cambiar país",
                subtitle = "Seleccionar región",
                onClick = { viewModel.showDialog("country") }
            )
        }

        // Separador
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Sección: Ayuda y soporte
        SettingSection(title = "Ayuda y soporte") {
            SettingItem(
                icon = Icons.Default.Help,
                title = "Preguntas frecuentes",
                subtitle = "Obtén respuestas a preguntas comunes",
                onClick = { viewModel.showDialog("faq") }
            )

            SettingItem(
                icon = Icons.Default.Support,
                title = "Contactar soporte",
                subtitle = "Obtén ayuda con cualquier problema",
                onClick = { viewModel.showDialog("support") }
            )
        }

        // Separador
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Sección: Legal
        SettingSection(title = "Legal") {
            SettingItem(
                icon = Icons.Default.Description,
                title = "Términos de servicio",
                subtitle = "Leer términos y condiciones",
                onClick = { viewModel.showDialog("terms") }
            )

            SettingItem(
                icon = Icons.Default.Security,
                title = "Política de privacidad",
                subtitle = "Cómo manejamos tus datos",
                onClick = { viewModel.showDialog("privacy") }
            )
        }

        // Separador
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Sección: Información de la app
        SettingSection(title = "Acerca de") {
            SettingItem(
                icon = Icons.Default.Info,
                title = "Versión",
                subtitle = "1.0.0" // Aquí podrías obtener la versión real
            ) {
                // Sin acción
            }

            SettingItem(
                icon = Icons.Default.ExitToApp,
                title = "Cerrar sesión",
                subtitle = "Salir de tu cuenta",
                textColor = PrimaryRed,
                onClick = { viewModel.showDialog("logout") }
            ) {
                // La acción se maneja con el onClick
            }
        }

        // Texto de seguridad
        Text(
            text = "La evaluación del proceso de comunicación se encuentra en el caso de que los procesos de comunicación puedan ser realizados.",
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextSecondary,
                fontSize = 12.sp
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun SettingSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
        content()
    }
}

@Composable
fun SettingItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    textColor: Color = OnBackgroundColor,
    onClick: (() -> Unit)? = null,
    action: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .heightIn(min = 56.dp)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Normal
                )
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            )
        }

        if (action != null) {
            action()
        } else if (onClick != null) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Ir",
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// Diálogos para las diferentes opciones
@Composable
fun LanguageDialog(selected: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.select_language), color = PrimaryRed) },
        text = {
            Column {
                LanguageOptionRow(stringResource(R.string.system), selected == "system") { onSelect("system") }
                LanguageOptionRow(stringResource(R.string.spanish), selected == "es") { onSelect("es") }
                LanguageOptionRow(stringResource(R.string.english), selected == "en") { onSelect("en") }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) { Text(stringResource(R.string.accept)) }
        }
    )
}

@Composable
private fun LanguageOptionRow(label: String, checked: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = checked, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = PrimaryRed))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label)
    }
}

@Composable
fun CountryDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar país", color = PrimaryRed) },
        text = { Text("Aquí iría el selector de países") },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                Text("Aceptar")
            }
        }
    )
}

@Composable
fun NotificationsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configurar notificaciones", color = PrimaryRed) },
        text = { Text("Aquí irían las opciones de notificaciones") },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                Text("Aceptar")
            }
        }
    )
}

@Composable
fun FAQDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Preguntas frecuentes", color = PrimaryRed) },
        text = { Text("Aquí irían las preguntas frecuentes") },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                Text("Aceptar")
            }
        }
    )
}

@Composable
fun SupportDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Contactar soporte", color = PrimaryRed) },
        text = { Text("Aquí iría la información de contacto") },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                Text("Aceptar")
            }
        }
    )
}

@Composable
fun TermsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Términos de servicio", color = PrimaryRed) },
        text = { Text("Aquí irían los términos de servicio") },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                Text("Aceptar")
            }
        }
    )
}

@Composable
fun PrivacyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Política de privacidad", color = PrimaryRed) },
        text = { Text("Aquí iría la política de privacidad") },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                Text("Aceptar")
            }
        }
    )
}

@Composable
fun LogoutDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cerrar sesión", color = PrimaryRed) },
        text = { Text("¿Estás seguro de que quieres cerrar sesión?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = PrimaryRed)
            }
        }
    )
}