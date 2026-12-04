package com.qrcode.studio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme

private val LightColors = lightColorScheme(
    primary = Purple80,
    onPrimary = Color.White,
    secondary = Pink80,
    tertiary = PurpleGrey80,
    background = SurfaceLight,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    onBackground = TextPrimary,
    error = ErrorColor,
    primaryContainer = AccentColor,
    surfaceVariant = Color(0xFFF0F0F5),
    outline = Color(0xFFE0E0E0)
)

private val DarkColors = darkColorScheme(
    primary = Purple80,
    onPrimary = PrimaryDark,
    secondary = Pink80,
    tertiary = PurpleGrey80,
    background = Color(0xFF1a1a2e),
    surface = Color(0xFF16213e),
    onSurface = Color(0xFFE0E0E0),
    onBackground = Color(0xFFE0E0E0),
    error = ErrorColor,
    primaryContainer = AccentColor,
    surfaceVariant = Color(0xFF16213e),
    outline = Color(0xFF3a3a4e)
)

@Composable
fun AppColorScheme(darkTheme: Boolean = isSystemInDarkTheme()): ColorScheme {
    if (darkTheme) DarkColors else LightColors
}
