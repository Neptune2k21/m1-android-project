package com.example.m1_android_project.core.designsystem.composant

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.icone.Rebond
import com.example.m1_android_project.core.designsystem.icone.cles
import com.example.m1_android_project.core.designsystem.icone.entre
import com.example.m1_android_project.core.designsystem.theme.Planche
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.designsystem.theme.animationsCoupees
import kotlin.math.PI
import kotlin.math.sin

/** Tant que ça charge la table se dresse objet par objet puis on débarrasse */
@Composable
fun ChargementTable(modifier: Modifier = Modifier) {
    val texte = stringResource(R.string.chargement_table)
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TableTheme.espacements.l),
    ) {
        TableQuiSeDresse(Modifier.size(TailleTable))
        Text(texte.uppercase(), style = TableTheme.typo.rubrique, color = TableTheme.couleurs.texteSecondaire)
    }
}

@Composable
private fun TableQuiSeDresse(modifier: Modifier) {
    // Animations coupées par le système -> la table reste dressée
    val immobile = animationsCoupees()
    val temps by rememberInfiniteTransition(label = "table").animateFloat(
        initialValue = 0f,
        targetValue = Boucle,
        animationSpec = infiniteRepeatable(tween(Boucle.toInt(), easing = LinearEasing)),
        label = "temps",
    )
    val peintres = Objets.map { painterResource(it.dessin) }
    val feuille = painterResource(R.drawable.illustration_table_feuille)
    val nappe = nappeDuTheme()
    val etincelle = TableTheme.couleurs.action

    Canvas(modifier) {
        val t = if (immobile) TableDressee else temps
        val k = size.minDimension / CoteSet
        val ombre = ColorFilter.tint(nappe.ombre)

        nappe(nappe, k) {
            Objets.forEachIndexed { i, objet ->
                val pose = objet.pose(t, Debarras + (Objets.size - i) * Decalage) ?: return@forEachIndexed
                poser(peintres[i], objet.coin, objet.taille, objet.pivot, pose, objet.ombre, k, ombre)
            }
            val vol = vol(t) ?: return@nappe
            poser(feuille, CoinFeuille, TailleFeuille, PivotFeuille, vol, Offset(2f, 4f), k, ombre)
            etincelles(t, etincelle, k)
        }
    }
}

/** Ce qu'il faut pour dessiner un objet à un instant */
private class Pose(
    val decalage: Offset = Offset.Zero,
    val echelle: Float = 1f,
    val rotation: Float = 0f,
    val opacite: Float = 1f,
    /** 0 posé sur la table, 1 tout en haut */
    val hauteur: Float = 0f,
)

private class Objet(
    @DrawableRes val dessin: Int,
    /** Coin haut gauche sur la nappe */
    val coin: Offset,
    /** viewBox du SVG */
    val taille: Size,
    /** Centre de l'objet dans son dessin */
    val pivot: Offset,
    /** Décalage de l'ombre une fois posé */
    val ombre: Offset,
    val arrivee: Float,
    /** Inclinaison au lâcher en degrés */
    val penche: Float,
) {
    /** null avant l'arrivée et après le débarras */
    fun pose(t: Float, depart: Float): Pose? = when {
        t < arrivee || t >= depart + DureeDebarras -> null
        t < arrivee + DureeChute -> chute((t - arrivee) / DureeChute, penche)
        t < depart -> Pose()
        else -> leve((t - depart) / DureeDebarras)
    }
}

/** Lâché d'un peu plus haut il grossit et son ombre s'écarte puis il se tasse en se posant */
private fun chute(p: Float, penche: Float): Pose {
    val hauteur = 1f - p.entre(0f, 0.72f, FastOutLinearInEasing)
    val tasse = cles(p, 0f to 0f, 0.72f to 0f, 0.84f to 1f, 1f to 0f)
    return Pose(
        echelle = 1f + 0.3f * hauteur - 0.04f * tasse,
        rotation = penche * hauteur,
        opacite = p.entre(0f, 0.2f, LinearEasing),
        hauteur = hauteur,
    )
}

/** On débarrasse : l'objet gonfle un peu puis disparaît avec son ombre */
private fun leve(q: Float, rotation: Float = 0f): Pose = Pose(
    echelle = cles(q, 0f to 1f, 0.3f to 1.06f, 1f to 0f),
    rotation = rotation,
    opacite = 1f - q.entre(0.7f, 1f, LinearEasing),
)

