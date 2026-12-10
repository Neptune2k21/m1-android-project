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

enum class Picto { Fleche, Retour, Plus, Moins, Minuteur, Panier, Fermer, Pause, Lecture, Soleil }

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
                Picto.Fermer -> trait(Fermer, couleur)
                Picto.Pause -> {
                    trait(PauseGauche, couleur)
                    trait(PauseDroite, couleur)
                }
                Picto.Lecture -> trait(Lecture, couleur)
                Picto.Soleil -> {
                    drawCircle(couleur, 3.5f, Offset(12f, 12f), style = Stroke(Trait))
                    trait(RayonsSoleil, couleur)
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
private val Fermer = chemin("M6 6L18 18M18 6L6 18")
private val PauseGauche = chemin("M8 5V19")
private val PauseDroite = chemin("M16 5V19")
private val Lecture = chemin("M8 5L18 12L8 19Z")
private val RayonsSoleil = chemin("M12 2V5M12 19V22M2 12H5M19 12H22M4.9 4.9L7 7M17 17L19.1 19.1M19.1 4.9L17 7M7 17L4.9 19.1")

@ThemePreviews
@Composable
private fun ApercuPictos() = Planche {
    Row(horizontalArrangement = Arrangement.spacedBy(TableTheme.espacements.l)) {
        Picto.entries.forEach { Pictogramme(it) }
    }
}
