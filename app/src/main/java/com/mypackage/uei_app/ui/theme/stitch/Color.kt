package com.mypackage.uei_app.ui.theme.stitch

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme

/**
 * Midnight Architect Color Palette
 * Design System basado en Stitch con profundidad tonal
 * Ahora con soporte para tema claro y oscuro
 */

// ============ DARK THEME COLORS ============
object MidnightDarkColors {
    val SurfaceDim = Color(0xFF0F131F)
    val Surface = Color(0xFF0F131F)
    val Background = Color(0xFF0F131F)
    val SurfaceContainer = Color(0xFF1B1F2C)
    val SurfaceContainerLow = Color(0xFF171B28)
    val SurfaceContainerHigh = Color(0xFF262A37)
    val SurfaceContainerHighest = Color(0xFF313442)
    val SurfaceContainerLowest = Color(0xFF0A0E1A)
    val SurfaceVariant = Color(0xFF313442)
    val SurfaceBright = Color(0xFF353946)

    val Primary = Color(0xFFA4C9FF)
    val PrimaryContainer = Color(0xFF4D93E5)
    val OnPrimary = Color(0xFF00315D)
    val OnPrimaryContainer = Color(0xFF002A51)

    val OnBackground = Color(0xFFDFE2F3)
    val OnSurface = Color(0xFFDFE2F3)
    val OnSurfaceVariant = Color(0xFFC1C7D3)

    val Outline = Color(0xFF8B919D)
    val OutlineVariant = Color(0xFF414751)
}

// ============ LIGHT THEME COLORS ============
object MidnightLightColors {
    val SurfaceDim = Color(0xFFE8EBF5)
    val Surface = Color(0xFFFAFBFF)
    val Background = Color(0xFFFAFBFF)
    val SurfaceContainer = Color(0xFFF0F3FB)
    val SurfaceContainerLow = Color(0xFFF5F7FD)
    val SurfaceContainerHigh = Color(0xFFE8ECF7)
    val SurfaceContainerHighest = Color(0xFFDFE3F0)
    val SurfaceContainerLowest = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFE4E7F2)
    val SurfaceBright = Color(0xFFFAFBFF)

    val Primary = Color(0xFF0060AC)
    val PrimaryContainer = Color(0xFF2E82D0)
    val OnPrimary = Color(0xFFFFFFFF)
    val OnPrimaryContainer = Color(0xFFFFFFFF)

    val OnBackground = Color(0xFF1A1C1E)
    val OnSurface = Color(0xFF1A1C1E)
    val OnSurfaceVariant = Color(0xFF44474E)

    val Outline = Color(0xFF74777F)
    val OutlineVariant = Color(0xFFC4C7CF)
}

// ============ SEMANTIC STATUS COLORS ============
object MidnightStatusColors {
    object Dark {
        object StatusNew {
            val Color = Color(0xFFFF8C42)
            val Background = Color(0x1FFF8C42)
            val Border = Color(0x3DFF8C42)
        }

        object StatusPending {
            val Color = Color(0xFFFFA726)
            val Background = Color(0x1FFFA726)
            val Border = Color(0x3DFFA726)
        }

        object StatusOverdue {
            val Color = Color(0xFFEF5350)
            val Background = Color(0x1FEF5350)
            val Border = Color(0x3DEF5350)
        }

        object StatusCompleted {
            val Color = Color(0xFF66BB6A)
            val Background = Color(0x1F66BB6A)
            val Border = Color(0x3D66BB6A)
        }

        object StatusInProgress {
            val Color = Color(0xFFFFB74D)
            val Background = Color(0x1FFFB74D)
            val Border = Color(0x3DFFB74D)
        }

        object StatusDelegated {
            val Color = Color(0xFF9575CD)
            val Background = Color(0x1F9575CD)
            val Border = Color(0x3D9575CD)
        }
    }

    object Light {
        object StatusNew {
            val Color = Color(0xFFD45A00)
            val Background = Color(0xFFFFE8D6)
            val Border = Color(0xFFFFD4A3)
        }

        object StatusPending {
            val Color = Color(0xFFE67700)
            val Background = Color(0xFFFFEDD6)
            val Border = Color(0xFFFFDDA3)
        }

        object StatusOverdue {
            val Color = Color(0xFFC62828)
            val Background = Color(0xFFFFEBEE)
            val Border = Color(0xFFFFCDD2)
        }

        object StatusCompleted {
            val Color = Color(0xFF2E7D32)
            val Background = Color(0xFFE8F5E9)
            val Border = Color(0xFFC8E6C9)
        }

        object StatusInProgress {
            val Color = Color(0xFFF57C00)
            val Background = Color(0xFFFFF3E0)
            val Border = Color(0xFFFFE0B2)
        }

