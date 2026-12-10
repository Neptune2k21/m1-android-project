package com.example.m1_android_project.core.model

/** Dans l'ordre du repas */
enum class PlaceMenu { Entree, Plat, Dessert, Boisson }

/** Une fiche du menu ->mealdb, cocktaildb ou vin */
data class ElementMenu(
    val id: String,
    val nom: String,
    val photoUrl: String? = null,
    /** Proposée par les accords du plat ->change avec lui */
    val parAccord: Boolean = false,
) {
    init {
        verifierIdentite(id, nom)
    }
}

data class Menu(
    val id: Long,
    /** Null ->le jour de création, Jeudi soir */
    val occasion: String?,
    val convives: Int,
    val elements: Map<PlaceMenu, ElementMenu>,
    val creeLe: Long,
    /** Faux pour le brouillon ->ni favori ni envoyé aux courses */
    val garde: Boolean = false,
) {
    val idFavori: String get() = "$SOURCE:$id"

    companion object {
        const val SOURCE = "menu"
        const val CONVIVES_PAR_DEFAUT = 4
        val CONVIVES = 1..12
    }
}

/** menu:12 ->12, null pour une autre source */
fun menuIdDe(idFavori: String): Long? = idFavori.removePrefix("${Menu.SOURCE}:").takeIf { it != idFavori }?.toLongOrNull()
