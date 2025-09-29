package com.example.firstaid.guide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.firstaid.guide.data.DatabaseSeeder
import com.example.firstaid.guide.data.FirstAidDatabase
import com.example.firstaid.guide.data.repository.ContactRepository
import com.example.firstaid.guide.data.repository.EmergencyContactRepository
import com.example.firstaid.guide.ui.BottomNavigationBar
import com.example.firstaid.guide.ui.ContactViewModel
import com.example.firstaid.guide.ui.emergencia.EmergencyScreen
import com.example.firstaid.guide.ui.auth.AuthViewModel
import com.example.firstaid.guide.ui.auth.AuthViewModelFactory
import com.example.firstaid.guide.ui.auth.ViewModelFactory
import com.example.firstaid.guide.ui.emergency.EmergencyContactFormScreen
import com.example.firstaid.guide.ui.emergency.EmergencyContactListScreen
import com.example.firstaid.guide.ui.emergency.EmergencyContactViewModel
import com.example.firstaid.guide.ui.screens.*
import com.example.firstaid.guide.ui.theme.FirstAidTheme
import com.example.firstaid.guide.data.settings.AppSettings
import com.example.firstaid.guide.data.settings.LocaleUtils
import kotlinx.coroutines.runBlocking
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = FirstAidDatabase.getDatabase(applicationContext)

        // Sembrar datos si no existen
        runBlocking {
            DatabaseSeeder.seed(db)
        }

        val authViewModelFactory = AuthViewModelFactory(application)

        setContent {
            // Apply locale from settings
            val appSettings = remember { AppSettings.getInstance(application) }
            val language by appSettings.languageFlow.collectAsState(initial = "system")
            val localizedContext = remember(language) { LocaleUtils.applyLocale(this, language) }

            val navController = rememberNavController()
            var isUserLoggedIn by remember { mutableStateOf(false) }
            var isGuestMode by remember { mutableStateOf(false) }

            // Settings
            val isDarkTheme by appSettings.isDarkThemeFlow.collectAsState(initial = false)

            val contactRepository = remember { ContactRepository(db.contactDao()) }
            val contactViewModelFactory = remember { ViewModelFactory(contactRepository) }

            val emergencyContactRepository = remember { EmergencyContactRepository(db.emergencyContactDao()) }
            val emergencyContactViewModel = remember {
                EmergencyContactViewModel(application, emergencyContactRepository)
            }

            FirstAidTheme(darkTheme = isDarkTheme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                if (isUserLoggedIn || isGuestMode) {
                    Scaffold(
                    bottomBar = { BottomNavigationBar(navController) }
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
                        composable("emergencia") {
                            val viewModel: ContactViewModel = viewModel(factory = contactViewModelFactory)
                            EmergencyScreen(navController, viewModel, db.contentDao())
                        }
                        composable("perfil") {
                            val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)
                            PerfilScreen(navController, authViewModel, isGuestMode) {
                                isUserLoggedIn = false
                                isGuestMode = false
                                navController.navigate("login") {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                }
                            }
                        }
                        composable("configuracion") { ConfiguracionScreen() }

                        // Contenidos
                        composable("contents/{categoryId}/{categoryName}") { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getString("categoryId")?.toIntOrNull() ?: 0
                            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: "Contenidos"
                            ContentScreen(
                                navController = navController,
                                categoryId = categoryId,
                                categoryName = categoryName,
                                contentDao = db.contentDao()
                            )
                        }

                        // Pantalla de pasos futurista 🚀
                        composable(
                            "steps/{contentId}",
                            arguments = listOf(navArgument("contentId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val contentId = backStackEntry.arguments?.getInt("contentId") ?: 0
                            StepsScreen(
                                navController = navController,
                                contentId = contentId,
                                contentDao = db.contentDao()
                            )
                        }

                        // CRUD Contactos normales
                        composable("contactList") {
                            val viewModel: ContactViewModel = viewModel(factory = contactViewModelFactory)
                            ContactListScreen(navController, viewModel)
                        }
                        composable("contactForm") {
                            val viewModel: ContactViewModel = viewModel(factory = contactViewModelFactory)
                            ContactFormScreen(navController, viewModel, null)
                        }
                        composable(
                            "contactForm/{contactId}",
                            arguments = listOf(navArgument("contactId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val contactId = backStackEntry.arguments?.getInt("contactId")
                            val viewModel: ContactViewModel = viewModel(factory = contactViewModelFactory)
                            ContactFormScreen(navController, viewModel, contactId)
                        }

                        // CRUD Contactos de Emergencia
                        composable("emergencyContacts") {
                            EmergencyContactListScreen(navController, emergencyContactViewModel)
                        }
                        composable("emergencyContactForm") {
                            EmergencyContactFormScreen(navController, emergencyContactViewModel)
                        }
                    }
                }
                } else {
                    val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)
                    LoginScreen(
                        onLoginSuccess = { isUserLoggedIn = true },
                        onNavigateToRegister = { /* pendiente */ },
                        onContinueAsGuest = { isGuestMode = true },
                        viewModel = authViewModel
                    )
                }
                }
            }
        }
    }
}
