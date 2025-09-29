package com.example.firstaid.guide.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.firstaid.guide.data.ContentDao
import com.example.firstaid.guide.data.ContentEntity
import com.example.firstaid.guide.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Modelo simple para renderizar pasos
data class VisualStep(
    val index: Int,
    val title: String,
    val description: String,
    val imageUrl: String? = null
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun StepsScreen(
    navController: NavController,
    contentId: Int,
    contentDao: ContentDao
) {
    var content by remember { mutableStateOf<ContentEntity?>(null) }
    var isSpeaking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val tts = rememberTextToSpeech()

    // Cargar content desde DB
    LaunchedEffect(contentId) {
        content = contentDao.getById(contentId)
    }

    val stepsParsed = remember(content) {
        content?.let { parseContentStepsToVisualSteps(it) } ?: emptyList()
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { stepsParsed.size.coerceAtLeast(1) }
    )
    val totalSteps = stepsParsed.size
    val scopePager = rememberCoroutineScope()

    // 🔊 Lectura automática al cambiar de página
    LaunchedEffect(pagerState.currentPage) {
        val step = stepsParsed.getOrNull(pagerState.currentPage)
        step?.let {
            val text = "Paso ${it.index}: ${it.description}"
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
            isSpeaking = true
        }
    }

    // Detener TTS al salir
    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            isSpeaking = false
        }
    }

    // Fondo animado con partículas
    AnimatedBackground()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            AnimatedTopBar(
                title = content?.title ?: "Cargando...",
                onBackClick = { navController.popBackStack() },
                currentStep = pagerState.currentPage + 1,
                totalSteps = totalSteps
            )
        },
        bottomBar = {
            NavigationControls(
                currentPage = pagerState.currentPage,
                totalSteps = totalSteps,
                onPrevious = {
                    scopePager.launch {
                        val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                        pagerState.animateScrollToPage(prev)
                    }
                },
                onNext = {
                    scopePager.launch {
                        val next = (pagerState.currentPage + 1).coerceAtMost(totalSteps - 1)
                        pagerState.animateScrollToPage(next)
                    }
                },
                onFinish = { navController.popBackStack() },
                onSpeechToggle = {
                    if (isSpeaking) {
                        tts?.stop()
                    } else {
                        val step = stepsParsed.getOrNull(pagerState.currentPage)
                        step?.let {
                            val text = "Paso ${it.index}: ${it.description}"
                            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
                        }
                    }
                    isSpeaking = !isSpeaking
                },
                isSpeaking = isSpeaking
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            // Indicador de progreso futurista
            HolographicProgressIndicator(
                currentStep = pagerState.currentPage + 1,
                totalSteps = totalSteps,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            )

            // Pager con pasos
            HorizontalPager(
                beyondViewportPageCount = stepsParsed.size.coerceAtLeast(1),
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) { page ->
                val step = stepsParsed.getOrNull(page)
                if (step == null) {
                    HolographicCard(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cargando pasos...", color = OnPrimaryColor)
                        }
                    }
                } else {
                    val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    StepCardFuturistic(
                        step = step,
                        pageOffset = pageOffset
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AnimatedTopBar(
    title: String,
    onBackClick: () -> Unit,
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "topBarAnimation")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAnimation"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(bottomEnd = 20.dp, bottomStart = 20.dp)),
        color = PrimaryDarkRed.copy(alpha = 0.9f),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .drawWithCache {
                    onDrawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    EmergencyRed.copy(alpha = glowAlpha),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = EmergencyRed.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = OnPrimaryColor
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = OnPrimaryColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1
                )
                Text(
                    text = "Paso $currentStep de $totalSteps",
                    color = OnPrimaryColor.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.size(48.dp)) // Balance para centrado
        }
    }
}

@Composable
fun HolographicProgressIndicator(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    val progress = if (totalSteps > 0) currentStep.toFloat() / totalSteps else 0f
    val infiniteTransition = rememberInfiniteTransition(label = "progressAnimation")

    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing)
        ),
        label = "shimmerAnimation"
    )

    Column(modifier = modifier) {
        // Texto de progreso
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Progreso",
                color = OnPrimaryColor.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                color = OnPrimaryColor,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Barra de progreso
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SecondaryDarkRed.copy(alpha = 0.6f))
        ) {
            // Progreso de fondo
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(EmergencyRed, AlertRed)
                        )
                    )
            )

            // Efecto de brillo
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = shimmerOffset * size.width
                    }
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.4f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun StepCardFuturistic(step: VisualStep, pageOffset: Float) {
    val cardRotation by animateFloatAsState(
        targetValue = pageOffset * 5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cardRotation"
    )

    val cardAlpha by animateFloatAsState(
        targetValue = 1f - abs(pageOffset) * 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cardAlpha"
    )

    HolographicCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .heightIn(min = 400.dp)
            .graphicsLayer {
                rotationY = cardRotation
                alpha = cardAlpha
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Badge del paso
            Box(
                modifier = Modifier
                    .background(
                        color = EmergencyRed,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "PASO ${step.index}",
                    color = OnPrimaryColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp
                )
            }

            if (!step.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = step.imageUrl,
                    contentDescription = step.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .height(200.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .shadow(8.dp, RoundedCornerShape(16.dp))
                )
            }

            Text(
                text = step.title,
                style = MaterialTheme.typography.headlineSmall,
                color = OnPrimaryColor,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun HolographicCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cardGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Card(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(24.dp),
                clip = false
            )
            .drawWithCache {
                onDrawWithContent {
                    drawContent()
                    // Efecto de borde luminoso
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                EmergencyRed.copy(alpha = glowAlpha),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.maxDimension
                        )
                    )
                }
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = SecondaryRed.copy(alpha = 0.9f)
        )
    ) {
        content()
    }
}

