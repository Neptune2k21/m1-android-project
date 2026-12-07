package com.example.m1_android_project.explorer

import androidx.lifecycle.SavedStateHandle
import com.example.m1_android_project.core.data.*
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class BoissonsExplorerViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val profil = FauxProfilRepository()
    private val cocktails = FauxCocktails()
    private val vins = FauxVins()

    @Test fun cocktailsSansAlcoolSeulementPourProfilRestreint() = runTest {
        val vm = vmCocktails()
        advanceUntilIdle()
        assertEquals(listOf("Virgin Mojito"), vm.etat.value.cocktails.map { it.nom })
        assertEquals(setOf(TypeCocktailExplorer.SansAlcool), vm.etat.value.types)
    }

    @Test fun majeurVoitLesDeuxTypesEtLeFiltreEstLocal() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        val vm = vmCocktails()
        advanceUntilIdle()
        assertEquals(2, vm.etat.value.cocktails.size)
        vm.type(TypeCocktailExplorer.AvecAlcool, false)
        advanceUntilIdle()
        assertEquals(listOf("Virgin Mojito"), vm.etat.value.cocktails.map { it.nom })
        assertEquals(listOf(""), cocktails.recherches)
    }

    @Test fun rechercheCocktailParNomAttendLaFinDeSaisie() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        val vm = vmCocktails()
        advanceUntilIdle()
        vm.chercher("mojito")
        advanceTimeBy(499.milliseconds)
        assertEquals(listOf(""), cocktails.recherches)
        advanceTimeBy(1.milliseconds)
        advanceUntilIdle()
        assertEquals(listOf("", "mojito"), cocktails.recherches)
        assertEquals(2, vm.etat.value.cocktails.size)
    }

    @Test fun changementVersProfilMineurPurgeLesCocktailsAlcoolises() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        val vm = vmCocktails()
        advanceUntilIdle()
        profil.terminerPremierLancement(Profil(majorite = Majorite.Mineur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        advanceUntilIdle()
        assertFalse(vm.etat.value.peutVoirAlcool)
        assertEquals(listOf("Virgin Mojito"), vm.etat.value.cocktails.map { it.nom })
    }

    @Test fun erreurApiEstExposeeEtConserveePendantLeFiltrage() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        cocktails.erreur = AppError.HorsLigne
        val vm = vmCocktails()
        advanceUntilIdle()
        assertEquals(UiState.Erreur(AppError.HorsLigne), vm.etat.value.resultat)
        vm.type(TypeCocktailExplorer.AvecAlcool, false)
        assertEquals(UiState.Erreur(AppError.HorsLigne), vm.etat.value.resultat)
    }

    @Test fun vinsFiltresParNomOuCepageEtGroupesParCouleur() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        val vm = vmVins()
        advanceUntilIdle()
        assertEquals(listOf(CouleurVin.Rouge, CouleurVin.Blanc), vm.etat.value.groupes.map { it.first })
        vm.chercher("merlot")
        assertEquals(listOf("Château Exemple"), vm.etat.value.vins.map { it.nom })
    }

    @Test fun vinsMasquesSansProfilAutoriseMemeApresUneRecherche() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.NonRenseignee))
        val vm = vmVins()
        advanceUntilIdle()
        vm.chercher("merlot")
        assertFalse(vm.etat.value.peutVoirAlcool)
        assertTrue(vm.etat.value.vins.isEmpty())
    }

    private fun vmCocktails() = CocktailsExplorerViewModel(SavedStateHandle(), cocktails, profil)
    private fun vmVins() = VinsExplorerViewModel(SavedStateHandle(), vins, profil)

    private class FauxCocktails : BoissonRepository {
        override fun observerCocktail(id: String): Flow<UiState<Cocktail>> = flowOf(UiState.Chargement)
        val recherches = mutableListOf<String>()
        var erreur: AppError? = null
        private val donnees = listOf(
            Cocktail("cocktaildb:11007", "Mojito", true, emptyList(), listOf("Stir.")),
            Cocktail("cocktaildb:178332", "Virgin Mojito", false, emptyList(), listOf("Stir.")),
        )
        override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> {
            recherches += nom
            erreur?.let { return ResultatApi.Echec(it) }
            return ResultatApi.Succes(donnees.filter { nom.isBlank() || it.nom.contains(nom, ignoreCase = true) })
        }
    }

    private class FauxVins : VinRepository {
        override suspend fun catalogue() = listOf(
            Vin("vin:merlot", "Château Exemple", "Merlot", CouleurVin.Rouge, "Souple", listOf("Viande"), temperatureServiceCelsius = 16),
            Vin("vin:chardonnay", "Domaine Blanc", "Chardonnay", CouleurVin.Blanc, "Sec", listOf("Poisson"), temperatureServiceCelsius = 10),
        )
    }
}
