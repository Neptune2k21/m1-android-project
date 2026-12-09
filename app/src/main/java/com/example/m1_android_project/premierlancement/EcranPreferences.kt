package com.example.m1_android_project.premierlancement

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.BoutonIcone
import com.example.m1_android_project.core.designsystem.composant.BoutonPrincipal
import com.example.m1_android_project.core.designsystem.composant.BoutonTexte
import com.example.m1_android_project.core.designsystem.composant.EtapesNumerotees
import com.example.m1_android_project.core.designsystem.icone.Picto
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.ui.EtapeRegime
import com.example.m1_android_project.core.ui.EtapeEvictions
import com.example.m1_android_project.core.ui.EtapeMateriel
import com.example.m1_android_project.core.ui.EtapeBoissons

/** Écrans 8 à 10 ->le fil des étapes reste en place, seul le contenu glisse */
@Composable
internal fun EcranPreferences(
    etat: EtatPremierLancement,
    onRegime: (Regime) -> Unit,
    onEviction: (Regime) -> Unit,
    onEquipement: (Equipement) -> Unit,
    onBoissons: (PreferenceBoissons) -> Unit,
    onContinuer: () -> Unit,
    onPasser: () -> Unit,
    onRevenir: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val espacements = TableTheme.espacements
    val etapes = listOf(
        stringResource(R.string.etape_regime),
        stringResource(R.string.etape_materiel),
        stringResource(R.string.etape_boissons),
    )
    // Le régime tient sur deux pages ->1/2 puis 2/2 sous la même étape
    val (active, partie) = when (etat.etape) {
        Etape.Age, Etape.Regime -> 0 to 1
        Etape.Evictions -> 0 to 2
        Etape.Materiel -> 1 to 1
        Etape.Boissons -> 2 to 1
    }

    Column(modifier.fillMaxSize()) {
        EtapesNumerotees(
            etapes = etapes,
            active = active,
            modifier = Modifier.padding(horizontal = espacements.marge).padding(top = espacements.xl),
            partie = partie,
            parties = if (active == 0) 2 else 1,
        )
        AnimatedContent(
            targetState = etat.etape,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                // Vers la droite en avançant, vers la gauche en revenant
                val sens = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(280)) { it / 8 * sens } + fadeIn(tween(220, delayMillis = 60))) togetherWith
                    (slideOutHorizontally(tween(280)) { -it / 8 * sens } + fadeOut(tween(120)))
            },
            label = "etape",
        ) { etape ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = espacements.marge)
                    .padding(top = espacements.xl, bottom = espacements.l),
            ) {
                when (etape) {
                    Etape.Age, Etape.Regime -> EtapeRegime(etat.regimes, onRegime)
                    Etape.Evictions -> EtapeEvictions(etat.regimes, onEviction)
                    Etape.Materiel -> EtapeMateriel(etat.equipements, onEquipement)
                    Etape.Boissons -> EtapeBoissons(etat.boissons, etat.mineur, onBoissons)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(espacements.marge),
            horizontalArrangement = Arrangement.spacedBy(espacements.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (etat.peutRevenir) {
                BoutonIcone(Picto.Retour, stringResource(R.string.etape_precedente), onRevenir, actif = !etat.enregistrement)
            } else {
                BoutonTexte(stringResource(R.string.passer), onPasser)
            }
            BoutonPrincipal(
                texte = stringResource(if (etat.etape == Etape.Boissons) R.string.dresser_ma_table else R.string.continuer),
                onClick = onContinuer,
                modifier = Modifier.weight(1f),
                fleche = true,
                actif = !etat.enregistrement,
            )
        }
    }
}
