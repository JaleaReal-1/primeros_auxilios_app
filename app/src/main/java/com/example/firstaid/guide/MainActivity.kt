package com.example.firstaid.guide


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.firstaid.guide.data.DatabaseSeeder
import com.example.firstaid.guide.data.FirstAidDatabase
import com.example.firstaid.guide.ui.BottomNavigationBar
import com.example.firstaid.guide.ui.screens.ConfiguracionScreen
import com.example.firstaid.guide.ui.screens.ContentScreen
import com.example.firstaid.guide.ui.screens.EmergenciaScreen
import com.example.firstaid.guide.ui.screens.PerfilScreen

import com.firstaid.guide.ui.screens.*
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar la base de datos
        val db = Room.databaseBuilder(
            applicationContext,
            FirstAidDatabase::class.java,
            "firstaid.db"
        ).build()

        runBlocking {
            DatabaseSeeder.seed(db)
        }

        setContent {
            val navController = rememberNavController()

            Scaffold(
                bottomBar = {
                    BottomNavigationBar(navController)

                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = "aprender",
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable("aprender") {
                        AprenderScreen(db.categoryDao()) { categoryId, categoryName ->
                            navController.navigate("contents/$categoryId/$categoryName")
                        }
                    }
                    composable("emergencia") { EmergenciaScreen() }
                    composable("perfil") { PerfilScreen() }
                    composable("configuracion") { ConfiguracionScreen() }

                    // Nueva ruta para contenidos
                    composable("contents/{categoryId}/{categoryName}") { backStackEntry ->
                        val categoryId = backStackEntry.arguments?.getString("categoryId")?.toIntOrNull() ?: 0
                        val categoryName = backStackEntry.arguments?.getString("categoryName") ?: "Contenidos"
                        ContentScreen(
                            categoryId = categoryId,
                            categoryName = categoryName,
                            contentDao = db.contentDao(),
                            onBack = { navController.popBackStack() }
                        )
                    }


                }

            }
        }
    }
}
