package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.example.m1_android_project.core.designsystem.theme.TableTheme

/** Titre d'écran dont un passage passe en vert ->comme Table complète */
@Composable
internal fun TitreAccentue(
    texte: String,
    accent: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TableTheme.typo.titre,
) {
    val couleur = TableTheme.couleurs.action
    val titre = remember(texte, accent, couleur) {
        buildAnnotatedString {
            append(texte)
            val debut = texte.indexOf(accent)
            if (accent.isNotEmpty() && debut >= 0) addStyle(SpanStyle(color = couleur), debut, debut + accent.length)
        }
    }
    Text(
        text = titre,
        modifier = modifier.semantics { heading() },
        style = style,
        color = TableTheme.couleurs.texte,
    )
}
