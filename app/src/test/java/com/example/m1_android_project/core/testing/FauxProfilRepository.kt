package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.model.Profil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Garde chaque écriture pour vérifier ce qui est enregistré et combien de fois */
class FauxProfilRepository : ProfilRepository {
    val ecritures = mutableListOf<Profil>()
    private val etat = MutableStateFlow(Profil() to false)

    override val profil: Flow<Profil> = etat.map { it.first }

    override val premierLancementTermine: Flow<Boolean> = etat.map { it.second }

    override suspend fun terminerPremierLancement(profil: Profil) {
        ecritures += profil
        etat.value = profil to true
    }
}
