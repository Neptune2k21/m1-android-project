package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.cocktaildb.CocktailDbDataSource
import javax.inject.Inject

/** Recherche Explorer non mise en cache ; les fiches ouvertes restent gérées par BoissonRepositoryRoom. */
class BoissonRepositoryImpl @Inject constructor(private val source: CocktailDbDataSource) : CocktailsExplorerRepository {
    override suspend fun rechercher(nom: String): ResultatApi<List<Cocktail>> = source.chercher(nom)
}
