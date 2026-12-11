package com.example.m1_android_project.core.navigation

import kotlinx.serialization.Serializable

/** les cinq onglets */
object Routes {
    @Serializable data object Carte

    /** Sans filtre via l’onglet ; filtre initial fourni par les raccourcis de la carte. */
    @Serializable data class Explorer(val categorie: String? = null, val pays: String? = null, val regime: String? = null, val emblematique: String? = null, val paysCode: String? = null)

    @Serializable data object CarteMonde

    @Serializable data object Accords

    @Serializable data object Courses

    @Serializable data object APropos

    @Serializable data object Reglages

    @Serializable data object Favoris

    /** Le tour de la nappe ->seulement au tout premier lancement */
    @Serializable data object Nappe

    /** Âge puis préférences ->une seule fois avant les onglets */
    @Serializable data object PremierLancement

    /** id au format mealdb:52777 */
    @Serializable data class Fiche(val id: String)

    /** id au format cocktaildb:11000 */
    @Serializable data class Cocktail(val id: String)

    /** Plat : personnes choisies ; cocktail : verres choisis. */
    @Serializable data class Cuisine(val id: String, val portions: Int)

    /** id au format vin:merlot */
    @Serializable data class Vin(val id: String)

    /** La table dressée autour du plat mealdb:52777 */
    @Serializable data class Table(val id: String)

    /** Sans id ->le brouillon, que la table dressée peut remplir */
    @Serializable data class ComposerMenu(val id: Long? = null, val plat: String? = null, val dessert: String? = null, val boisson: String? = null)

    /** Explorer pour une place du menu, categorie MealDB ->Starter */
    @Serializable data class ChoixMenu(val place: String, val categorie: String? = null)
}
