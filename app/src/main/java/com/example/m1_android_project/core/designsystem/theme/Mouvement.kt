package com.example.m1_android_project.core.designsystem.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Animations coupées par le système ->on montre directement l'état final */
@Composable
fun animationsCoupees(): Boolean {
    val contexte = LocalContext.current
    return remember {
        Settings.Global.getFloat(contexte.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
