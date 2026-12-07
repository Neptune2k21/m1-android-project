package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.data.*
import com.example.m1_android_project.core.di.ExplorerModule
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.ResultatApi
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ExplorerModule::class])
object FauxExplorerModule {
    @Provides fun explorer(): ExplorerRepository = object : ExplorerRepository {
        override suspend fun categories() = ResultatApi.Succes(listOf(Categorie("Vegetarian")))
        override suspend fun pays() = ResultatApi.Succes(listOf(Pays("IT", "Italy", "Italian")))
        override suspend fun rechercher(texte: String, categorie: String?, pays: String?) = ResultatApi.Succes(
            RecherchePlats((1..25).map { Apercu("mealdb:$it", "Plat $it") }))
        override suspend fun fiche(id: String) = ResultatApi.Succes(
            Recette(id, "Plat ${id.substringAfter(':')}", emptyList(), listOf("Mix."), categorie = "Vegetarian", pays = "IT"))
    }
}
