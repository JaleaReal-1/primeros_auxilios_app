package com.example.firstaid.guide.ui


import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.firstaid.guide.ui.screens.AprenderScreen

// Definir las pantallas disponibles
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Aprender : Screen("aprender", "Aprender", Icons.Default.Info)
    object Emergencia : Screen("emergencia", "Emergencia", Icons.Default.Warning)
    object Perfil : Screen("perfil", "Perfil", Icons.Default.Person)
    object Configuracion : Screen("configuracion", "Configuración", Icons.Default.Settings)
}

// Barra inferior
@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        Screen.Aprender,
        Screen.Emergencia,
        Screen.Perfil,
        Screen.Configuracion

    )

    NavigationBar {
        val navBackStackEntry = navController.currentBackStackEntryAsState().value
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                onClick = { navController.navigate(screen.route) }
            )
        }
    }
}
