package com.example.m1_android_project.accords

import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState

/** Une place du couvert : ce qu'on y sert, ou pourquoi elle reste vide */
sealed interface Place<out T> {
    data object EnCours : Place<Nothing>
    data class Servie<out T>(val contenu: T) : Place<T>

    /** Rien ne convient au profil */
    data object Vide : Place<Nothing>
    data class Indisponible(val cause: AppError) : Place<Nothing>
}

/** Le plat au centre, puis 2 un vin ou une boisson sans alcool, 3 un cocktail ou une seconde, 4 le dessert */
data class TableDressee(
    val plat: Recette,
    /** Le sélecteur n'existe que si le profil peut voir l'alcool */
    val selecteur: Boolean,
    val avecAlcool: Boolean,
    val verre: Place<Boisson> = Place.EnCours,
    val cocktail: Place<Cocktail> = Place.EnCours,
    val dessert: Place<Recette> = Place.EnCours,
) {
    val alcoolServi: Boolean = listOf(verre, cocktail).any { it is Place.Servie && it.contenu.contientAlcool }
}

internal fun <T> Place<T>.servie(): T? = (this as? Place.Servie)?.contenu

internal fun <T : Any> UiState<T>.enPlace(): Place<T> = when (this) {
    UiState.Chargement -> Place.EnCours
    is UiState.Erreur -> Place.Indisponible(cause)
    is UiState.Contenu -> Place.Servie(donnees)
}

internal fun <T : Any> ResultatApi<T?>.enPlace(): Place<T> = when (this) {
    is ResultatApi.Succes -> valeur?.let { Place.Servie(it) } ?: Place.Vide
    is ResultatApi.Echec -> Place.Indisponible(erreur)
}
