package com.example.firstaid.guide.ui.emergencia

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.firstaid.guide.ui.ContactViewModel
import com.example.firstaid.guide.ui.EmergencyAssessmentScreen
import com.example.firstaid.guide.ui.EmergencyMainScreen
import com.example.firstaid.guide.ui.screens.ContactFormScreen
import com.example.firstaid.guide.ui.screens.ContactListScreen
import com.example.firstaid.guide.data.ContentDao

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(navController: NavController, contactViewModel: ContactViewModel, contentDao: ContentDao? = null) {
    val emergencyNavController = rememberNavController()

    Scaffold(
        topBar = {},
    ) { innerPadding ->
        NavHost(
            navController = emergencyNavController,
            startDestination = "emergencyMain",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("emergencyMain") {
                EmergencyMainScreen(emergencyNavController, contentDao)
            }

            composable("contactList") {
                ContactListScreen(emergencyNavController, contactViewModel)
            }

            composable("emergencyAssessment") {
                EmergencyAssessmentScreen(emergencyNavController)
            }
            // Ver pasos de guía rápida
            composable(
                route = "steps/{contentId}",
                arguments = listOf(navArgument("contentId") { type = NavType.IntType })
            ) { backStackEntry ->
                val contentId = backStackEntry.arguments?.getInt("contentId") ?: 0
                // reusar la ruta global existente redirigiendo en el nav principal
                navController.navigate("steps/$contentId")
            }

            composable("contactForm") {
                ContactFormScreen(emergencyNavController, contactViewModel, null)
            }

            composable(
                route = "contactForm/{contactId}",
                arguments = listOf(navArgument("contactId") { type = NavType.IntType })
            ) { backStackEntry ->
                val contactId = backStackEntry.arguments?.getInt("contactId")
                ContactFormScreen(emergencyNavController, contactViewModel, contactId)
            }
        }
    }
}


