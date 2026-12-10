package com.example.m1_android_project.core.model

/** Dans l'ordre du repas */
enum class PlaceMenu { Entree, Plat, Dessert, Boisson }

/** Une fiche posée sur le menu ->mealdb, cocktaildb ou vin */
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

/** Une occasion, ses convives et jusqu'à quatre places */
data class Menu(
    val id: Long,
    /** Null ->le jour et le moment de sa création, Samedi soir */
    val occasion: String?,
    val convives: Int,
    val elements: Map<PlaceMenu, ElementMenu>,
    val creeLe: Long,
    /** Faux tant que c'est le brouillon ->ni en favori ni envoyé aux courses */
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
