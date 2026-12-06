package com.example.m1_android_project.accords

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.CoteSet
import com.example.m1_android_project.core.designsystem.composant.EmplacementCouteau
import com.example.m1_android_project.core.designsystem.composant.EmplacementFourchette
import com.example.m1_android_project.core.designsystem.composant.PastilleNumero
import com.example.m1_android_project.core.designsystem.composant.nappe
import com.example.m1_android_project.core.designsystem.composant.nappeDuTheme
import com.example.m1_android_project.core.designsystem.composant.poserAPlat
import com.example.m1_android_project.core.designsystem.theme.animationsCoupees
import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.ElementCarte
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.navigation.photoPartagee
import com.example.m1_android_project.core.state.servie
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Le set vu de dessus comme au chargement, mais servi : chaque place reçoit le vrai plat, verre ou dessert */
@Composable
internal fun TableIllustree(
    table: TableDressee,
    onPlat: () -> Unit,
    onVerre: () -> Unit,
    onCocktail: () -> Unit,
    onDessert: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nappe = nappeDuTheme()
    val fourchette = painterResource(R.drawable.illustration_table_fourchette)
    val couteau = painterResource(R.drawable.illustration_table_couteau)

    // TalkBack lit la liste en dessous : la table n'est qu'une image
    BoxWithConstraints(modifier.fillMaxWidth().aspectRatio(1f).clearAndSetSemantics {}) {
        val k = constraints.maxWidth / CoteSet
        Canvas(Modifier.fillMaxSize()) {
            nappe(nappe, k) {
                poserAPlat(fourchette, EmplacementFourchette, k, nappe.ombre)
                poserAPlat(couteau, EmplacementCouteau, k, nappe.ombre)
                cuillere(k, nappe.ombre)
            }
        }
        Couvert(Assiette, k, nappe.ombre, Vaisselle.Assiette, servi = table.plat, rang = 0, onClick = onPlat)
        Couvert(Dessert, k, nappe.ombre, Vaisselle.Assiette, servi = table.dessert.servie(), rang = 3, onClick = onDessert)
        Couvert(Vin, k, nappe.ombre, Vaisselle.Verre, servi = table.verre.servie(), rang = 1, onClick = onVerre)
        Couvert(Cocktail, k, nappe.ombre, Vaisselle.Verre, servi = table.cocktail.servie(), rang = 2, onClick = onCocktail)
        listOf(Assiette to 1, Vin to 2, Cocktail to 3, Dessert to 4).forEach { (pose, numero) ->
            val centre = pose.pastille * k
            PastilleNumero(numero, Modifier.centreEn(centre))
        }
    }
}

private enum class Vaisselle { Assiette, Verre }

/** Centre et rayon en unités du set, et où poser le numéro */
private class Pose(val centre: Offset, val rayon: Float, angle: Float, distance: Float) {
    val pastille = centre + Offset(cos(angle.radians()), sin(angle.radians())) * rayon * distance
}

private fun Float.radians() = this * Math.PI.toFloat() / 180f

