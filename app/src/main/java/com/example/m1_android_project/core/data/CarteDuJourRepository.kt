package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.UiState
import java.time.LocalDate

/** Le repas du jour : un plat, le verre de sa table et son dessert */
data class CarteDuJour(
    val date: LocalDate,
    val plat: Recette,
    val verre: Place<Boisson>,
    val dessert: Place<Recette>,
)

/** Tirée une fois par jour et gardée, hors ligne compris */
interface CarteDuJourRepository {
    /** Ne renvoie jamais Chargement ; Erreur : rien à proposer hors ligne */
    suspend fun carteDuJour(profil: Profil): UiState<CarteDuJour>
}
