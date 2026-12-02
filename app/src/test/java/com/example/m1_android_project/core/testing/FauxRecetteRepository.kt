package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** État de la fiche piloté par le test, garde chaque id observé */
class FauxRecetteRepository : RecetteRepository {
    val etat = MutableStateFlow<UiState<Recette>>(UiState.Chargement)
    val observations = mutableListOf<String>()

    override fun observerRecette(id: String): Flow<UiState<Recette>> {
        observations += id
        return etat
    }

    override suspend fun rechercher(nom: String): ResultatApi<List<Recette>> = ResultatApi.Succes(emptyList())
}
