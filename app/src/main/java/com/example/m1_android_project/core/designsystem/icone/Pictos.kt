package com.example.m1_android_project.core.designsystem.icone

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.m1_android_project.core.designsystem.theme.Planche
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews

enum class Picto { Fleche, Retour, Plus, Moins, Minuteur, Panier }

/** Pictogramme fixe des boutons à la couleur du texte */
@Composable
fun Pictogramme(
    picto: Picto,
    modifier: Modifier = Modifier,
    couleur: Color = LocalContentColor.current,
) {
    Canvas(modifier.size(TailleIcone)) {
        grille {
            when (picto) {
                Picto.Fleche -> trait(Fleche, couleur)
                Picto.Retour -> trait(Retour, couleur)
                Picto.Plus -> trait(Plus, couleur)
                Picto.Moins -> trait(Moins, couleur)
                Picto.Minuteur -> {
                    drawCircle(couleur, 7.25f, Offset(12f, 13.75f), style = Stroke(Trait))
                    trait(Remontoir, couleur)
                }
                Picto.Panier -> {
                    trait(Anse, couleur)
                    trait(Cabas, couleur)
                }
            }
        }
    }
}

private val Fleche = chemin("M5 12H19M13.5 6.5L19 12L13.5 17.5")
private val Retour = chemin("M14.5 6L8.5 12L14.5 18")
private val Plus = chemin("M12 5.5V18.5M5.5 12H18.5")
private val Moins = chemin("M5.5 12H18.5")
private val Remontoir = chemin("M10 2.75H14M12 2.75V6.5M12 13.75V10M17.4 7.6L18.6 6.4")

@ThemePreviews
@Composable
private fun ApercuPictos() = Planche {
    Row(horizontalArrangement = Arrangement.spacedBy(TableTheme.espacements.l)) {
        Picto.entries.forEach { Pictogramme(it) }
    }
}
