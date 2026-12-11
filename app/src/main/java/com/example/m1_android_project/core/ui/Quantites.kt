package com.example.m1_android_project.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.langueDesTextes
import com.example.m1_android_project.core.model.Quantite
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

/** 250 g, 1 ½ tasse, au goût ->comme on l'écrit en cuisine. Le texte libre de l'API reste tel quel */
@Composable
fun texteQuantite(quantite: Quantite): String =
    when (quantite) {
        is Quantite.Numerique -> {
            val nombre = nombreLisible(quantite.valeur, quantite.unite, langueDesTextes())
            when (quantite.unite) {
                "cup" -> stringResource(
                    if (quantite.valeur.estUn()) R.string.unite_tasse_singulier else R.string.unite_tasse_pluriel,
                    nombre,
                )
                "piece" -> stringResource(
                    if (quantite.valeur.estUn()) R.string.unite_piece_singulier else R.string.unite_piece_pluriel,
                    nombre,
                )
                "bottle" -> stringResource(
                    if (quantite.valeur.estUn()) R.string.unite_bouteille_singulier else R.string.unite_bouteille_pluriel,
                    nombre,
                )
                null -> nombre
                else -> listOf(nombre, libelleUnite(quantite.unite)).joinToString("\u00A0")
            }
        }
        is Quantite.Libre -> quantite.texte
        Quantite.NonRenseignee -> ""
    }

/** Arrondi d'usage ->262 g plutôt que 262,5 g et 1 ½ tasse plutôt que 1,5 */
internal fun nombreLisible(valeur: BigDecimal, unite: String?, langue: Locale): String {
    val format = NumberFormat.getNumberInstance(langue).apply { roundingMode = RoundingMode.HALF_UP }
    if (unite in Metriques) {
        format.maximumFractionDigits = if (valeur >= Dix) 0 else 1
        return format.format(valeur.setScale(format.maximumFractionDigits, RoundingMode.HALF_UP))
    }
    val entier = valeur.setScale(0, RoundingMode.DOWN)
    val fraction = Fractions.entries.firstOrNull { (it.key - (valeur - entier)).abs() < Tolerance }?.value
    if (fraction != null) {
        return if (entier.signum() == 0) fraction else "${format.format(entier)}\u00A0$fraction"
    }
    format.maximumFractionDigits = 2
    return format.format(valeur)
}

// Seules les unités inventées par le modèle se traduisent, bunch ou clove viennent de l'API
@Composable
private fun libelleUnite(unite: String): String =
    when (unite) {
        "tsp" -> stringResource(R.string.unite_cuillere_cafe)
        "tbsp" -> stringResource(R.string.unite_cuillere_soupe)
        else -> unite
    }

private fun BigDecimal.estUn(): Boolean = compareTo(BigDecimal.ONE) == 0

private val Metriques = setOf("g", "kg", "mg", "ml", "cl", "dl", "l")
private val Dix = BigDecimal.TEN
private val Tolerance = BigDecimal("0.02")
private val Fractions = mapOf(
    BigDecimal("0.25") to "¼",
    BigDecimal("0.3333") to "⅓",
    BigDecimal("0.5") to "½",
    BigDecimal("0.6667") to "⅔",
    BigDecimal("0.75") to "¾",
)