@Composable
private fun Couvert(
    pose: Pose,
    k: Float,
    ombre: Color,
    vaisselle: Vaisselle,
    servi: ElementCarte?,
    rang: Int,
    onClick: () -> Unit,
) {
    val densite = LocalDensity.current
    val cote = with(densite) { (2 * pose.rayon * k).toDp() }
    val interactions = remember { MutableInteractionSource() }
    val presse by interactions.collectIsPressedAsState()
    val appui by animateFloatAsState(if (presse) 0.95f else 1f, spring(0.6f, 600f), label = "appui")

    Box(
        modifier = Modifier
            .offset { IntOffset(((pose.centre.x - pose.rayon) * k).roundToInt(), ((pose.centre.y - pose.rayon) * k).roundToInt()) }
            .size(cote)
            .graphicsLayer {
                scaleX = appui
                scaleY = appui
            }
            .drawBehind {
                when (vaisselle) {
                    Vaisselle.Assiette -> assiette(k, ombre)
                    Vaisselle.Verre -> verre(k, ombre)
                }
            }
            .clickable(interactionSource = interactions, indication = null, enabled = servi != null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (servi != null) Contenu(servi, vaisselle, rang)
    }
}

/** Le plat tombe dans l'assiette, le vin se verse : il arrive d'un peu plus haut et se pose */
@Composable
private fun Contenu(servi: ElementCarte, vaisselle: Vaisselle, rang: Int) {
    val immobile = animationsCoupees()
    val arrivee = remember(servi.id) { Animatable(if (immobile) 1f else 0f) }
    LaunchedEffect(servi.id) {
        arrivee.animateTo(1f, tween(DureeArrivee, delayMillis = rang * DecalageArrivee))
    }
    val part = if (vaisselle == Vaisselle.Assiette) PartPhotoAssiette else PartBoisson
    val modifier = Modifier
        .fillMaxSize(part)
        .graphicsLayer {
            val echelle = 1f + 0.25f * (1f - arrivee.value)
            scaleX = echelle
            scaleY = echelle
            alpha = (arrivee.value * 3f).coerceAtMost(1f)
        }

    if (servi is Vin) {
        Canvas(modifier) { vin(servi.couleur) }
    } else {
        Box(modifier.photoPartagee(servi.id).clip(CircleShape)) {
            AsyncImage(
                model = servi.photoUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            // Le reflet du verre passe sur la photo
            if (vaisselle == Vaisselle.Verre) Canvas(Modifier.fillMaxSize()) { reflet(1f) }
        }
    }
}

private fun Modifier.centreEn(centre: Offset): Modifier = offset {
    val demi = TaillePastille.roundToPx() / 2
    IntOffset(centre.x.roundToInt() - demi, centre.y.roundToInt() - demi)
}.size(TaillePastille)

/** L'assiette du splash : bord blanc, filet, puis le creux qui reçoit le plat */
private fun DrawScope.assiette(k: Float, ombre: Color) {
    val r = size.minDimension / 2
    drawCircle(ombre, r, center + Offset(4f, 10f) * k)
    drawCircle(Porcelaine, r)
    drawCircle(Filet, r * 0.71f, style = Stroke(1.5f * k))
    drawCircle(Creux, r * 0.70f)
}

/** Le verre vu de dessus, vide tant que rien n'est servi */
private fun DrawScope.verre(k: Float, ombre: Color) {
    val r = size.minDimension / 2
    drawCircle(ombre, r, center + Offset(3f, 9f) * k)
    drawCircle(Cristal, r)
    drawCircle(BordCristal, r, style = Stroke(1.5f * k))
    drawCircle(Creux, r * PartBoisson)
}

/** La robe vue de dessus : plus sombre au centre, un ménisque clair et le reflet */
private fun DrawScope.vin(couleur: CouleurVin) {
    val (clair, fonce) = Robes.getValue(couleur)
    val r = size.minDimension / 2
    drawCircle(Brush.radialGradient(listOf(fonce, clair), center, r), r)
    drawCircle(Color.White.copy(alpha = 0.28f), r * 0.93f, style = Stroke(r * 0.08f))
    if (couleur == CouleurVin.Effervescent) {
        listOf(Offset(-0.35f, 0.2f), Offset(0.1f, 0.45f), Offset(0.4f, -0.1f), Offset(-0.1f, -0.3f), Offset(0.25f, 0.15f))
            .forEach { drawCircle(Color.White.copy(alpha = 0.7f), r * 0.06f, center + it * r) }
    }
    reflet(1f)
}

private fun DrawScope.reflet(opacite: Float) {
    val r = size.minDimension / 2
    drawArc(
        color = Color.White.copy(alpha = 0.75f * opacite),
        startAngle = 200f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(r * 0.12f, r * 0.12f),
        size = Size(r * 1.76f, r * 1.76f),
        style = Stroke(r * 0.07f, cap = StrokeCap.Round),
    )
}

/** La cuillère à dessert couchée au-dessus de l'assiette */
private fun DrawScope.cuillere(k: Float, ombre: Color) {
    fun corps(couleur: Color, contour: Color?) {
        drawRoundRect(couleur, Offset(152f, 67f) * k, Size(76f, 6f) * k, CornerRadius(3f * k))
        drawOval(couleur, Offset(224f, 61f) * k, Size(28f, 18f) * k)
        if (contour != null) drawOval(contour, Offset(224f, 61f) * k, Size(28f, 18f) * k, style = Stroke(1f * k))
    }
    translate(3f * k, 7f * k) { corps(ombre, null) }
    corps(Couverts, BordCouverts)
    drawOval(Color.White.copy(alpha = 0.45f), Offset(230f, 64f) * k, Size(10f, 5f) * k)
}

// Couleurs des SVG de la table ->illustration et non rôles du thème
private val Porcelaine = Color(0xFFFFFFFF)
private val Filet = Color(0xFFE3E8E4)
private val Creux = Color(0xFFF6F8F6)
private val Cristal = Color(0xFFE8F0EB)
private val BordCristal = Color(0xFFC5D3CA)
private val Couverts = Color(0xFFAEBCB3)
private val BordCouverts = Color(0xFF8C9B92)
private val Robes = mapOf(
    CouleurVin.Rouge to (Color(0xFF8E2A3B) to Color(0xFF4A0F1C)),
    CouleurVin.Blanc to (Color(0xFFF6E7A6) to Color(0xFFE2C25E)),
    CouleurVin.Rose to (Color(0xFFF8C1C1) to Color(0xFFE58A93)),
    CouleurVin.Effervescent to (Color(0xFFFAEFC4) to Color(0xFFEBD27A)),
)

// Places du set de 380, alignées sur les objets du chargement
private val Assiette = Pose(Offset(201f, 227f), 107f, angle = 135f, distance = 0.8f)
private val Dessert = Pose(Offset(98f, 82f), 47f, angle = 45f, distance = 0.95f)
private val Vin = Pose(Offset(298f, 66f), 36f, angle = 225f, distance = 1f)
private val Cocktail = Pose(Offset(334f, 154f), 31f, angle = 180f, distance = 1.05f)

private const val PartPhotoAssiette = 0.66f
private const val PartBoisson = 0.81f
private const val DureeArrivee = 520
private const val DecalageArrivee = 110
private val TaillePastille = 24.dp