        object StatusDelegated {
            val Color = Color(0xFF6A1B9A)
            val Background = Color(0xFFF3E5F5)
            val Border = Color(0xFFE1BEE7)
        }
    }
}

// ============ AVATAR COLORS ============
object MidnightAvatarColors {
    val Blue = Color(0xFF4A7BD8)
    val Green = Color(0xFF4ECDC4)
    val Orange = Color(0xFFFF8C42)
    val Purple = Color(0xFF9575CD)
    val Pink = Color(0xFFFF6B9D)
    val Red = Color(0xFFEF5350)
    val Yellow = Color(0xFFFFB74D)
    val Teal = Color(0xFF4ECDC4)

    val all = listOf(Blue, Green, Orange, Purple, Pink, Red, Yellow, Teal)

    fun fromString(text: String): Color {
        val index = text.hashCode().mod(all.size).let { if (it < 0) it + all.size else it }
        return all[index]
    }
}

// ============ COMPOSABLE ACCESSORS ============
@Suppress("UnusedReceiverParameter")
object MidnightColors {
    val SurfaceDim: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.let {
            if (it.background.luminance() < 0.5) MidnightDarkColors.SurfaceDim else MidnightLightColors.SurfaceDim
        }

    val Surface: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surface

    val Background: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background

    val SurfaceContainer: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainer

    val SurfaceContainerLow: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerLow

    val SurfaceContainerHigh: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerHigh

    val SurfaceContainerHighest: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerHighest

    val SurfaceContainerLowest: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerLowest

    val SurfaceVariant: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceVariant

    val SurfaceBright: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.let {
            if (it.background.luminance() < 0.5) MidnightDarkColors.SurfaceBright else MidnightLightColors.SurfaceBright
        }

    val Primary: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary

    val PrimaryContainer: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primaryContainer

    val OnPrimary: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimary

    val OnPrimaryContainer: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimaryContainer

    val OnBackground: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onBackground

    val OnSurface: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurface

    val OnSurfaceVariant: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant

    val Outline: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline

    val OutlineVariant: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outlineVariant

    private val isDark: Boolean
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background.luminance() < 0.5

    object StatusNew {
        val Color: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusNew.Color else MidnightStatusColors.Light.StatusNew.Color
        val Background: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusNew.Background else MidnightStatusColors.Light.StatusNew.Background
        val Border: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusNew.Border else MidnightStatusColors.Light.StatusNew.Border
    }

    object StatusPending {
        val Color: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusPending.Color else MidnightStatusColors.Light.StatusPending.Color
        val Background: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusPending.Background else MidnightStatusColors.Light.StatusPending.Background
        val Border: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusPending.Border else MidnightStatusColors.Light.StatusPending.Border
    }

    object StatusOverdue {
        val Color: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusOverdue.Color else MidnightStatusColors.Light.StatusOverdue.Color
        val Background: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusOverdue.Background else MidnightStatusColors.Light.StatusOverdue.Background
        val Border: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusOverdue.Border else MidnightStatusColors.Light.StatusOverdue.Border
    }

    object StatusCompleted {
        val Color: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusCompleted.Color else MidnightStatusColors.Light.StatusCompleted.Color
        val Background: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusCompleted.Background else MidnightStatusColors.Light.StatusCompleted.Background
        val Border: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusCompleted.Border else MidnightStatusColors.Light.StatusCompleted.Border
    }

    object StatusInProgress {
        val Color: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusInProgress.Color else MidnightStatusColors.Light.StatusInProgress.Color
        val Background: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusInProgress.Background else MidnightStatusColors.Light.StatusInProgress.Background
        val Border: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusInProgress.Border else MidnightStatusColors.Light.StatusInProgress.Border
    }

    object StatusDelegated {
        val Color: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusDelegated.Color else MidnightStatusColors.Light.StatusDelegated.Color
        val Background: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusDelegated.Background else MidnightStatusColors.Light.StatusDelegated.Background
        val Border: Color
            @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5)
                MidnightStatusColors.Dark.StatusDelegated.Border else MidnightStatusColors.Light.StatusDelegated.Border
    }

    object AvatarColors {
        val Blue = MidnightAvatarColors.Blue
        val Green = MidnightAvatarColors.Green
        val Orange = MidnightAvatarColors.Orange
        val Purple = MidnightAvatarColors.Purple
        val Pink = MidnightAvatarColors.Pink
        val Red = MidnightAvatarColors.Red
        val Yellow = MidnightAvatarColors.Yellow
        val Teal = MidnightAvatarColors.Teal

        val all = MidnightAvatarColors.all

        fun fromString(text: String): Color = MidnightAvatarColors.fromString(text)
    }
}

// Helper extension for Color luminance
private fun Color.luminance(): Float {
    return (0.299f * red + 0.587f * green + 0.114f * blue)
}
