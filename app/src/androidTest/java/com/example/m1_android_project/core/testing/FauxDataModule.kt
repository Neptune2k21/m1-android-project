package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.BoissonRepositoryRoom
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.ProfilRepositoryDataStore
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.di.DataModule
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.UiState
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Les fiches viennent d'une recette fixe ->les tests de l'app ne dépendent pas du réseau */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [DataModule::class])
abstract class FauxDataModule {

    @Binds
    abstract fun profilRepository(impl: ProfilRepositoryDataStore): ProfilRepository

    @Binds
    abstract fun recetteRepository(impl: FauxRecetteRepository): RecetteRepository

    @Binds
    abstract fun boissonRepository(impl: BoissonRepositoryRoom): BoissonRepository
}

class FauxRecetteRepository @Inject constructor() : RecetteRepository {

    override fun observerRecette(id: String): Flow<UiState<Recette>> = flowOf(UiState.Contenu(recette(id)))

    override suspend fun rechercher(nom: String): ResultatApi<List<Recette>> = ResultatApi.Succes(emptyList())

    companion object {
        fun recette(id: String) = Recette(
            id = id,
            nom = "Salade de pâtes",
            ingredients = listOf(Ingredient("farfalle", lireQuantite("350 g")), Ingredient("salt", lireQuantite("to taste"))),
            etapes = listOf("Faire cuire les pâtes.", "Mélanger."),
            pays = "IT",
        )
    }
}
