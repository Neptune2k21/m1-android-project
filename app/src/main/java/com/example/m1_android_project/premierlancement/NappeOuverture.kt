package com.example.m1_android_project.premierlancement

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.rive.Fit
import app.rive.Result
import app.rive.Rive
import app.rive.RiveFileSource
import app.rive.ViewModelSource
import app.rive.core.CommandQueue
import app.rive.rememberRiveFile
import app.rive.rememberRiveWorkerOrNull
import app.rive.rememberViewModelInstanceResult
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.animationsCoupees
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/** Le tour de la nappe ->Rive prévient par le trigger fini */
@Composable
internal fun NappeOuverture(enAttente: Boolean, onFinie: () -> Unit, modifier: Modifier = Modifier) {
    val finie by rememberUpdatedState(onFinie)
    val coupees = animationsCoupees()
    val panne = remember { mutableStateOf<Throwable?>(null) }
    val description = stringResource(R.string.nappe)

    // Sans splash système à attendre, la nappe part quand même
    var forcee by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(AttenteMax)
        forcee = true
    }
    val joue = !enAttente || forcee

    // Sans animation ou sans Rive on passe tout de suite, sinon au plus tard DureeMax après le départ
    LaunchedEffect(coupees, panne.value, joue) {
        when {
            coupees || panne.value != null -> finie()
            joue -> {
                delay(DureeMax)
                finie()
            }
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(TableTheme.couleurs.surface)
            .semantics { contentDescription = description },
    ) {
        if (!coupees) {
            rememberRiveWorkerOrNull(panne)?.let { Nappe(it, joue, onFinie = { finie() }) }
        }
    }
}

@Composable
private fun Nappe(worker: CommandQueue, joue: Boolean, onFinie: () -> Unit) {
    val fichier = rememberRiveFile(RiveFileSource.RawRes.from(R.raw.splash), worker)
    if (fichier is Result.Error) LaunchedEffect(fichier) { onFinie() }
    if (fichier !is Result.Success) return

    val instance = rememberViewModelInstanceResult(fichier.value, ViewModelSource.Named("Splash").defaultInstance())
    if (instance is Result.Error) LaunchedEffect(instance) { onFinie() }
    if (instance !is Result.Success) return

    LaunchedEffect(instance.value) {
        instance.value.getTriggerFlow("fini").first()
        onFinie()
    }
    Rive(fichier.value, Modifier.fillMaxSize(), playing = joue, viewModelInstance = instance.value, fit = Fit.Cover())
}

// L'animation dure 3,3 s, la marge couvre le chargement du fichier
private val DureeMax = 6.seconds
private val AttenteMax = 1.5.seconds
