package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Profil
import kotlinx.coroutines.flow.Flow

/** Profil local et fin du premier lancement, quel que soit le stockage */
interface ProfilRepository {
    val profil: Flow<Profil>

    val premierLancementTermine: Flow<Boolean>

    /** Profil et fin du premier lancement en une seule écriture ->jamais l'un sans l'autre */
    suspend fun terminerPremierLancement(profil: Profil)
}