@Composable
fun NavigationControls(
    currentPage: Int,
    totalSteps: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onSpeechToggle: () -> Unit,
    isSpeaking: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "buttonPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        color = PrimaryDarkRed.copy(alpha = 0.9f),
        tonalElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón de voz
            IconButton(
                onClick = onSpeechToggle,
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = if (isSpeaking) AlertRed else EmergencyRed,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .graphicsLayer {
                        scaleX = if (isSpeaking) pulseScale else 1f
                        scaleY = if (isSpeaking) pulseScale else 1f
                    }
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = if (isSpeaking) "Detener voz" else "Reproducir voz",
                    tint = OnPrimaryColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Botón anterior
            FilledTonalButton(
                onClick = onPrevious,
                enabled = currentPage > 0,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SecondaryDarkRed
                ),
                modifier = Modifier.width(120.dp)
            ) {
                Text("Anterior")
            }

            // Botón siguiente/finalizar
            Button(
                onClick = if (currentPage < totalSteps - 1) onNext else onFinish,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentPage < totalSteps - 1) EmergencyRed else SuccessColor
                ),
                modifier = Modifier
                    .width(120.dp)
                    .graphicsLayer {
                        scaleX = if (currentPage == totalSteps - 1) pulseScale else 1f
                        scaleY = if (currentPage == totalSteps - 1) pulseScale else 1f
                    }
            ) {
                Text(
                    text = if (currentPage < totalSteps - 1) "Siguiente" else "Finalizar 🚑"
                )
            }
        }
    }
}

@Composable
fun AnimatedBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "background")

    val floatAnim1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing)
        ),
        label = "float1"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(PrimaryDarkRed, SecondaryDarkRed),
                    center = Offset.Unspecified,
                    radius = 800f
                )
            )
            .drawWithCache {
                onDrawWithContent {
                    drawContent()
                    // Efecto de partículas flotantes
                    repeat(5) { i ->
                        val alpha = 0.05f + i * 0.02f
                        val size = 100f + i * 50f
                        val angle = floatAnim1 + i * 72f
                        drawCircle(
                            color = EmergencyRed.copy(alpha = alpha),
                            radius = size,
                            center = center + Offset(
                                x = cos(Math.toRadians(angle.toDouble())).toFloat() * 200f,
                                y = sin(Math.toRadians(angle.toDouble())).toFloat() * 200f
                            )
                        )
                    }
                }
            }
    )
}

// Mapea pasos desde ContentEntity y asigna imágenes
fun parseContentStepsToVisualSteps(content: ContentEntity): List<VisualStep> {
    val raw = content.steps.ifBlank { "" }
    val lines = raw.split("\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    return lines.mapIndexed { index, text ->
        val withoutNumber = text.replace(Regex("^\\d+\\.\\s*"), "")
        val parts = withoutNumber.split(":", limit = 2)
        val title = parts.getOrNull(0)?.take(40) ?: "Paso ${index + 1}"
        val desc = if (parts.size > 1) parts[1].trim() else withoutNumber

        VisualStep(
            index = index + 1,
            title = title,
            description = desc,
            imageUrl = content.imageUrl
        )
    }
}