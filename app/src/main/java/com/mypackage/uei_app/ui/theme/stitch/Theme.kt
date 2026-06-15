package com.mypackage.uei_app.ui.theme.stitch

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf

// Dark Color Scheme
private val MidnightDarkColorScheme = darkColorScheme(
    primary = MidnightDarkColors.Primary,
    onPrimary = MidnightDarkColors.OnPrimary,
    primaryContainer = MidnightDarkColors.PrimaryContainer,
    onPrimaryContainer = MidnightDarkColors.OnPrimaryContainer,
    background = MidnightDarkColors.Background,
    onBackground = MidnightDarkColors.OnBackground,
    surface = MidnightDarkColors.Surface,
    onSurface = MidnightDarkColors.OnSurface,
    surfaceVariant = MidnightDarkColors.SurfaceVariant,
    onSurfaceVariant = MidnightDarkColors.OnSurfaceVariant,
    surfaceContainer = MidnightDarkColors.SurfaceContainer,
    surfaceContainerLow = MidnightDarkColors.SurfaceContainerLow,
    surfaceContainerHigh = MidnightDarkColors.SurfaceContainerHigh,
    surfaceContainerHighest = MidnightDarkColors.SurfaceContainerHighest,
    surfaceContainerLowest = MidnightDarkColors.SurfaceContainerLowest,
    outline = MidnightDarkColors.Outline,
    outlineVariant = MidnightDarkColors.OutlineVariant
)

// Light Color Scheme
private val MidnightLightColorScheme = lightColorScheme(
    primary = MidnightLightColors.Primary,
    onPrimary = MidnightLightColors.OnPrimary,
    primaryContainer = MidnightLightColors.PrimaryContainer,
    onPrimaryContainer = MidnightLightColors.OnPrimaryContainer,
    background = MidnightLightColors.Background,
    onBackground = MidnightLightColors.OnBackground,
    surface = MidnightLightColors.Surface,
    onSurface = MidnightLightColors.OnSurface,
    surfaceVariant = MidnightLightColors.SurfaceVariant,
    onSurfaceVariant = MidnightLightColors.OnSurfaceVariant,
    surfaceContainer = MidnightLightColors.SurfaceContainer,
    surfaceContainerLow = MidnightLightColors.SurfaceContainerLow,
    surfaceContainerHigh = MidnightLightColors.SurfaceContainerHigh,
    surfaceContainerHighest = MidnightLightColors.SurfaceContainerHighest,
    surfaceContainerLowest = MidnightLightColors.SurfaceContainerLowest,
    outline = MidnightLightColors.Outline,
    outlineVariant = MidnightLightColors.OutlineVariant
)

val LocalMidnightSpacing = compositionLocalOf { MidnightSpacing }
val LocalMidnightRadius = compositionLocalOf { MidnightRadius }
val LocalMidnightElevation = compositionLocalOf { MidnightElevation }

@Composable
fun MidnightArchitectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MidnightDarkColorScheme else MidnightLightColorScheme

    CompositionLocalProvider(
        LocalMidnightSpacing provides MidnightSpacing,
        LocalMidnightRadius provides MidnightRadius,
        LocalMidnightElevation provides MidnightElevation
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MidnightTypography,
            content = content
        )
    }
}

val MaterialTheme.midnightSpacing: MidnightSpacing
    @Composable
    get() = LocalMidnightSpacing.current

val MaterialTheme.midnightRadius: MidnightRadius
    @Composable
    get() = LocalMidnightRadius.current

val MaterialTheme.midnightElevation: MidnightElevation
    @Composable
    get() = LocalMidnightElevation.current
