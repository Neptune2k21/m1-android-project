package com.example.m1_android_project.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.Bandeau
import com.example.m1_android_project.core.designsystem.composant.ChargementTable
import com.example.m1_android_project.core.designsystem.composant.EtatVide
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import kotlinx.coroutines.delay

/** Affiche un UiState ->la table qui se dresse, l'ardoise effacée avec Réessayer ou le contenu et son bandeau */
@Composable
fun <T : Any> StateScreen(
    etat: UiState<T>,
    onReessayer: () -> Unit,
    modifier: Modifier = Modifier,
    ardoise: @Composable (AppError) -> Unit = { ArdoiseErreur(it, onReessayer) },
    contenu: @Composable (T) -> Unit,
) {
    AnimatedContent(
        targetState = etat,
        modifier = modifier,
        // Un nouveau contenu remplace l'ancien sans fondu
        contentKey = { it::class },
        transitionSpec = {
            fadeIn(tween(220, delayMillis = 90)) + scaleIn(tween(220, delayMillis = 90), initialScale = 0.97f) togetherWith
                fadeOut(tween(90))
        },
        label = "etat",
    ) { courant ->
        when (courant) {
            UiState.Chargement -> ChargementDiffere(Modifier.fillMaxSize())
            is UiState.Erreur -> Erreur { ardoise(courant.cause) }
            is UiState.Contenu -> Contenu(courant.donnees, courant.erreur, onReessayer, contenu)
        }
    }
}

/** Rien pendant les premières 400 ms ->le cache répond souvent avant */
@Composable
fun ChargementDiffere(modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    if (!LocalInspectionMode.current) {
        LaunchedEffect(Unit) {
            delay(DelaiChargement)
            visible = true
        }
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        AnimatedVisibility(visible || LocalInspectionMode.current, enter = fadeIn(tween(220))) {
            ChargementTable()
        }
    }
}

/** L'ardoise effacée et Réessayer ->rien à montrer depuis le cache */
@Composable
fun ArdoiseErreur(cause: AppError, onReessayer: () -> Unit, modifier: Modifier = Modifier) {
    val textes = when (cause) {
        AppError.HorsLigne -> Triple(R.string.erreur_hors_ligne, R.string.erreur_hors_ligne_titre, R.string.erreur_hors_ligne_texte)
        AppError.DelaiDepasse -> Triple(R.string.erreur_delai, R.string.erreur_delai_titre, R.string.erreur_delai_texte)
        AppError.Serveur -> Triple(R.string.erreur_serveur, R.string.erreur_serveur_titre, R.string.erreur_serveur_texte)
        AppError.Introuvable -> Triple(R.string.erreur_introuvable, R.string.erreur_introuvable_titre, R.string.erreur_introuvable_texte)
    }
    EtatVide(
        rubrique = stringResource(textes.first),
        titre = stringResource(textes.second),
        texte = stringResource(textes.third),
        modifier = modifier,
        action = stringResource(R.string.reessayer),
        onAction = onReessayer,
        illustration = painterResource(R.drawable.illustration_etat_ardoise_effacee),
    )
}

/** Le rafraîchissement a raté mais le contenu en cache reste lisible */
@Composable
fun BandeauErreur(erreur: AppError, onReessayer: () -> Unit, modifier: Modifier = Modifier) {
    val (titre, message) = when (erreur) {
        AppError.HorsLigne -> R.string.bandeau_hors_ligne to R.string.bandeau_hors_ligne_message
        AppError.DelaiDepasse -> R.string.bandeau_rafraichir to R.string.bandeau_delai_message
        // Introuvable n'accompagne jamais un contenu, voir cachedResource
        AppError.Serveur, AppError.Introuvable -> R.string.bandeau_rafraichir to R.string.bandeau_serveur_message
    }
    Bandeau(
        titre = stringResource(titre),
        message = stringResource(message),
        modifier = modifier,
        action = stringResource(R.string.reessayer),
        onAction = onReessayer,
    )
}

// Centrée s'il y a la place, défilante sinon
@Composable
private fun Erreur(ardoise: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(TableTheme.espacements.marge),
            contentAlignment = Alignment.Center,
        ) {
            ardoise()
        }
    }
}

/** Le contenu reste affiché ->un bandeau signale seulement que le rafraîchissement a raté */
@Composable
private fun <T : Any> Contenu(
    donnees: T,
    erreur: AppError?,
    onReessayer: () -> Unit,
    contenu: @Composable (T) -> Unit,
) {
    // Garde la dernière erreur le temps que le bandeau se replie
    var derniere by remember { mutableStateOf(erreur) }
    if (erreur != null) derniere = erreur

    Column(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = erreur != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            derniere?.let {
                BandeauErreur(
                    it,
                    onReessayer,
                    Modifier.padding(horizontal = TableTheme.espacements.marge, vertical = TableTheme.espacements.s),
                )
            }
        }
        Box(Modifier.fillMaxWidth().weight(1f)) { contenu(donnees) }
    }
}

private const val DelaiChargement = 400L

@ThemePreviews
@Composable
private fun ApercuChargement() = ApercuEtat(UiState.Chargement)

@ThemePreviews
@Composable
private fun ApercuErreur() = ApercuEtat(UiState.Erreur(AppError.Serveur))

@ThemePreviews
@Composable
private fun ApercuHorsLigne() = ApercuEtat(UiState.Contenu("Salade de pâtes méditerranéenne", AppError.HorsLigne))

@Composable
private fun ApercuEtat(etat: UiState<String>) = TableTheme {
    Box(Modifier.fillMaxSize()) {
        StateScreen(etat, onReessayer = {}) { plat ->
            Text(plat, Modifier.padding(TableTheme.espacements.marge), style = TableTheme.typo.titre)
        }
    }
}
