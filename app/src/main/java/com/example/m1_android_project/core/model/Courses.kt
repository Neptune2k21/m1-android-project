package com.example.m1_android_project.core.model

import java.math.RoundingMode
import java.text.Normalizer
import java.util.Locale

/** Un ingrédient à acheter pour un plat, quantité pour les portions de base de la recette */
data class ArticleCourses(
    val nom: String,
    val quantite: Quantite = Quantite.NonRenseignee,
    val coche: Boolean = false,
    val id: Long = 0,
)

/** Un plat ajouté aux courses : le nombre de personnes recalcule ses quantités */
data class PlatCourses(
    val recetteId: String,
    val nom: String,
    val portionsBase: Int,
    val portions: Int,
    val articles: List<ArticleCourses>,
    val photoUrl: String? = null,
    val ajouteLe: Long = 0,
    val menuId: Long? = null,
) {
    val articlesAjustes: List<ArticleCourses>
        get() = articles.map { it.copy(quantite = it.quantite.mettreAEchelle(portionsBase, portions)) }
}

/** Une ligne de la liste : les articles qu'elle additionne, cochés ensemble */
data class LigneCourses(
    val nom: String,
    val quantite: Quantite,
    val coche: Boolean,
    val ids: List<Long>,
)

/** Toute la liste, plats confondus */
fun List<PlatCourses>.lignes(): List<LigneCourses> = regrouper(flatMap { it.articlesAjustes })

/** Un même ingrédient, dans la même unité et coché pareil, ne fait qu'une ligne */
fun regrouper(articles: List<ArticleCourses>): List<LigneCourses> {
    val lignes = mutableListOf<LigneCourses>()
    val cles = mutableListOf<String>()

    for (article in articles) {
        val cle = cleIngredient(article.nom)
        val fusion = lignes.indices.firstNotNullOfOrNull { index ->
            val ligne = lignes[index]
            if (cles[index] != cle || ligne.coche != article.coche) null
            else combiner(ligne.quantite, article.quantite)?.let { index to it }
        }
        if (fusion != null) {
            val (index, quantite) = fusion
            lignes[index] = lignes[index].let { it.copy(quantite = quantite, ids = it.ids + article.id) }
        } else {
            lignes += LigneCourses(article.nom, article.quantite, article.coche, listOf(article.id))
            cles += cle
        }
    }
    return lignes.map { it.copy(quantite = it.quantite.pourAcheter()) }
}

/** On n'achète pas un demi-oignon : ce qui se compte s'arrondit au-dessus, une mesure reste telle quelle */
internal fun Quantite.pourAcheter(): Quantite {
    if (this !is Quantite.Numerique || unite in mesures) return this
    return Quantite.Numerique(valeur.setScale(0, RoundingMode.CEILING), unite)
}

/** Même ingrédient malgré la casse, les accents, la ponctuation et le pluriel : Eggs et egg */
fun cleIngredient(nom: String): String =
    Normalizer.normalize(nom, Normalizer.Form.NFD).replace(diacritiques, "")
        .lowercase(Locale.ROOT)
        .split(separateurs)
        .filter { it.isNotEmpty() }
        .joinToString(" ", transform = ::racine)

/** Null quand les deux quantités doivent rester sur deux lignes */
private fun combiner(existante: Quantite, ajout: Quantite): Quantite? = when {
    ajout == Quantite.NonRenseignee -> existante
    existante == Quantite.NonRenseignee -> ajout
    existante is Quantite.Numerique && ajout is Quantite.Numerique -> existante.additionnerSiCompatible(ajout)
    existante is Quantite.Libre && ajout is Quantite.Libre -> existante.takeIf { texteCompare(it.texte) == texteCompare(ajout.texte) }
    else -> null
}

private fun texteCompare(texte: String) = normaliserEspaces(texte).lowercase(Locale.ROOT)

// tomatoes et tomato, berries et berry, cookies et cookie donnent la même racine
private fun racine(mot: String): String {
    if (mot.length < 4 || mot.endsWith("ss") || mot.endsWith("us")) return mot
    var racine = mot.removeSuffix("s")
    if (racine.length > 3) racine = racine.removeSuffix("e")
    if (racine.length > 3 && racine.endsWith("i")) racine = racine.dropLast(1) + "y"
    return racine
}

private val mesures = setOf("g", "kg", "mg", "ml", "cl", "dl", "l", "tsp", "tbsp", "cup", "oz", "fl oz", "lb")
private val diacritiques = Regex("\\p{Mn}+")
private val separateurs = Regex("[^\\p{L}\\p{N}]+")
