package com.qrcode.studio.model

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val PrimaryDark = Color(0xFF1a1a2e)
val SurfaceLight = Color(0xFFFFFFFF)
val BackgroundGradient1 = Color(0xFF6366f1)
val BackgroundGradient2 = Color(0xFFec4899)
val BackgroundGradient3 = Color(0xFF14b8a6)
val AccentColor = Color(0xFF6366f1)
val TextPrimary = Color(0xFF1a1a2e)
val TextSecondary = Color(0xFF6b7280)
val SuccessColor = Color(0xFF10b981)
val ErrorColor = Color(0xFFef4444)
val WarningColor = Color(0xFFF59E0B)

// Light theme colors
val LightBackground = Color(0xFFF8F9FA)
val LightSurface = Color(0xFFFFFFFF)
val LightText = Color(0xFF1A1A2E)
val LightTextSecondary = Color(0xFF6B7280)
val LightDivider = Color(0xFFE5E7EB)

// Preset color palettes
val PresetPalettes = listOf(
    PresetPalette("Midnight", "#1a1a2e", "#ffffff"),
    PresetPalette("Sunset", "#ff6b6b", "#fff5f5"),
    PresetPalette("Ocean", "#4ecdc4", "#f0fffe"),
    PresetPalette("Purple", "#6c5ce7", "#f8f7ff"),
    PresetPalette("Gold", "#fdcb6e", "#fffff0"),
    PresetPalette("Mint", "#00b894", "#f0fff4"),
    PresetPalette("Rose", "#e84393", "#fff5fb"),
    PresetPalette("Sky", "#0984e3", "#f0f8ff")
)

data class PresetPalette(
    val name: String,
    val fgHex: String,
    val bgHex: String
) {
    val fgColor get() = android.graphics.Color.parseColor(fgHex)
    val bgColor get() = android.graphics.Color.parseColor(bgHex)
}
