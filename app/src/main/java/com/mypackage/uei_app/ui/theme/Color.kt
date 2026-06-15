package com.mypackage.uei_app.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────
// UNI (Universidad Nacional de Ingeniería) inspired Palette
// ─────────────────────────────────────────────

// Primary Maroon
val UniMaroon        = Color(0xFF84031E)
val UniMaroonLight   = Color(0xFFFCE8EB)
val UniMaroonMid     = Color(0xFFA51D36)

// Success Green
val Green            = Color(0xFF157A42)
val GreenLight       = Color(0xFFE3F4EC)

// Error Red
val Red              = Color(0xFFB82018)
val RedLight         = Color(0xFFFCECEA)

// Warning Amber
val Amber            = Color(0xFF8C4E00)
val AmberLight       = Color(0xFFFFF0DC)

// Secondary Gray/Blue
val GrayBlue         = Color(0xFF5C6E90)
val GrayBlueLight    = Color(0xFFF1F3F8)

// Surface & Background
val Background       = Color(0xFFF8F9FA)
val Surface          = Color(0xFFFFFFFF)
val SurfaceVariant   = Color(0xFFF1F3F4) // Light gray for text fields as seen in image

// Borders
val Border           = Color(0xFFDDE1E6)
val BorderStrong     = Color(0xFFC1C7CD)

// Text
val TextPrimary      = Color(0xFF1A1C1E)  // Muy oscuro (casi negro) - para tema claro
val TextSecondary    = Color(0xFF44474E)  // Gris oscuro - para tema claro
val TextTertiary     = Color(0xFF74777F)  // Gris medio - para tema claro
val TextOnColor      = Color(0xFFFFFFFF)  // Blanco - para texto sobre colores

// Standard
val White            = Color(0xFFFFFFFF)
val Black            = Color(0xFF000000)

// ─────────────────────────────────────────────
// Light Color Scheme Roles (Material 3)
// ─────────────────────────────────────────────

// Primary - UniMaroon
val md_theme_light_primary            = UniMaroon
val md_theme_light_onPrimary          = White
val md_theme_light_primaryContainer   = UniMaroonLight
val md_theme_light_onPrimaryContainer = UniMaroon

// Secondary - GrayBlue
val md_theme_light_secondary            = GrayBlue
val md_theme_light_onSecondary          = White
val md_theme_light_secondaryContainer   = GrayBlueLight
val md_theme_light_onSecondaryContainer = GrayBlue

// Tertiary - Green
val md_theme_light_tertiary            = Green
val md_theme_light_onTertiary          = White
val md_theme_light_tertiaryContainer   = GreenLight
val md_theme_light_onTertiaryContainer = Green

// Error - Red
val md_theme_light_error            = Red
val md_theme_light_onError          = White
val md_theme_light_errorContainer   = RedLight
val md_theme_light_onErrorContainer = Red

// Backgrounds & Surfaces
val md_theme_light_background         = Background
val md_theme_light_onBackground       = TextPrimary
val md_theme_light_surface            = Surface
val md_theme_light_onSurface          = TextPrimary
val md_theme_light_surfaceVariant     = SurfaceVariant
val md_theme_light_onSurfaceVariant   = TextTertiary
val md_theme_light_outline            = Border
val md_theme_light_outlineVariant     = BorderStrong
val md_theme_light_scrim              = Black

// ─────────────────────────────────────────────
// Dark Color Scheme Roles (Material 3)
// ─────────────────────────────────────────────

val md_theme_dark_primary            = Color(0xFFFFB4AB)
val md_theme_dark_onPrimary          = Color(0xFF690005)
val md_theme_dark_primaryContainer   = Color(0xFF93000A)
val md_theme_dark_onPrimaryContainer = Color(0xFFFFDAD6)

val md_theme_dark_secondary            = Color(0xFFCBC2DB)
val md_theme_dark_onSecondary          = Color(0xFF332D41)
val md_theme_dark_secondaryContainer   = Color(0xFF4A4458)
val md_theme_dark_onSecondaryContainer = Color(0xFFE8DEF8)

val md_theme_dark_tertiary            = Color(0xFFEFB8C8)
val md_theme_dark_onTertiary          = Color(0xFF492532)
val md_theme_dark_tertiaryContainer   = Color(0xFF633B48)
val md_theme_dark_onTertiaryContainer = Color(0xFFFFD9E3)

val md_theme_dark_error            = Color(0xFFE85850)
val md_theme_dark_onError          = Color(0xFF5C0A08)
val md_theme_dark_errorContainer   = Red
val md_theme_dark_onErrorContainer = RedLight

val md_theme_dark_background         = Color(0xFF1A1C1E)
val md_theme_dark_onBackground       = Color(0xFFE2E2E6)
val md_theme_dark_surface            = Color(0xFF1A1C1E)
val md_theme_dark_onSurface          = Color(0xFFE2E2E6)
val md_theme_dark_surfaceVariant     = Color(0xFF44474E)
val md_theme_dark_onSurfaceVariant   = Color(0xFFC4C6D0)
val md_theme_dark_outline            = Color(0xFF8E9099)
val md_theme_dark_outlineVariant     = Color(0xFF44474E)
val md_theme_dark_scrim              = Black

// ─────────────────────────────────────────────
// Semantic Helpers
// ─────────────────────────────────────────────

object TaskStatusColors {
    val todoBg       = SurfaceVariant
    val todoContent  = TextSecondary

    val inProgressBg      = UniMaroonLight
    val inProgressContent = UniMaroon

    val doneBg       = GreenLight
    val doneContent  = Green

    val overdueBg      = RedLight
    val overdueContent = Red

    val warningBg      = AmberLight
    val warningContent = Amber
}

object PriorityColors {
    val low    = Green
    val medium = Amber
    val high   = Red
}