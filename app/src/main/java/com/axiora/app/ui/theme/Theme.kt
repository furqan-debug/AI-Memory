package com.axiora.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Premium Executive Dark palette (Jarvis aesthetic)
val PrimaryVibrant = Color(0xFF8B5CF6) // Vivid Purple
val SecondaryCyan = Color(0xFF06B6D4) // Electric Cyan
val BackgroundDeep = Color(0xFF09090E) // Almost Black Indigo
val SurfaceDeep = Color(0xFF14141F) // Deep Blueish Gray
val SurfaceGlass = Color(0xFF1E1E2E) // Lighter for cards
val OnSurfaceLight = Color(0xFFF1F5F9) // Off-white
val ErrorRed = Color(0xFFEF4444) // Soft Red

private val DarkColors = darkColorScheme(
    primary = PrimaryVibrant,
    secondary = SecondaryCyan,
    background = BackgroundDeep,
    surface = SurfaceDeep,
    surfaceVariant = SurfaceGlass,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = OnSurfaceLight,
    onSurface = OnSurfaceLight,
    error = ErrorRed,
    onError = Color.White
)

private val LightColors = lightColorScheme(
    primary = PrimaryVibrant,
    secondary = SecondaryCyan
)

private val AxioraTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.5.sp
    )
)

@Composable
fun AxioraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AxioraTypography,
        content = content
    )
}
