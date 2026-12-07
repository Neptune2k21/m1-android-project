package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.network.ResultatApi

interface CocktailsExplorerRepository {
    suspend fun rechercher(nom: String): ResultatApi<List<Cocktail>>
}
