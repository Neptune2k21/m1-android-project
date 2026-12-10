package com.example.m1_android_project.cuisine

import com.example.m1_android_project.core.model.*

data class EtapePreparation(val texte: String, val durees: List<Duree> = lireDurees(texte))

data class Preparation(
    val nom: String,
    val ingredients: List<Ingredient>,
    val etapes: List<EtapePreparation>,
    val contientAlcool: Boolean = false,
) {
    /** Les quantités viennent déjà des portions/verres choisis. Aucun synonyme n'est déduit. */
    fun ingredientsEtape(index: Int): List<Ingredient> {
        val motsEtape = etapes.getOrNull(index)?.texte?.let(::motsNormalises) ?: return emptyList()
        return ingredients.filter { ingredient ->
            val motsNom = motsNormalises(ingredient.nom)
            motsNom.isNotEmpty() && (
                motsEtape.windowed(motsNom.size).any { it == motsNom } ||
                    (motsNom.size > 1 && motsNom.last().length >= 5 && motsNom.last() in motsEtape)
                )
        }
    }
}

private fun motsNormalises(texte: String): List<String> =
    cleIngredient(texte).split(' ').filter(String::isNotEmpty)

fun Recette.preparer(portions: Int): Preparation =
    preparation(nom, ingredients, etapes, portionsBase, portions, false)

fun Cocktail.preparer(verres: Int): Preparation =
    preparation(nom, ingredients, etapes, 1, verres, contientAlcool)

private fun preparation(nom: String, ingredients: List<Ingredient>, etapes: List<String>,
    base: Int, nombre: Int, alcool: Boolean): Preparation {
    require(nombre > 0)
    return Preparation(nom, ingredients.map { it.copy(quantite = it.quantite.mettreAEchelle(base, nombre)) },
        etapes.map(::EtapePreparation), alcool)
}
