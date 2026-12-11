package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.CarteDuJour
import com.example.m1_android_project.core.data.CarteDuJourRepository
import com.example.m1_android_project.core.data.CoursesRepository
import com.example.m1_android_project.core.data.FausseListeCourses
import com.example.m1_android_project.core.data.FauxMenuRepository
import com.example.m1_android_project.core.data.MenuRepository
import com.example.m1_android_project.core.data.DessertRepository
import com.example.m1_android_project.core.data.FauxDessertRepository
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.di.DataModule
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.UiState
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/** Profil et fiches en mémoire ->les tests de l'app ne dépendent ni du réseau ni d'un lancement précédent */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [DataModule::class])
abstract class FauxDataModule {

    @Binds
    abstract fun profilRepository(impl: FauxProfilRepository): ProfilRepository

    @Binds
    abstract fun recetteRepository(impl: FauxRecetteRepository): RecetteRepository

    @Binds
    abstract fun boissonRepository(impl: FauxBoissonRepository): BoissonRepository

    @Binds
    abstract fun carteDuJourRepository(impl: FausseCarteDuJour): CarteDuJourRepository

    companion object {
        @Provides
        fun dessertRepository(): DessertRepository = FauxDessertRepository()

        // En mémoire : chaque test part d'une liste vide, pas de celle du téléphone
        @Provides
        @Singleton
        fun coursesRepository(): CoursesRepository = FausseListeCourses()

        @Provides
        @Singleton
        fun menuRepository(): MenuRepository = FauxMenuRepository()
    }
}

/** Table déjà dressée par défaut ->un test de premier lancement met termine à false */
@Singleton
class FauxProfilRepository @Inject constructor() : ProfilRepository {
    val termine = MutableStateFlow(true)
    private val enregistre = MutableStateFlow(Profil())

    override val profil: Flow<Profil> = enregistre

    override val premierLancementTermine: Flow<Boolean> = termine

    override suspend fun terminerPremierLancement(profil: Profil) {
        enregistre.value = profil
        termine.value = true
    }
}

class FauxBoissonRepository @Inject constructor() : BoissonRepository {
    override fun observerCocktail(id: String): Flow<UiState<Cocktail>> =
        flowOf(UiState.Contenu(Cocktail(id, "Margarita", true, emptyList(), listOf("Shake."))))
    override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> = ResultatApi.Succes(
        listOf(
            Cocktail("cocktaildb:11007", "Mojito", true, emptyList(), listOf("Stir.")),
            Cocktail("cocktaildb:178332", "Virgin Mojito", false, emptyList(), listOf("Stir.")),
        ).filter { it.nom.contains(nom, ignoreCase = true) },
    )

    override suspend fun listerCocktails(avecAlcool: Boolean) = ResultatApi.Succes(
        listOf(
            com.example.m1_android_project.core.model.Apercu("cocktaildb:11007", "Mojito"),
            com.example.m1_android_project.core.model.Apercu("cocktaildb:178332", "Virgin Mojito"),
        ).filter { (it.id == "cocktaildb:11007") == avecAlcool },
    )
}

class FauxRecetteRepository @Inject constructor() : RecetteRepository {

    override fun observerRecette(id: String): Flow<UiState<Recette>> = flowOf(UiState.Contenu(recette(id)))

    override suspend fun rechercher(nom: String): ResultatApi<List<Recette>> = ResultatApi.Succes(emptyList())

    companion object {
        fun recette(id: String) = Recette(
            id = id,
            nom = "Salade de pâtes",
            ingredients = listOf(Ingredient("farfalle", lireQuantite("350 g")), Ingredient("salt", lireQuantite("to taste"))),
            etapes = listOf("Faire cuire les pâtes.", "Mélanger.", "Rest for 10 minutes."),
            pays = "IT",
        )
    }
}

/** La salade de pâtes, une boisson sans alcool et l'Eton Mess, chaque jour */
class FausseCarteDuJour @Inject constructor() : CarteDuJourRepository {
    override suspend fun carteDuJour(profil: Profil): UiState<CarteDuJour> = UiState.Contenu(
        CarteDuJour(
            date = LocalDate.now(),
            plat = FauxRecetteRepository.recette("mealdb:52777"),
            verre = Place.Servie(Cocktail("cocktaildb:12862", "Limonade", false, emptyList(), listOf("Mélanger."))),
            dessert = Place.Servie(FauxDessertRepository.Exemple),
        ),
    )
}
