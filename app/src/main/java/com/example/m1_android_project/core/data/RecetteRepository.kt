package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Fiches TheMealDB, gardées hors ligne une fois ouvertes */
interface RecetteRepository {
    /** id au format mealdb:52777 */
    fun observerRecette(id: String): Flow<UiState<Recette>>

    /** Observe les fiches déjà en cache sans lancer de requête réseau. */
    fun observerEnCache(ids: List<String>): Flow<List<Recette>> = flowOf(emptyList())

    /** Les résultats ne sont pas mis en cache */
    suspend fun rechercher(nom: String): ResultatApi<List<Recette>>
}
