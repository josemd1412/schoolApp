package com.mypackage.uei_app.ui.theme

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// ────────────────────────────────────────────────────────────
// DataStore Extension para Preferencias de Tema
// ────────────────────────────────────────────────────────────

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")

/**
 * Gestor de tema de la aplicación con persistencia usando DataStore.
 *
 * Maneja el estado del tema (claro/oscuro) y permite:
 * - Leer la preferencia guardada
 * - Cambiar entre modo claro y oscuro
 * - Persistir la preferencia del usuario
 */
class ThemeManager(private val context: Context) {

    companion object {
        private val IS_DARK_THEME_KEY = booleanPreferencesKey("is_dark_theme")
    }

    /**
     * Flow que emite el estado actual del tema.
     * Por defecto usa false (tema claro) si no hay preferencia guardada.
     */
    val isDarkThemeFlow: Flow<Boolean> = context.themeDataStore.data
        .map { preferences ->
            preferences[IS_DARK_THEME_KEY] ?: false // Default: Light theme
        }

    /**
     * Guarda la preferencia de tema en DataStore.
     *
     * @param isDark true para tema oscuro, false para tema claro
     */
    suspend fun setDarkTheme(isDark: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[IS_DARK_THEME_KEY] = isDark
        }
    }

    /**
     * Alterna entre tema claro y oscuro.
     *
     * @param currentIsDark Estado actual del tema
     */
    suspend fun toggleTheme(currentIsDark: Boolean) {
        setDarkTheme(!currentIsDark)
    }
}

// ────────────────────────────────────────────────────────────
// Composable Helper para gestión de tema
// ────────────────────────────────────────────────────────────

/**
 * Remembers y gestiona el estado del tema con persistencia automática.
 *
 * @return Pair con:
 *   - First: Estado actual del tema (Boolean)
 *   - Second: Función para alternar el tema
 *
 * Uso:
 * ```kotlin
 * val (isDarkTheme, toggleTheme) = rememberThemeState()
 *
 * UEIAppTheme(darkTheme = isDarkTheme) {
 *     // Tu contenido
 * }
 * ```
 */
@Composable
fun rememberThemeState(): Pair<Boolean, () -> Unit> {
    val context = LocalContext.current
    val themeManager = remember { ThemeManager(context) }
    val coroutineScope = rememberCoroutineScope()

    // Observar el estado del tema desde DataStore
    val isDarkTheme by themeManager.isDarkThemeFlow.collectAsState(initial = false)

    // Función para alternar el tema
    val toggleTheme: () -> Unit = {
        coroutineScope.launch {
            themeManager.toggleTheme(isDarkTheme)
        }
    }

    return Pair(isDarkTheme, toggleTheme)
}

/**
 * Versión simplificada usando rememberSaveable para estado en memoria
 * (no persiste entre reinicios de app, pero es más simple).
 *
 * Usa esto si no necesitas persistencia.
 */
@Composable
fun rememberThemeStateInMemory(initialDarkTheme: Boolean = false): Pair<Boolean, () -> Unit> {
    var isDarkTheme by remember { mutableStateOf(initialDarkTheme) }

    val toggleTheme: () -> Unit = {
        isDarkTheme = !isDarkTheme
    }

    return Pair(isDarkTheme, toggleTheme)
}

// ────────────────────────────────────────────────────────────
// State Holder para ViewModel (Opcional)
// ────────────────────────────────────────────────────────────

/**
 * State holder para el tema si prefieres usar ViewModel
 */
data class ThemeState(
    val isDarkTheme: Boolean = false
)

/**
 * Interface para eventos de tema
 */
sealed class ThemeEvent {
    object ToggleTheme : ThemeEvent()
    data class SetTheme(val isDark: Boolean) : ThemeEvent()
}
