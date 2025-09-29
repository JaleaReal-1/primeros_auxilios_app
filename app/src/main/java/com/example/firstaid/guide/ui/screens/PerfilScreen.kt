package com.example.firstaid.guide.ui.screens

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.firstaid.guide.data.UserEntity
import com.example.firstaid.guide.ui.auth.AuthViewModel
import com.example.firstaid.guide.ui.auth.AuthViewModelFactory
import com.example.firstaid.guide.ui.theme.*

@Composable
fun PerfilScreen(
    navController: NavController? = null,
    viewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(LocalContext.current.applicationContext as Application)
    ),
    isGuestMode: Boolean = false,
    onLogout: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showAuthFromGuest by remember { mutableStateOf(false) }

    if (showAuthFromGuest) {
        AuthenticationFlow(
            navController = navController,
            viewModel = viewModel,
            onNavigateToLogin = { showAuthFromGuest = false },
            startWithRegister = true
        )
        return
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimaryRed)
        }
    } else {
        if (currentUser == null && !isGuestMode) {
            AuthenticationFlow(
                navController = navController,
                viewModel = viewModel,
                onNavigateToLogin = onNavigateToLogin
            )
        } else {
            ProfileDetailScreen(
                currentUser = currentUser,
                isGuestMode = isGuestMode,
                onLogout = {
                    viewModel.logout()
                    onLogout()
                },
                onEditProfile = {
                    navController?.navigate("editProfile")
                },
                onNavigateToRegister = {
                    showAuthFromGuest = true
                },
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun ProfileDetailScreen(
    currentUser: UserEntity?,
    isGuestMode: Boolean,
    onLogout: () -> Unit,
    onEditProfile: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: AuthViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header del perfil
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Perfil",
                modifier = Modifier.size(64.dp),
                tint = PrimaryRed
            )
        }

        if (isGuestMode) {
            // Modo invitado
            Text(
                text = "Modo Invitado",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryRed
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Estás usando la aplicación en modo de acceso limitado. Para disfrutar de todas las funciones, crea una cuenta.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary
                ),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Estadísticas básicas
            ProfileStatItem(
                icon = Icons.Default.Explore,
                title = "Contenidos vistos",
                value = "12"
            )

            ProfileStatItem(
                icon = Icons.Default.Bookmark,
                title = "Guardados",
                value = "5"
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botón para crear cuenta
            Button(
                onClick = onNavigateToRegister,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryRed,
                    contentColor = OnPrimaryColor
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "CREAR CUENTA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // Botón para continuar como invitado
            OutlinedButton(
                onClick = {
                    // Permanecer como invitado
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(top = 12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PrimaryRed
                ),
                border = BorderStroke(1.dp, PrimaryRed)
            ) {
                Text(
                    text = "CONTINUAR COMO INVITADO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        } else {
            // Usuario registrado
            Text(
                text = "Mi Perfil",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryRed
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Información del usuario
            currentUser?.let { user ->
                ProfileInfoItem(
                    icon = Icons.Default.Email,
                    title = "Email",
                    value = user.email
                )

                ProfileInfoItem(
                    icon = Icons.Default.Person,
                    title = "Nombre",
                    value = "${user.nombres} ${user.apellidos}"
                )

                ProfileInfoItem(
                    icon = Icons.Default.Phone,
                    title = "Celular",
                    value = user.celular
                )

                ProfileInfoItem(
                    icon = Icons.Default.Person,
                    title = "Edad",
                    value = "${user.edad} años"
                )

                ProfileInfoItem(
                    icon = Icons.Default.Person,
                    title = "Sexo",
                    value = user.sexo
                )
            }

            // Estadísticas del usuario
            ProfileStatItem(
                icon = Icons.Default.Explore,
                title = "Contenidos completados",
                value = "24"
            )

            ProfileStatItem(
                icon = Icons.Default.Bookmark,
                title = "Guardados",
                value = "12"
            )

            ProfileStatItem(
                icon = Icons.Default.Star,
                title = "Logros",
                value = "8"
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botones de acción
            Button(
                onClick = onEditProfile,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryLightRed,
                    contentColor = OnPrimaryColor
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "EDITAR PERFIL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(top = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryRed,
                    contentColor = OnPrimaryColor
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "CERRAR SESIÓN",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun ProfileInfoItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = PrimaryRed,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = OnBackgroundColor,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }

    Divider(
        modifier = Modifier.padding(vertical = 8.dp),
        color = OutlineColor,
        thickness = 0.5.dp
    )
}

@Composable
fun ProfileStatItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = PrimaryRed,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary
                    )
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = PrimaryRed,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun AuthenticationFlow(
    navController: NavController?,
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    startWithRegister: Boolean = false
) {
    var showRegister by remember { mutableStateOf(startWithRegister) }
    val registerSuccess by viewModel.registerSuccess.collectAsState()

    LaunchedEffect(registerSuccess) {
        if (registerSuccess) {
            showRegister = false
            viewModel.clearRegisterSuccess()
        }
    }

    if (showRegister) {
        RegisterScreen(
            onRegisterSuccess = {
                // Ya manejado por LaunchedEffect
            },
            onBackToLogin = {
                showRegister = false
                viewModel.clearErrors()
            }
        )
    } else {
        LoginScreen(
            navController = navController,
            onLoginSuccess = {
                // Login exitoso, se mostrará el perfil automáticamente
            },
            onNavigateToRegister = {
                showRegister = true
                viewModel.clearErrors()
            },
            onContinueAsGuest = {
                onNavigateToLogin()
            }
        )
    }
}