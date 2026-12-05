package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.core.designsystem.theme.Planche
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.designsystem.theme.animationsCoupees

/** Choix exclusifs côte à côte : la pastille glisse jusqu'au choix touché */
@Composable
fun Selecteur(
    options: List<String>,
    selection: Int,
    onSelection: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val couleurs = TableTheme.couleurs
    val espacements = TableTheme.espacements
    val position by animateFloatAsState(
        targetValue = selection.toFloat(),
        animationSpec = if (animationsCoupees()) spring(stiffness = Spring.StiffnessHigh) else spring(0.75f, 420f),
        label = "pastille",
    )
    val pastille = couleurs.texte

    Row(
        modifier = modifier
            .width(IntrinsicSize.Max)
            .height(espacements.cibleTactile)
            .border(espacements.filet, couleurs.filet, TableTheme.formes.badge)
            .padding(Retrait)
            .drawBehind {
                val largeur = size.width / options.size
                drawRoundRect(pastille, Offset(largeur * position, 0f), Size(largeur, size.height), CornerRadius(size.height / 2))
            }
            .selectableGroup(),
    ) {
        options.forEachIndexed { index, option ->
            val choisi = index == selection
            val texte by animateColorAsState(if (choisi) couleurs.fond else couleurs.texte, label = "texte")
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(
                        selected = choisi,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelection(index) },
                    )
                    .padding(horizontal = espacements.l),
                contentAlignment = Alignment.Center,
            ) {
                Text(option, color = texte, style = TableTheme.typo.action, textAlign = TextAlign.Center, maxLines = 1)
            }
        }
    }
}

private val Retrait = 4.dp

@ThemePreviews
@Composable
private fun ApercuSelecteur() = Planche {
    Selecteur(listOf("Avec alcool", "Sans alcool"), selection = 0, onSelection = {})
    Selecteur(listOf("Avec alcool", "Sans alcool"), selection = 1, onSelection = {})
}
