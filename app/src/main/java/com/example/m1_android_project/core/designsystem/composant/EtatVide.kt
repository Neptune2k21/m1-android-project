package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.m1_android_project.core.designsystem.theme.Planche
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews

/** Liste vide ->la table vide, une rubrique, un titre, un texte et l'action qui la remplit */
@Composable
fun EtatVide(
    rubrique: String,
    titre: String,
    texte: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: () -> Unit = {},
    illustration: (@Composable () -> Unit)? = { TableVide() },
) {
    val espacements = TableTheme.espacements

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(espacements.l),
    ) {
        illustration?.invoke()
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
