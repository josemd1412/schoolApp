package com.mypackage.uei_app.ui.theme


import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary            = md_theme_light_primary,
    onPrimary          = md_theme_light_onPrimary,
    primaryContainer   = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,

    secondary            = md_theme_light_secondary,
    onSecondary          = md_theme_light_onSecondary,
    secondaryContainer   = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,

    tertiary            = md_theme_light_tertiary,
    onTertiary          = md_theme_light_onTertiary,
    tertiaryContainer   = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,

    error            = md_theme_light_error,
    onError          = md_theme_light_onError,
    errorContainer   = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,

    background       = md_theme_light_background,
    onBackground     = md_theme_light_onBackground,
    surface          = md_theme_light_surface,
    onSurface        = md_theme_light_onSurface,
    surfaceVariant   = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    outline          = md_theme_light_outline,
    outlineVariant   = md_theme_light_outlineVariant,
    scrim            = md_theme_light_scrim,
)

private val DarkColorScheme = darkColorScheme(
    primary            = md_theme_dark_primary,
    onPrimary          = md_theme_dark_onPrimary,
    primaryContainer   = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,

    secondary            = md_theme_dark_secondary,
    onSecondary          = md_theme_dark_onSecondary,
    secondaryContainer   = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,

    tertiary            = md_theme_dark_tertiary,
    onTertiary          = md_theme_dark_onTertiary,
    tertiaryContainer   = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,

    error            = md_theme_dark_error,
    onError          = md_theme_dark_onError,
    errorContainer   = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,

    background       = md_theme_dark_background,
    onBackground     = md_theme_dark_onBackground,
    surface          = md_theme_dark_surface,
    onSurface        = md_theme_dark_onSurface,
    surfaceVariant   = md_theme_dark_surfaceVariant,
    onSurfaceVariant = md_theme_dark_onSurfaceVariant,
    outline          = md_theme_dark_outline,
    outlineVariant   = md_theme_dark_outlineVariant,
    scrim            = md_theme_dark_scrim,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small      = RoundedCornerShape(9.dp),
    medium     = RoundedCornerShape(12.dp),
    large      = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

data class AppExtendedColors(
    val statusTodoBg: Color,
    val statusTodoContent: Color,
    val statusInProgressBg: Color,
    val statusInProgressContent: Color,
    val statusDoneBg: Color,
    val statusDoneContent: Color,
    val statusOverdueBg: Color,
    val statusOverdueContent: Color,
    val statusWarningBg: Color,
    val statusWarningContent: Color,

    val priorityLow: Color,
    val priorityMedium: Color,
    val priorityHigh: Color,

    val borderTodo: Color,
    val borderInProgress: Color,
    val borderDone: Color,
    val borderOverdue: Color,

    val avatarPlaceholderBg: Color,
    val avatarPlaceholderContent: Color,
    val delegatedBadgeBg: Color,
    val delegatedBadgeContent: Color,
)

private val LightExtendedColors = AppExtendedColors(
    statusTodoBg            = TaskStatusColors.todoBg,
    statusTodoContent       = TaskStatusColors.todoContent,
    statusInProgressBg      = TaskStatusColors.inProgressBg,
    statusInProgressContent = TaskStatusColors.inProgressContent,
    statusDoneBg            = TaskStatusColors.doneBg,
    statusDoneContent       = TaskStatusColors.doneContent,
    statusOverdueBg         = TaskStatusColors.overdueBg,
    statusOverdueContent    = TaskStatusColors.overdueContent,
    statusWarningBg         = TaskStatusColors.warningBg,
    statusWarningContent    = TaskStatusColors.warningContent,

    priorityLow    = PriorityColors.low,
    priorityMedium = PriorityColors.medium,
    priorityHigh   = PriorityColors.high,

    borderTodo       = Border,
    borderInProgress = UniMaroon,
    borderDone       = Green,
    borderOverdue    = Red,

    avatarPlaceholderBg      = GrayBlueLight,
    avatarPlaceholderContent = GrayBlue,
    delegatedBadgeBg         = AmberLight,
    delegatedBadgeContent    = Amber,
)

private val DarkExtendedColors = AppExtendedColors(
    statusTodoBg            = Color(0xFF23272F),
    statusTodoContent       = Color(0xFF9BA3B8),
    statusInProgressBg      = Color(0xFF4A121E),
    statusInProgressContent = Color(0xFFFFB4AB),
    statusDoneBg            = Color(0xFF053A1E),
    statusDoneContent       = Color(0xFF2DB87C),
    statusOverdueBg         = Color(0xFF5C0A08),
    statusOverdueContent    = Color(0xFFE85850),
    statusWarningBg         = Color(0xFF4A2A00),
    statusWarningContent    = Color(0xFFFFB347),

    priorityLow    = Color(0xFF2DB87C),
    priorityMedium = Color(0xFFFFB347),
    priorityHigh   = Color(0xFFE85850),

    borderTodo       = Color(0xFF4A5166),
    borderInProgress = Color(0xFFFFB4AB),
    borderDone       = Color(0xFF2DB87C),
    borderOverdue    = Color(0xFFE85850),

    avatarPlaceholderBg      = Color(0xFF332D41),
    avatarPlaceholderContent = Color(0xFFCBC2DB),
    delegatedBadgeBg         = Color(0xFF4A2A00),
    delegatedBadgeContent    = Color(0xFFFFB347),
)

data class AppSpacingTokens(
    val sxxs: Dp = 1.dp,
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp,
    val sxl: Dp = 64.dp,
    val sxxl: Dp = 80.dp,
    val cardPadding: Dp = 16.dp,
    val cardRadius: Dp = 12.dp,
    val cardElevation: Dp = 0.dp,
    val cardBorderWidth: Dp = 1.dp,
    val cardStatusBarWidth: Dp = 4.dp,
    val listItemSpacing: Dp = 8.dp,
    val sectionSpacing: Dp = 24.dp,
)

val LocalAppColors  = staticCompositionLocalOf { LightExtendedColors }
val LocalAppSpacing = staticCompositionLocalOf { AppSpacingTokens() }

val MaterialTheme.appColors: AppExtendedColors
    @Composable get() = LocalAppColors.current

val MaterialTheme.appSpacing: AppSpacingTokens
    @Composable get() = LocalAppSpacing.current

/**
 * Helper function to find the Activity from a Context, unwrapping ContextWrappers if necessary.
 */
private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

@Composable
fun UEIAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity()
            if (activity == null || activity.isFinishing || activity.isDestroyed) {
                return@SideEffect
            }
            
            val window = activity.window
            try {
                // Since enableEdgeToEdge() is called in MainActivity, we primarily need to update 
                // the appearance (light/dark icons) here to match the dynamic theme state.
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
                
                // Ensure status bar is transparent across versions (managed by enableEdgeToEdge)
                @Suppress("DEPRECATION")
                window.statusBarColor = android.graphics.Color.TRANSPARENT
            } catch (e: Exception) {
                // Ignore errors related to window being detached or dead during Activity EXITING
            }
        }
    }

    CompositionLocalProvider(
        LocalAppColors  provides extendedColors,
        LocalAppSpacing provides AppSpacingTokens(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = AppTypography,
            shapes      = AppShapes,
            content     = content,
        )
    }
}
