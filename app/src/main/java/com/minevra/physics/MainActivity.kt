package com.minevra.physics

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.minevra.physics.data.AppUpdateInfo
import com.minevra.physics.data.UpdateChecker
import com.minevra.physics.model.AccentChoice
import com.minevra.physics.model.AppLang
import com.minevra.physics.model.ExperimentMeta
import com.minevra.physics.model.RenderStyle
import com.minevra.physics.model.ThemeMode
import com.minevra.physics.ui.CatalogScreen
import com.minevra.physics.ui.ExperimentScreen
import com.minevra.physics.ui.MinevraPhysicsTheme
import com.minevra.physics.ui.SettingsSheet
import com.minevra.physics.ui.UpdateAvailableDialog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("minevra_physics_prefs", Context.MODE_PRIVATE)

        setContent {
            var themeMode by remember {
                val saved = prefs.getString("theme", ThemeMode.DARK.key)
                mutableStateOf(ThemeMode.entries.firstOrNull { it.key == saved } ?: ThemeMode.DARK)
            }
            var accentChoice by remember {
                val saved = prefs.getString("accent", AccentChoice.GREEN.key)
                mutableStateOf(AccentChoice.entries.firstOrNull { it.key == saved } ?: AccentChoice.GREEN)
            }
            var renderStyle by remember {
                val saved = prefs.getString("render_style", RenderStyle.ILLUSTRATED.key)
                mutableStateOf(RenderStyle.entries.firstOrNull { it.key == saved } ?: RenderStyle.ILLUSTRATED)
            }
            var lang by remember {
                val saved = prefs.getString("lang", AppLang.TR.code)
                mutableStateOf(AppLang.entries.firstOrNull { it.code == saved } ?: AppLang.TR)
            }
            var favorites by remember {
                mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet())
            }
            var activeExperiment by remember { mutableStateOf<ExperimentMeta?>(null) }
            var settingsOpen by remember { mutableStateOf(false) }
            var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }

            val isDark = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            LaunchedEffect(isDark) {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }

            // Quietly check GitHub Releases for a newer version on app startup
            LaunchedEffect(Unit) {
                updateInfo = UpdateChecker.checkLatestRelease()
            }

            BackHandler(enabled = activeExperiment != null) {
                activeExperiment = null
            }

            MinevraPhysicsTheme(
                themeMode = themeMode,
                accentChoice = accentChoice,
                renderStyle = renderStyle
            ) {
                val exp = activeExperiment
                if (exp == null) {
                    CatalogScreen(
                        lang = lang,
                        favorites = favorites,
                        onSelectExperiment = { activeExperiment = it },
                        onToggleFavorite = { id ->
                            val next = if (id in favorites) favorites - id else favorites + id
                            favorites = next
                            prefs.edit().putStringSet("favorites", next).apply()
                        },
                        onOpenSettings = { settingsOpen = true }
                    )
                } else {
                    ExperimentScreen(
                        meta = exp,
                        lang = lang,
                        isFavorite = exp.id in favorites,
                        onToggleFavorite = {
                            val next = if (exp.id in favorites) favorites - exp.id else favorites + exp.id
                            favorites = next
                            prefs.edit().putStringSet("favorites", next).apply()
                        },
                        onBack = { activeExperiment = null }
                    )
                }

                if (settingsOpen) {
                    SettingsSheet(
                        themeMode = themeMode,
                        accentChoice = accentChoice,
                        renderStyle = renderStyle,
                        lang = lang,
                        onThemeChange = {
                            themeMode = it
                            prefs.edit().putString("theme", it.key).apply()
                        },
                        onAccentChange = {
                            accentChoice = it
                            prefs.edit().putString("accent", it.key).apply()
                        },
                        onRenderStyleChange = {
                            renderStyle = it
                            prefs.edit().putString("render_style", it.key).apply()
                        },
                        onLangChange = {
                            lang = it
                            prefs.edit().putString("lang", it.code).apply()
                        },
                        onUpdateFound = { updateInfo = it },
                        onDismiss = { settingsOpen = false }
                    )
                }

                val pendingUpdate = updateInfo
                if (pendingUpdate != null) {
                    UpdateAvailableDialog(
                        updateInfo = pendingUpdate,
                        lang = lang,
                        onDismiss = { updateInfo = null }
                    )
                }
            }
        }
    }
}
