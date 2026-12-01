package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.UiState
import kotlinx.coroutines.flow.Flow

/** Cocktails TheCocktailDB, gardés hors ligne une fois ouverts. Les vins viendront du catalogue local */
interface BoissonRepository {
    /** id au format cocktaildb:11007 */
    fun observerCocktail(id: String): Flow<UiState<Cocktail>>

    /** Les résultats ne sont pas mis en cache */
    suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>>
}
