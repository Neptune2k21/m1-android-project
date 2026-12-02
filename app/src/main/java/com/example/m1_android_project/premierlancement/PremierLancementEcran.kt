package com.example.m1_android_project.premierlancement

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.navigation.Routes

/** La nappe puis les questions ->on n'y revient plus une fois la table dressée */
fun NavGraphBuilder.premierLancement(splashTermine: () -> Boolean, onNappeFinie: () -> Unit, onTermine: () -> Unit) {
    composable<Routes.Nappe> { NappeOuverture(enAttente = !splashTermine(), onFinie = onNappeFinie) }
    composable<Routes.PremierLancement> { PremierLancementRoute(onTermine) }
}

@Composable
fun PremierLancementRoute(
    onTermine: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PremierLancementViewModel = hiltViewModel(),
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val termine by rememberUpdatedState(onTermine)

    // Le retour système remonte d'une étape, jamais jusqu'à l'âge
    BackHandler(enabled = etat.peutRevenir, onBack = viewModel::revenir)
    LaunchedEffect(etat.termine) { if (etat.termine) termine() }

    PremierLancementEcran(
        etat = etat,
        onAge = viewModel::repondreAge,
        onRegime = viewModel::choisirRegime,
        onEviction = viewModel::basculerEviction,
        onEquipement = viewModel::basculerEquipement,
        onBoissons = viewModel::choisirBoissons,
        onContinuer = viewModel::continuer,
        onPasser = viewModel::passer,
        onRevenir = viewModel::revenir,
        modifier = modifier,
    )
}

@Composable
fun PremierLancementEcran(
    etat: EtatPremierLancement,
    onAge: (majeur: Boolean) -> Unit,
    onRegime: (Regime) -> Unit,
    onEviction: (Regime) -> Unit,
    onEquipement: (Equipement) -> Unit,
    onBoissons: (PreferenceBoissons) -> Unit,
    onContinuer: () -> Unit,
    onPasser: () -> Unit,
    onRevenir: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = etat.etape == Etape.Age,
        modifier = modifier.fillMaxSize().background(TableTheme.couleurs.fond),
        transitionSpec = { fadeIn(tween(220, delayMillis = 90)) togetherWith fadeOut(tween(90)) },
        label = "age",
    ) { age ->
        if (age) {
            EcranAge(onReponse = onAge)
        } else {
            EcranPreferences(etat, onRegime, onEviction, onEquipement, onBoissons, onContinuer, onPasser, onRevenir)
        }
    }
}

@ThemePreviews
@Composable
private fun ApercuAge() = Apercu(EtatPremierLancement())

@ThemePreviews
@Composable
private fun ApercuRegime() = Apercu(EtatPremierLancement(Etape.Regime, Majorite.Majeur, regimes = setOf(Regime.Vegetarien)))

@ThemePreviews
@Composable
private fun ApercuEvictions() = Apercu(
    EtatPremierLancement(Etape.Evictions, Majorite.Majeur, regimes = setOf(Regime.Vegetarien, Regime.SansGluten)),
)

@ThemePreviews
@Composable
private fun ApercuMateriel() = Apercu(
    EtatPremierLancement(Etape.Materiel, Majorite.Majeur, equipements = setOf(Equipement.Plaques, Equipement.Four, Equipement.Mixeur)),
)

@ThemePreviews
@Composable
private fun ApercuBoissons() = Apercu(
    EtatPremierLancement(Etape.Boissons, Majorite.Majeur, boissons = PreferenceBoissons.VinsEtCocktails),
)

@ThemePreviews
@Composable
private fun ApercuBoissonsMineur() = Apercu(EtatPremierLancement(Etape.Boissons, Majorite.Mineur))

@Composable
private fun Apercu(etat: EtatPremierLancement) = TableTheme {
    PremierLancementEcran(etat, {}, {}, {}, {}, {}, {}, {}, {})
}
