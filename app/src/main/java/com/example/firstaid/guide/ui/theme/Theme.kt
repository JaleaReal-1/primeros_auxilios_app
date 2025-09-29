package com.example.firstaid.guide.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.firstaid.guide.ui.theme.AppShapes
import com.example.firstaid.guide.ui.theme.AppTypography
import com.example.firstaid.guide.ui.theme.BackgroundColor
import com.example.firstaid.guide.ui.theme.EmergencyRed
import com.example.firstaid.guide.ui.theme.ErrorColor
import com.example.firstaid.guide.ui.theme.OnBackgroundColor
import com.example.firstaid.guide.ui.theme.OnPrimaryColor
import com.example.firstaid.guide.ui.theme.OnSecondaryColor
import com.example.firstaid.guide.ui.theme.OnSurfaceColor
import com.example.firstaid.guide.ui.theme.PrimaryDarkRed
import com.example.firstaid.guide.ui.theme.PrimaryLightRed
import com.example.firstaid.guide.ui.theme.PrimaryRed
import com.example.firstaid.guide.ui.theme.SecondaryDarkRed
import com.example.firstaid.guide.ui.theme.SecondaryLightRed
import com.example.firstaid.guide.ui.theme.SecondaryRed
import com.example.firstaid.guide.ui.theme.SurfaceColor

private val LightColorScheme = lightColorScheme(
    primary = PrimaryRed,
    primaryContainer = PrimaryDarkRed,
    secondary = SecondaryRed,
    secondaryContainer = SecondaryDarkRed,
    background = BackgroundColor,
    surface = SurfaceColor,
    error = ErrorColor,
    onPrimary = OnPrimaryColor,
    onSecondary = OnSecondaryColor,
    onBackground = OnBackgroundColor,
    onSurface = OnSurfaceColor,
    tertiary = EmergencyRed
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryLightRed,
    primaryContainer = PrimaryRed,
    secondary = SecondaryLightRed,
    secondaryContainer = SecondaryRed,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    error = Color(0xFFCF6679),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun FirstAidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}