package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import com.example.m1_android_project.core.designsystem.theme.TableTheme

/** Le set vichy du splash, partagé par le chargement et la table dressée */
internal class Nappe(val toile: Color, val rayures: Color, val ourlet: Color, val couture: Color, val ombre: Color)

@Composable
internal fun nappeDuTheme(): Nappe = if (TableTheme.couleurs.fond.luminance() < 0.5f) NappeSombre else NappeClaire

/** Le set de table vichy avec son ourlet et sa couture */
internal inline fun DrawScope.nappe(nappe: Nappe, k: Float, objets: DrawScope.() -> Unit) {
    val coin = CornerRadius(ArrondiNappe * k)
    val forme = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, coin)) }
    clipPath(forme) {
        drawRect(nappe.toile)
        var x = DebutRayures
        while (x < CoteSet) {
            drawRect(nappe.rayures, Offset(x * k, 0f), Size(LargeurRayure * k, size.height))
            drawRect(nappe.rayures, Offset(0f, x * k), Size(size.width, LargeurRayure * k))
            x += PasRayures
        }
        val ourlet = LargeurOurlet * k
        drawRoundRect(
            nappe.ourlet,
            Offset(ourlet / 2, ourlet / 2),
            Size(size.width - ourlet, size.height - ourlet),
            CornerRadius((ArrondiNappe - LargeurOurlet / 2) * k),
            style = Stroke(ourlet),
        )
        val retrait = (LargeurOurlet + 5f) * k
        drawRoundRect(
            nappe.couture,
            Offset(retrait, retrait),
            Size(size.width - 2 * retrait, size.height - 2 * retrait),
            CornerRadius((ArrondiNappe - LargeurOurlet - 5f) * k),
            style = Stroke(1.5f * k, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * k, 5f * k))),
        )
        objets()
    }
}

/** Un objet posé à plat avec son ombre, en unités du set */
internal fun DrawScope.poserAPlat(peintre: Painter, emplacement: Emplacement, k: Float, ombre: Color) {
    val taille = emplacement.taille * k
    translate(emplacement.coin.x * k + emplacement.ombre.x * k, emplacement.coin.y * k + emplacement.ombre.y * k) {
        with(peintre) { draw(taille, colorFilter = ColorFilter.tint(ombre)) }
    }
    translate(emplacement.coin.x * k, emplacement.coin.y * k) {
        with(peintre) { draw(taille) }
    }
}

/** Coin haut gauche, viewBox du SVG et décalage de l'ombre une fois posé */
internal class Emplacement(val coin: Offset, val taille: Size, val ombre: Offset)

internal val EmplacementFourchette = Emplacement(Offset(30f, 137f), Size(64f, 209f), Offset(3f, 7f))
internal val EmplacementCouteau = Emplacement(Offset(330f, 135f), Size(19f, 211f), Offset(3f, 7f))

// Couleurs du splash ->illustration et non rôles du thème
internal val NappeClaire = Nappe(
    toile = Color(0xFFFFFFFF),
    rayures = Color(0x8C16764A),
    ourlet = Color(0xFF0E5C39),
    couture = Color(0xB3FFFFFF),
    ombre = Color(0x1A0F1F17),
)
internal val NappeSombre = Nappe(
    toile = Color(0xFF12201A),
    rayures = Color(0x995E1F2B),
    ourlet = Color(0xFF3A1219),
    couture = Color(0x59FFFFFF),
    ombre = Color(0x59000000),
)

// Coordonnées du splash ramenées sur un set de 380 de côté
internal const val CoteSet = 380f
internal const val ArrondiNappe = 28f
internal const val LargeurOurlet = 6f
internal const val LargeurRayure = 36f
internal const val PasRayures = 72f
internal const val DebutRayures = 3f
