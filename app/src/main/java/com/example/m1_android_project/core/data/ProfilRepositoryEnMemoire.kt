package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Profil
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** En attendant le vrai DataStore ->tout est perdu à la fermeture de l'app */
@Singleton
class ProfilRepositoryEnMemoire @Inject constructor() : ProfilRepository {
    private val etat = MutableStateFlow(Enregistre())

    override val profil: Flow<Profil> = etat.map { it.profil }

    override val premierLancementTermine: Flow<Boolean> = etat.map { it.termine }

    override suspend fun terminerPremierLancement(profil: Profil) {
        etat.value = Enregistre(profil, termine = true)
    }

    private data class Enregistre(val profil: Profil = Profil(), val termine: Boolean = false)
}
