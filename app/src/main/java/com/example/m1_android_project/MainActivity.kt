package com.example.m1_android_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.example.m1_android_project.core.preferences.Theme
import com.example.m1_android_project.reglages.PreferencesAppViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val ouverture: OuvertureViewModel by viewModels()
    private val preferencesApp: PreferencesAppViewModel by viewModels()

    // La nappe attend que la feuille du splash système soit partie
    private var splashTermine by mutableStateOf(false)
    private val lireSplashTermine = { splashTermine }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Avant super.onCreate ->le splash système tient jusqu'à la lecture du profil
        installSplashScreen().apply {
            setKeepOnScreenCondition { ouverture.premierLancement.value == null }
            setOnExitAnimationListener { splash ->
                splashTermine = true
                splash.view.animate().alpha(0f).setDuration(DureeSortieSplash).withEndAction { splash.remove() }.start()
            }
        }
        super.onCreate(savedInstanceState)
        // Recréée après une rotation ->pas de splash à attendre
        if (savedInstanceState != null) splashTermine = true
        enableEdgeToEdge()
        setContent {
            val preferences by preferencesApp.preferences.collectAsStateWithLifecycle()
            val sombre = when (preferences.theme) {
                Theme.Systeme -> isSystemInDarkTheme()
                Theme.Clair -> false
                Theme.Sombre -> true
            }
            val haptique = LocalHapticFeedback.current
            val retour = remember(haptique, preferences.haptiqueActive) {
                object : HapticFeedback {
                    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                        if (preferences.haptiqueActive) haptique.performHapticFeedback(hapticFeedbackType)
                    }
                }
            }
            CompositionLocalProvider(LocalHapticFeedback provides retour) {
                TableTheme(sombre = sombre) {
                    val premierLancement by ouverture.premierLancement.collectAsStateWithLifecycle()
                    premierLancement?.let { TableApp(premierLancement = it, splashTermine = lireSplashTermine) }
                }
            }
        }
    }
}

private const val DureeSortieSplash = 200L
