package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.theme.Planche
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews

/** Liste vide ->la carte blanche, une rubrique, un titre, un texte et l'action qui la remplit */
@Composable
fun EtatVide(
    rubrique: String,
    titre: String,
    texte: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: () -> Unit = {},
    illustration: Painter? = painterResource(R.drawable.illustration_etat_carte_blanche),
) {
    val espacements = TableTheme.espacements

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(espacements.l),
    ) {
        if (illustration != null) Image(illustration, contentDescription = null, modifier = Modifier.size(TailleIllustration))
        Column {
            Rubrique(rubrique)
            Text(
                text = titre,
                modifier = Modifier.padding(top = espacements.m).semantics { heading() },
                style = TableTheme.typo.section,
                color = TableTheme.couleurs.texte,
            )
            Text(
                text = texte,
                modifier = Modifier.padding(top = espacements.s),
                style = TableTheme.typo.corps,
                color = TableTheme.couleurs.texteSecondaire,
            )
        }
        if (action != null) BoutonSecondaire(action, onClick = onAction)
    }
}

private val TailleIllustration = 112.dp

@ThemePreviews
@Composable
private fun ApercuEtatVide() = Planche {
    EtatVide(
        rubrique = "Vos favoris",
        titre = "La carte est encore blanche.",
        texte = "Touchez le cœur d'un plat pour l'inscrire ici.",
        action = "Voir la carte du jour",
    )
}
