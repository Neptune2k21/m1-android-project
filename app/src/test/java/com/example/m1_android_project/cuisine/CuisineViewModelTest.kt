package com.example.m1_android_project.cuisine

import androidx.lifecycle.SavedStateHandle
import com.example.m1_android_project.core.data.*
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.*
import com.example.m1_android_project.core.testing.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class CuisineViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val recette = Recette("mealdb:1", "Soup", listOf(Ingredient("Water", lireQuantite("100 ml"))),
        listOf("Boil for 10 seconds.", "Rest for 5 minutes."))
    private val plat = MutableStateFlow<UiState<Recette>>(UiState.Chargement)
    private val cocktail = MutableStateFlow<UiState<Cocktail>>(UiState.Chargement)
    private val profils = FauxProfilRepository()
    private var appels = 0
    private val recettes = object : RecetteRepository {
        override fun observerRecette(id: String): Flow<UiState<Recette>> { appels++; return plat }
        override suspend fun rechercher(nom: String): ResultatApi<List<Recette>> = error("inutilisé")
    }
    private val boissons = object : BoissonRepository {
        override fun observerCocktail(id: String): Flow<UiState<Cocktail>> = cocktail
        override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> = error("inutilisé")
        override suspend fun listerCocktails(avecAlcool: Boolean) = ResultatApi.Succes(emptyList<com.example.m1_android_project.core.model.Apercu>())
    }

    @Test fun minuteurContinueEntreEtapesEtConserveLaSessionAuRafraichissement() = runTest {
        val handle = SavedStateHandle(mapOf("id" to recette.id, "portions" to 8))
        val vm = CuisineViewModel(handle, recettes, boissons, profils, HorlogeCuisine { testScheduler.currentTime })
        assertEquals(UiState.Chargement, vm.etat.value)
        plat.value = UiState.Contenu(recette, AppError.HorsLigne)
        runCurrent()
        assertEquals(lireQuantite("200 ml"), (vm.etat.value as UiState.Contenu).donnees.ingredients.single().quantite)
        vm.demarrer(0)
        advanceTimeBy(3_000); runCurrent()
        vm.suivant()
        assertEquals(1, vm.index.value)
        assertEquals(7, vm.minuteur.value!!.restantes)
        assertEquals(0, vm.minuteur.value!!.etape)
        plat.value = UiState.Contenu(recette.copy(etapes = listOf("Changed")))
        runCurrent()
        assertEquals(2, (vm.etat.value as UiState.Contenu).donnees.etapes.size)
        vm.precedent()
        assertEquals(0, handle.get<Int>("etape"))
        advanceTimeBy(7_000); runCurrent()
        assertEquals(0, vm.minuteur.value!!.restantes)
        vm.quitter()
    }

    @Test fun pauseRemplacementExpliciteEtAnnulation() = runTest {
        plat.value = UiState.Contenu(recette)
        val vm = CuisineViewModel(SavedStateHandle(mapOf("id" to recette.id)), recettes, boissons, profils,
            HorlogeCuisine { testScheduler.currentTime })
        runCurrent()
        vm.demarrer(0); vm.pauseOuReprise()
        advanceTimeBy(50_000); runCurrent()
        assertEquals(10, vm.minuteur.value!!.restantes)
        vm.suivant(); vm.demarrer(0)
        assertEquals(0, vm.minuteur.value!!.etape)
        assertNotNull(vm.remplacement.value)
        vm.annulerRemplacement()
        assertNull(vm.remplacement.value)
        vm.demarrer(0); vm.confirmerRemplacement()
        assertEquals(1, vm.minuteur.value!!.etape)
        assertEquals(300, vm.minuteur.value!!.restantes)
        vm.pauseOuReprise()
        advanceTimeBy(1_000); runCurrent()
        assertEquals(300, vm.minuteur.value!!.restantes)
        vm.pauseOuReprise()
        advanceTimeBy(1_000); runCurrent()
        assertEquals(299, vm.minuteur.value!!.restantes)
        vm.quitter()
        assertNull(vm.minuteur.value)
    }

    @Test fun arreterMinuteurGardeLaPreparationEtPermetUnNouveauDepart() = runTest {
        plat.value = UiState.Contenu(recette)
        val vm = CuisineViewModel(SavedStateHandle(mapOf("id" to recette.id)), recettes, boissons, profils,
            HorlogeCuisine { testScheduler.currentTime })
        runCurrent()
        vm.demarrer(0)
        advanceTimeBy(2_000); runCurrent()
        vm.suivant()
        vm.demarrer(0)
        assertNotNull(vm.remplacement.value)
        vm.arreterMinuteur()
        assertNull(vm.minuteur.value)
        assertNull(vm.remplacement.value)
        assertEquals(1, vm.index.value)
        assertTrue(vm.etat.value is UiState.Contenu)
        advanceTimeBy(20_000); runCurrent()
        assertNull(vm.minuteur.value)
        vm.demarrer(0)
        assertEquals(300, vm.minuteur.value!!.restantes)
        vm.pauseOuReprise()
        vm.arreterMinuteur()
        assertNull(vm.minuteur.value)
        vm.demarrer(0)
        advanceTimeBy(300_000); runCurrent()
        vm.arreterMinuteur()
        assertNull(vm.minuteur.value)
    }

    @Test fun cocktailMasquePuisAutoriseEtRevoqueArreteMinuteur() = runTest {
        cocktail.value = UiState.Contenu(Cocktail("cocktaildb:1", "Drink", true, recette.ingredients, recette.etapes))
        val vm = CuisineViewModel(SavedStateHandle(mapOf("id" to "cocktaildb:1", "portions" to 3)),
            recettes, boissons, profils, HorlogeCuisine { testScheduler.currentTime })
        runCurrent()
        assertTrue(vm.masque.value)
        assertFalse(vm.etat.value is UiState.Contenu)
        profils.terminerPremierLancement(Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails))
        runCurrent()
        assertFalse(vm.masque.value)
        assertEquals(lireQuantite("300 ml"), (vm.etat.value as UiState.Contenu).donnees.ingredients.single().quantite)
        vm.demarrer(0)
        profils.terminerPremierLancement(Profil())
        runCurrent()
        assertNull(vm.minuteur.value)
        assertTrue(vm.masque.value)
    }

    @Test fun erreursReessaiVideEtIdVinRefuse() = runTest {
        val vm = CuisineViewModel(SavedStateHandle(mapOf("id" to recette.id)), recettes, boissons, profils,
            HorlogeCuisine { testScheduler.currentTime })
        plat.value = UiState.Erreur(AppError.HorsLigne)
        runCurrent()
        assertEquals(UiState.Erreur(AppError.HorsLigne), vm.etat.value)
        vm.reessayer(); runCurrent()
        assertEquals(2, appels)
        plat.value = UiState.Contenu(recette.copy(etapes = emptyList()))
        runCurrent()
        vm.suivant(); vm.precedent(); vm.demarrer(0)
        assertEquals(0, vm.index.value)
        assertNull(vm.minuteur.value)
        val vin = CuisineViewModel(SavedStateHandle(mapOf("id" to "vin:merlot")), recettes, boissons, profils,
            HorlogeCuisine { testScheduler.currentTime })
        runCurrent()
        assertEquals(UiState.Erreur(AppError.Introuvable), vin.etat.value)
    }

    @Test fun sansIdLaRouteEstIntrouvable() = runTest {
        val vm = CuisineViewModel(SavedStateHandle(), recettes, boissons, profils, HorlogeCuisine { testScheduler.currentTime })
        runCurrent()
        assertEquals(UiState.Erreur(AppError.Introuvable), vm.etat.value)
    }

    @Test fun uneErreurApresLeDebutGardeLaPreparationAffichee() = runTest {
        plat.value = UiState.Contenu(recette)
        val vm = CuisineViewModel(SavedStateHandle(mapOf("id" to recette.id)), recettes, boissons, profils,
            HorlogeCuisine { testScheduler.currentTime })
        runCurrent()

        plat.value = UiState.Erreur(AppError.HorsLigne)
        runCurrent()

        assertEquals(recette.etapes.size, (vm.etat.value as UiState.Contenu).donnees.etapes.size)
    }

    @Test fun uneNuitOuUneDureeInconnueNeLancentPasDeMinuteur() = runTest {
        plat.value = UiState.Contenu(recette.copy(etapes = listOf("Chill overnight.", "Serve.")))
        val vm = CuisineViewModel(SavedStateHandle(mapOf("id" to recette.id)), recettes, boissons, profils,
            HorlogeCuisine { testScheduler.currentTime })
        runCurrent()

        vm.demarrer(0)
        vm.demarrer(5)
        vm.confirmerRemplacement()
        vm.pauseOuReprise()

        assertNull(vm.remplacement.value)
        assertTrue(vm.minuteur.value?.enCours != true)
    }

    @Test fun unCocktailMasqueNAvanceNiNeDemarre() = runTest {
        cocktail.value = UiState.Contenu(Cocktail("cocktaildb:1", "Drink", true, recette.ingredients, recette.etapes))
        val vm = CuisineViewModel(SavedStateHandle(mapOf("id" to "cocktaildb:1")), recettes, boissons, profils,
            HorlogeCuisine { testScheduler.currentTime })
        runCurrent()

        vm.suivant()
        vm.demarrer(0)

        assertEquals(0, vm.index.value)
        assertNull(vm.minuteur.value)
    }
}
