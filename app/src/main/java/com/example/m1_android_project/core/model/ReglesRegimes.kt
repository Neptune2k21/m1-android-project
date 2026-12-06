package com.example.m1_android_project.core.model

import java.text.Normalizer
import java.util.Locale
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Contenu de assets/regimes.json */
@Serializable
data class ReglesRegimes(
    val regimes: Map<Regime, RegleRegime>,
    val substitutions: List<RegleSubstitution> = emptyList(),
    val alcool: RegleAlcool = RegleAlcool(),
)

/** La catégorie MealDB d'abord, puis les mots-clés d'ingrédients */
@Serializable
data class RegleRegime(
    val inclut: List<Regime> = emptyList(),
    val categories: List<String> = emptyList(),
    override val mots: List<String> = emptyList(),
    override val exceptions: List<String> = emptyList(),
) : Motif

@Serializable
data class RegleSubstitution(
    val regime: Regime,
    val remplacement: Remplacement,
    override val mots: List<String>,
    override val exceptions: List<String> = emptyList(),
) : Motif

/** Ingrédients alcoolisés : un vinaigre de vin ou un extrait n'en est pas */
@Serializable
data class RegleAlcool(
    override val mots: List<String> = emptyList(),
    override val exceptions: List<String> = emptyList(),
) : Motif

/** Mots entiers, au singulier ou en s/es : « egg » prend « eggs » mais pas « eggplant » */
sealed interface Motif {
    val mots: List<String>
    val exceptions: List<String>
}

fun lireReglesRegimes(json: String): ReglesRegimes = Json.decodeFromString(json)

fun ReglesRegimes.evaluer(recette: Recette, profil: Profil): Compatibilite =
    evaluer(recette.ingredients, recette.categorie, profil)

/** Une boisson se juge sur ses seuls ingrédients, sans catégorie de plat */
fun ReglesRegimes.evaluer(ingredients: List<Ingredient>, categorie: String?, profil: Profil): Compatibilite {
    val lus = ingredients.map { it.nom to motsDe(it.nom) }
    val raisons = linkedSetOf<Raison>()
    val substitutions = linkedSetOf<Substitution>()

    for (choisi in profil.regimes) for (regime in deplier(choisi)) {
        val regle = regimes.getValue(regime)
        if (categorie in regle.categories) raisons += Raison(choisi, ingredient = null)
        for ((nom, mots) in lus.filter { regle.reconnait(it.second) }) {
            val substitution = this.substitutions.firstOrNull { it.regime == regime && it.reconnait(mots) }
            if (substitution == null) raisons += Raison(choisi, nom)
            else substitutions += Substitution(nom, substitution.remplacement)
        }
    }
    return when {
        raisons.isNotEmpty() -> Compatibilite.Signalee(raisons.toList())
        substitutions.isNotEmpty() -> Compatibilite.Adaptable(substitutions.toList())
        else -> Compatibilite.Compatible
    }
}

fun ReglesRegimes.contientAlcool(recette: Recette): Boolean = recette.ingredients.any { alcool.reconnait(motsDe(it.nom)) }

/** Un plat ou un dessert proposé : adaptable oui, signalé non, et sans alcool si le profil ne peut pas le voir */
fun ReglesRegimes.peutProposer(recette: Recette, profil: Profil): Boolean =
    evaluer(recette, profil) !is Compatibilite.Signalee && (profil.peutVoirAlcool() || !contientAlcool(recette))

/** Une boisson se juge sur ses ingrédients ; une sans alcool mal rangée ne passe pas quand l'alcool est exclu */
fun ReglesRegimes.peutServir(boisson: Cocktail, profil: Profil, alcoolPermis: Boolean): Boolean =
    (alcoolPermis || !boisson.contientAlcool) && evaluer(boisson.ingredients, categorie = null, profil) !is Compatibilite.Signalee

/** Le régime et tout ce qu'il inclut, De tout n'a pas de règle */
internal fun ReglesRegimes.deplier(regime: Regime, vus: MutableSet<Regime> = linkedSetOf()): Set<Regime> {
    if (regime in regimes && vus.add(regime)) regimes.getValue(regime).inclut.forEach { deplier(it, vus) }
    return vus
}

internal fun Motif.reconnait(mots: String): Boolean =
    this.mots.any { mots.contientMot(it) } && exceptions.none { mots.contientMot(it) }

private fun String.contientMot(mot: String) = contains(" $mot ") || contains(" ${mot}s ") || contains(" ${mot}es ")

private val accents = Regex("\\p{Mn}+")
private val separateurs = Regex("[^a-z0-9]+")

/** « Free-range Eggs, beaten » devient « free range eggs beaten » entre deux espaces */
internal fun motsDe(nom: String): String {
    val sansAccent = Normalizer.normalize(nom.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(accents, "")
    return " ${sansAccent.replace(separateurs, " ").trim()} "
}
