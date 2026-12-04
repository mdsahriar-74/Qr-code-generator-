package com.qrcode.studio.ui.theme

import androidx.compose.ui.graphics.Color

// Brand palette
val BrandIndigo = Color(0xFF6366F1)
val BrandIndigoDark = Color(0xFF4F46E5)
val BrandPink = Color(0xFFEC4899)
val BrandTeal = Color(0xFF14B8A6)
val BrandDark = Color(0xFF1A1A2E)

val Ink = Color(0xFF111827)
val Muted = Color(0xFF6B7280)
val AppBackgroundLight = Color(0xFFF5F6FA)
val SurfaceVariantLight = Color(0xFFF0F1F6)
val OutlineLight = Color(0xFFE2E4EC)

val AppBackgroundDark = Color(0xFF0F1117)
val SurfaceDark = Color(0xFF171A23)
val SurfaceVariantDark = Color(0xFF20242F)
val OutlineDark = Color(0xFF343948)
val InkDark = Color(0xFFF3F4F6)
val MutedDark = Color(0xFF9CA3AF)

val SuccessGreen = Color(0xFF10B981)
val ErrorRed = Color(0xFFEF4444)

/**
 * A foreground/background pair used for QR code presets.
 */
data class QrPalette(
    val name: String,
    val foreground: Color,
    val background: Color
)

val QrPalettes = listOf(
    QrPalette("Midnight", Color(0xFF1A1A2E), Color(0xFFFFFFFF)),
    QrPalette("Indigo", Color(0xFF4F46E5), Color(0xFFEEF2FF)),
    QrPalette("Emerald", Color(0xFF047857), Color(0xFFECFDF5)),
    QrPalette("Rose", Color(0xFFBE123C), Color(0xFFFFF1F2)),
    QrPalette("Ocean", Color(0xFF0E7490), Color(0xFFECFEFF)),
    QrPalette("Amber", Color(0xFFB45309), Color(0xFFFFFBEB)),
    QrPalette("Violet", Color(0xFF6D28D9), Color(0xFFF5F3FF)),
    QrPalette("Slate", Color(0xFF0F172A), Color(0xFFF8FAFC))
)
