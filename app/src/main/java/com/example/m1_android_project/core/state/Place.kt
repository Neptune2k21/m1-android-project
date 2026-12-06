package com.example.m1_android_project.core.state

/** Une place du couvert : ce qu'on y sert, ou pourquoi elle reste vide */
sealed interface Place<out T> {
    data object EnCours : Place<Nothing>
    data class Servie<out T>(val contenu: T) : Place<T>

    /** Rien ne convient au profil */
    data object Vide : Place<Nothing>
    data class Indisponible(val cause: AppError) : Place<Nothing>
}

fun <T> Place<T>.servie(): T? = (this as? Place.Servie)?.contenu

fun <T : Any> UiState<T>.enPlace(): Place<T> = when (this) {
    UiState.Chargement -> Place.EnCours
    is UiState.Erreur -> Place.Indisponible(cause)
    is UiState.Contenu -> Place.Servie(donnees)
}
