package com.example.firstaid.guide.ui.screens

import android.app.Application
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.firstaid.guide.R
import com.example.firstaid.guide.ui.auth.AuthViewModel
import com.example.firstaid.guide.ui.auth.AuthViewModelFactory
import com.example.firstaid.guide.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.view.MotionEvent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Error
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
fun LoginScreen(
    navController: NavController? = null,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onContinueAsGuest: () -> Unit,
    viewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(LocalContext.current.applicationContext as Application)
    )
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val loginError by viewModel.loginError.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }

    var showLoginSuccess by remember { mutableStateOf(false) }
    val successScale by animateFloatAsState(
        targetValue = if (showLoginSuccess) 1.2f else 1f,
        animationSpec = tween(durationMillis = 500),
        label = ""
    )

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            showLoginSuccess = true
            delay(800)
            onLoginSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PrimaryRed.copy(alpha = 0.1f),
                        BackgroundColor
                    ),
                    startY = 0f,
                    endY = 800f
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icono de emergencia con efecto futurista
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .padding(bottom = 32.dp)
                    .graphicsLayer {
                        scaleX = successScale
                        scaleY = successScale
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(PrimaryLightRed, PrimaryDarkRed),
                            center = androidx.compose.ui.geometry.Offset(0.5f, 0.5f),
                            radius = 300f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_background),
                    contentDescription = "Emergency Icon",
                    modifier = Modifier.size(80.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
                )
            }

            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    color = PrimaryRed,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OnSurfaceColor.copy(alpha = 0.7f)
                ),
                modifier = Modifier.padding(bottom = 40.dp)
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(24.dp),
                color = SurfaceColor.copy(alpha = 0.95f),
                tonalElevation = 12.dp,
                shadowElevation = 20.dp,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    var emailFocused by remember { mutableStateOf(false) }
                    val emailElevation by animateDpAsState(
                        targetValue = if (emailFocused) 10.dp else 0.dp,
                        animationSpec = tween(durationMillis = 200),
                        label = ""
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .graphicsLayer {
                                shadowElevation = emailElevation.toPx()
                            }
                            .onFocusEvent { state ->
                                emailFocused = state.isFocused
                            },
                        label = {
                            Text(
                                stringResource(R.string.email_label),
                                color = OnSurfaceColor.copy(alpha = 0.7f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = "Email",
                                tint = if (emailFocused) PrimaryRed
                                else OnSurfaceColor.copy(alpha = 0.5f)
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = SurfaceColor,
                            unfocusedContainerColor = SurfaceColor,
                            focusedIndicatorColor = PrimaryRed,
                            unfocusedIndicatorColor = OnSurfaceColor.copy(alpha = 0.3f),
                            focusedTextColor = OnSurfaceColor,
                            unfocusedTextColor = OnSurfaceColor,
                            cursorColor = PrimaryRed,
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )

                    var passwordFocused by remember { mutableStateOf(false) }
                    val passwordElevation by animateDpAsState(
                        targetValue = if (passwordFocused) 10.dp else 0.dp,
                        animationSpec = tween(durationMillis = 200),
                        label = ""
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                            .graphicsLayer {
                                shadowElevation = passwordElevation.toPx()
                            }
                            .onFocusEvent { state ->
                                passwordFocused = state.isFocused
                            }
                            .bringIntoViewRequester(bringIntoViewRequester),
                        label = {
                            Text(
                                stringResource(R.string.password_label),
                                color = OnSurfaceColor.copy(alpha = 0.7f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Password",
                                tint = if (passwordFocused) PrimaryRed
                                else OnSurfaceColor.copy(alpha = 0.5f)
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible }
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility
                                    else Icons.Default.VisibilityOff,
                                    contentDescription = if (passwordVisible) "Hide password"
                                    else "Show password",
                                    tint = OnSurfaceColor.copy(alpha = 0.5f)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                                if (email.isNotEmpty() && password.isNotEmpty()) {
                                    viewModel.login(email, password)
                                }
                            }
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = SurfaceColor,
                            unfocusedContainerColor = SurfaceColor,
                            focusedIndicatorColor = PrimaryRed,
                            unfocusedIndicatorColor = OnSurfaceColor.copy(alpha = 0.3f),
                            focusedTextColor = OnSurfaceColor,
                            unfocusedTextColor = OnSurfaceColor,
                            cursorColor = PrimaryRed,
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )

                    if (!loginError.isNullOrEmpty()) {
                        Surface(
                            color = ErrorColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = "Error",
                                    tint = ErrorColor,
                                    modifier = Modifier.size(20.dp).padding(end = 8.dp)
                                )
                                Text(
                                    text = loginError!!,
                                    color = ErrorColor,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }

                    var loginButtonPressed by remember { mutableStateOf(false) }
                    val loginButtonScale by animateFloatAsState(
                        targetValue = if (loginButtonPressed) 0.95f else 1f,
                        animationSpec = tween(durationMillis = 150),
                        label = ""
                    )

                    Button(
                        onClick = {
                            keyboardController?.hide()
                            if (email.isNotEmpty() && password.isNotEmpty()) {
                                viewModel.login(email, password)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(loginButtonScale)
                            .height(56.dp)
                            .pointerInteropFilter {
                                when (it.action) {
                                    MotionEvent.ACTION_DOWN -> {
                                        loginButtonPressed = true
                                    }
                                    MotionEvent.ACTION_UP,
                                    MotionEvent.ACTION_CANCEL -> {
                                        loginButtonPressed = false
                                    }
                                }
                                false
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryRed,
                            contentColor = OnPrimaryColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 8.dp,
                            pressedElevation = 4.dp
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.login_button),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    // Botón para continuar sin cuenta
                    Spacer(modifier = Modifier.height(16.dp))

                    var guestButtonPressed by remember { mutableStateOf(false) }
                    val guestButtonScale by animateFloatAsState(
                        targetValue = if (guestButtonPressed) 0.95f else 1f,
                        animationSpec = tween(durationMillis = 150),
                        label = ""
                    )

                    OutlinedButton(
                        onClick = onContinueAsGuest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(guestButtonScale)
                            .height(56.dp)
                            .pointerInteropFilter {
                                when (it.action) {
                                    MotionEvent.ACTION_DOWN -> {
                                        guestButtonPressed = true
                                    }
                                    MotionEvent.ACTION_UP,
                                    MotionEvent.ACTION_CANCEL -> {
                                        guestButtonPressed = false
                                    }
                                }
                                false
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = PrimaryRed
                        ),
                        border = BorderStroke(1.dp, PrimaryRed)
                    ) {
                        Text(
                            text = stringResource(R.string.guest_button),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.first_time),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = OnSurfaceColor.copy(alpha = 0.7f)
                    )
                )
                TextButton(
                    onClick = onNavigateToRegister,
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Text(
                        stringResource(R.string.activate_account),
                        fontWeight = FontWeight.Bold,
                        color = PrimaryRed
                    )
                }
            }
        }
    }
}