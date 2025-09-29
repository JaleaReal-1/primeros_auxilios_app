package com.example.firstaid.guide.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyAssessmentScreen(navController: NavController) {
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var answers by remember { mutableStateOf(List(5) { "" }) }
    var showResult by remember { mutableStateOf(false) }

    val questions = listOf(
        "¿La persona está consciente y respirando normalmente?",
        "¿Hay sangrado abundante o visible?",
        "¿La persona tiene dolor intenso en el pecho?",
        "¿Hay señales de fractura o huesos rotos?",
        "¿La persona tiene dificultad para hablar o moverse?"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Evaluación de Emergencia") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (showResult) {
                            showResult = false
                            currentQuestionIndex = 0
                            answers = List(5) { "" }
                        } else if (currentQuestionIndex > 0) {
                            currentQuestionIndex--
                        } else {
                            navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (showResult) {
            AssessmentResult(
                answers = answers,
                onRestart = {
                    currentQuestionIndex = 0
                    answers = List(5) { "" }
                    showResult = false
                },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            QuestionScreen(
                question = questions[currentQuestionIndex],
                questionNumber = currentQuestionIndex + 1,
                totalQuestions = questions.size,
                answer = answers[currentQuestionIndex],
                onAnswerSelected = { answer ->
                    answers = answers.toMutableList().apply {
                        set(currentQuestionIndex, answer)
                    }
                    if (currentQuestionIndex < questions.size - 1) {
                        currentQuestionIndex++
                    } else {
                        showResult = true
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun QuestionScreen(
    question: String,
    questionNumber: Int,
    totalQuestions: Int,
    answer: String,
    onAnswerSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Progress indicator
        Text(
            text = "Pregunta $questionNumber de $totalQuestions",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = questionNumber.toFloat() / totalQuestions.toFloat(),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = Color(0xFFF44336)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Question
        Text(
            text = question,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Answer options
        val options = listOf("Sí", "No", "No estoy seguro")

        options.forEach { option ->
            val isSelected = answer == option
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Color(0xFFF44336) else MaterialTheme.colorScheme.surface
                ),
                onClick = { onAnswerSelected(option) }
            ) {
                Text(
                    text = option,
                    modifier = Modifier.padding(16.dp),
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun AssessmentResult(
    answers: List<String>,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val diagnosis = remember(answers) { calculateDiagnosis(answers) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Diagnóstico de Emergencia",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFD32F2F)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = diagnosis.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = diagnosis.description,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Acciones recomendadas:",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )

                Spacer(modifier = Modifier.height(8.dp))

                diagnosis.actions.forEach { action ->
                    Text(
                        text = "• $action",
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRestart,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
        ) {
            Text("Realizar nueva evaluación")
        }
    }
}

data class DiagnosisResult(
    val title: String,
    val description: String,
    val actions: List<String>
)

fun calculateDiagnosis(answers: List<String>): DiagnosisResult {
    val yesCount = answers.count { it == "Sí" }
    val noCount = answers.count { it == "No" }
    val unsureCount = answers.count { it == "No estoy seguro" }

    return when {
        yesCount >= 4 -> DiagnosisResult(
            title = "EMERGENCIA GRAVE",
            description = "La situación requiere atención médica inmediata. Los síntomas indican una posible emergencia médica grave.",
            actions = listOf(
                "Llama al 116 inmediatamente",
                "No muevas a la persona innecesariamente",
                "Mantén a la persona caliente y tranquila",
                "Prepárate para proporcionar RCP si es necesario",
                "Ten a mano los documentos médicos importantes"
            )
        )
        yesCount >= 2 -> DiagnosisResult(
            title = "EMERGENCIA MODERADA",
            description = "La situación requiere evaluación médica pronto. Algunos síntomas son preocupantes pero no críticos.",
            actions = listOf(
                "Contacta con un médico dentro de las próximas 2 horas",
                "Monitorea los signos vitales constantemente",
                "No administres medicamentos sin consultar",
                "Mantén a la persona en una posición cómoda",
                "Prepárate para ir a urgencias si empeora"
            )
        )
        unsureCount >= 3 -> DiagnosisResult(
            title = "CONSULTA MÉDICA RECOMENDADA",
            description = "La incertidumbre en los síntomas sugiere que se necesita evaluación profesional.",
            actions = listOf(
                "Contacta con tu médico para consulta",
                "Describe todos los síntomas con detalle",
                "Monitorea cualquier cambio en la condición",
                "Ten a mano el historial médico de la persona",
                "Considera telemedicina para evaluación rápida"
            )
        )
        else -> DiagnosisResult(
            title = "SITUACIÓN ESTABLE",
            description = "Los síntomas no indican una emergencia inmediata, pero mantén la observación.",
            actions = listOf(
                "Continúa monitoreando la situación",
                "Mantén hidratación adecuada",
                "Descansa y evita esfuerzos físicos",
                "Contacta con médico si aparecen nuevos síntomas",
                "Ten números de emergencia a la mano"
            )
        )
    }
}