/** La feuille virevolte en travers de la table et se pose sur le plat */
private fun vol(t: Float): Pose? {
    if (t < ArriveeFeuille || t >= Debarras + DureeDebarras) return null
    if (t >= Debarras) return leve((t - Debarras) / DureeDebarras, RotationFeuille)
    val p = ((t - ArriveeFeuille) / DureeVol).coerceAtMost(1f)
    val hauteur = 1f - FastOutSlowInEasing.transform(p)
    val balancier = sin(2f * PI.toFloat() * 1.25f * p)
    return Pose(
        decalage = Offset(-70f * hauteur + 18f * balancier * hauteur, -60f * hauteur),
        echelle = 1f + 0.6f * hauteur,
        rotation = RotationFeuille + 55f * balancier * hauteur,
        opacite = p.entre(0f, 0.2f, LinearEasing),
        hauteur = hauteur,
    )
}

private fun DrawScope.poser(
    peintre: Painter,
    coin: Offset,
    tailleDessin: Size,
    pivot: Offset,
    pose: Pose,
    ombreAuRepos: Offset,
    k: Float,
    ombre: ColorFilter,
) {
    val taille = tailleDessin * k
    // Plus l'objet est haut plus son ombre s'écarte et pâlit
    val ombreDecalee = ombreAuRepos + EcartOmbre * pose.hauteur
    dessiner(peintre, coin + pose.decalage + ombreDecalee, pivot, pose.echelle.coerceAtMost(1f), pose.rotation, pose.opacite * (1f - 0.6f * pose.hauteur), taille, k, ombre)
    dessiner(peintre, coin + pose.decalage, pivot, pose.echelle, pose.rotation, pose.opacite, taille, k, null)
}

private fun DrawScope.dessiner(
    peintre: Painter,
    coin: Offset,
    pivot: Offset,
    echelle: Float,
    rotation: Float,
    opacite: Float,
    taille: Size,
    k: Float,
    filtre: ColorFilter?,
) {
    if (opacite <= 0f) return
    withTransform({
        translate(coin.x * k, coin.y * k)
        rotate(rotation, pivot * k)
        scale(echelle, echelle, pivot * k)
    }) {
        with(peintre) { draw(taille, opacite, filtre) }
    }
}

/** Trois traits qui jaillissent quand la feuille se pose comme sur l'accent du splash */
private fun DrawScope.etincelles(t: Float, couleur: Color, k: Float) {
    // La feuille paraît posée avant la fin de sa course
    val e = (t - (ArriveeFeuille + 0.72f * DureeVol)) / DureeEtincelles
    if (e <= 0f || e >= 1f) return
    val ecart = cles(e, 0f to 0.7f, 0.5f to 1.4f, 1f to 1.6f)
    val opacite = 1f - e.entre(0.6f, 1f)
    val taille = Rebond.transform(e.entre(0f, 0.5f)).coerceAtLeast(0f)
    val centre = (CoinFeuille + PivotFeuille + Offset(2f, -14f)) * k
    listOf(-48f to Offset(-12f, -11f), 0f to Offset(0f, -17f), 48f to Offset(12f, -11f)).forEach { (angle, position) ->
        val ici = centre + position * ecart * k
        rotate(angle, ici) {
            scale(taille, ici) {
                drawRoundRect(
                    couleur.copy(alpha = opacite),
                    ici - Offset(2f * k, 6f * k),
                    Size(4f * k, 12f * k),
                    CornerRadius(2f * k),
                )
            }
        }
    }
}

private val EcartOmbre = Offset(18f, 30f)

private val Objets = listOf(
    Objet(R.drawable.illustration_table_assiette, Offset(94f, 120f), Size(214f, 214f), Offset(107f, 107f), Offset(4f, 10f), 120f, 0f),
    Objet(R.drawable.illustration_table_fourchette, Offset(30f, 137f), Size(64f, 209f), Offset(32f, 113f), Offset(3f, 7f), 440f, -14f),
    Objet(R.drawable.illustration_table_couteau, Offset(330f, 135f), Size(19f, 211f), Offset(10f, 107f), Offset(3f, 7f), 700f, 12f),
    Objet(R.drawable.illustration_table_verre, Offset(268f, 40f), Size(81f, 76f), Offset(38f, 38f), Offset(3f, 9f), 960f, 0f),
    Objet(R.drawable.illustration_table_dessert, Offset(51f, 35f), Size(94f, 94f), Offset(47f, 47f), Offset(3f, 9f), 1220f, -10f),
)
private val CoinFeuille = Offset(209f, 190f)
private val TailleFeuille = Size(22f, 49f)
private val PivotFeuille = Offset(11f, 22f)
private const val RotationFeuille = 28.65f

// Temps en ms
private const val DureeChute = 480f
private const val ArriveeFeuille = 1520f
private const val DureeVol = 800f
private const val DureeEtincelles = 360f
private const val Debarras = 3150f
private const val Decalage = 40f
private const val DureeDebarras = 300f
private const val Boucle = 3750f
private const val TableDressee = 2900f

private val TailleTable = 160.dp

@ThemePreviews
@Composable
private fun ApercuChargementTable() = Planche {
    ChargementTable()
}
