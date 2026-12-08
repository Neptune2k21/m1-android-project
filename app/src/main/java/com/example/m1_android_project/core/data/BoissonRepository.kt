package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Apercu
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Cocktails TheCocktailDB, gardés hors ligne une fois ouverts. Les vins viendront du catalogue local */
interface BoissonRepository {
    /** id au format cocktaildb:11007 */
    fun observerCocktail(id: String): Flow<UiState<Cocktail>>

    /** Observe les cocktails déjà en cache sans lancer de requête réseau. */
    fun observerEnCache(ids: List<String>): Flow<List<Cocktail>> = flowOf(emptyList())

    /** Les résultats de recherche ne sont pas mis en cache. */
    suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>>

    /** Résumés du catalogue pour l’écran Explorer, filtrés par statut alcoolique. */
    suspend fun listerCocktails(avecAlcool: Boolean): ResultatApi<List<Apercu>>
}
