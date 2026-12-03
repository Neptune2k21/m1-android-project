package com.example.m1_android_project.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.m1_android_project.core.designsystem.composant.BoutonRetour
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.navigation.photoPartagee
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.ui.ArdoiseErreur
import com.example.m1_android_project.core.ui.ChargementDiffere


/** Cadre partagé des fiches : la photo reste fixe et la feuille passe par-dessus. */
@Composable
fun <T : Any> CadreFiche(
    id: String,
    etat: UiState<T>,
    photo: String?,
    titre: String?,
    onRetour: () -> Unit,
    onReessayer: () -> Unit,
    modifier: Modifier = Modifier,
    hauteurPhoto: androidx.compose.ui.unit.Dp = HauteurPhoto,
    contenu: @Composable (T, AppError?) -> Unit,
) {
    // Fond plein : pendant le retour prédictif la fiche rétrécit au-dessus de la carte
    BoxWithConstraints(modifier.fillMaxSize().background(TableTheme.couleurs.fond)) {
        val hauteurEcran = maxHeight
        // Présente dès l'ouverture pour que la photo de la carte grandisse jusqu'ici
        Box(
            Modifier
                .photoPartagee(id)
                .fillMaxWidth()
                .height(hauteurPhoto)
                .background(TableTheme.couleurs.teinteAccent),
        ) {
            AsyncImage(model = photo, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        val defilement = rememberScrollState()
        val debutFeuille = with(LocalDensity.current) { (hauteurPhoto - Chevauchement).roundToPx() }
        val feuilleEnHaut by remember(debutFeuille) { derivedStateOf { defilement.value >= debutFeuille } }

        Column(Modifier.fillMaxSize().verticalScroll(defilement)) {
            Spacer(Modifier.height(hauteurPhoto - Chevauchement))
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = hauteurEcran - hauteurPhoto + Chevauchement)
                    .background(TableTheme.couleurs.fond, TableTheme.formes.feuille),
            ) {
                AnimatedContent(
                    targetState = etat,
                    contentKey = { it::class },
                    transitionSpec = { fadeIn(tween(220, delayMillis = 90)) togetherWith fadeOut(tween(90)) },
                    label = "fiche",
                ) { courant ->
                    when (courant) {
                        UiState.Chargement -> ChargementDiffere(Modifier.fillMaxWidth().padding(vertical = HauteurAttente))
                        is UiState.Erreur -> ArdoiseErreur(courant.cause, onReessayer, Modifier.padding(TableTheme.espacements.marge))
                        is UiState.Contenu -> contenu(courant.donnees, courant.erreur)
                    }
                }
            }
        }
        // La feuille arrivée en haut, le titre prend place à côté du retour
        AnimatedVisibility(feuilleEnHaut && titre != null, enter = fadeIn(), exit = fadeOut()) {
            BarreTitre(titre.orEmpty())
        }
        BoutonRetour(onRetour, Modifier.padding(TableTheme.espacements.s))
    }
}

@Composable
private fun BarreTitre(titre: String) {
    Column(Modifier.fillMaxWidth().background(TableTheme.couleurs.fond)) {
        Text(
            titre,
            modifier = Modifier
                .fillMaxWidth()
                // Même centre que le bouton retour posé par-dessus
                .padding(vertical = TableTheme.espacements.s)
                .heightIn(min = TableTheme.espacements.cibleTactile)
                .padding(start = TableTheme.espacements.cibleTactile + TableTheme.espacements.m, end = TableTheme.espacements.marge)
                .wrapContentHeight(),
            style = TableTheme.typo.valeur,
            color = TableTheme.couleurs.texte,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HorizontalDivider(thickness = TableTheme.espacements.filet, color = TableTheme.couleurs.filet)
    }
}

private val HauteurPhoto = 300.dp
private val Chevauchement = 28.dp
private val HauteurAttente = 64.dp
