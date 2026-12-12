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
        assertEquals(listOf("Virgin Mojito"), vm.etat.value.cocktails.map { it.apercu.nom })
        assertEquals(setOf(TypeCocktailExplorer.SansAlcool), vm.etat.value.types)
        assertTrue(cocktails.recherches.isEmpty())
        assertEquals(listOf(false), cocktails.listes)
    }

    @Test fun majeurBasculeEntreCocktailsAvecEtSansAlcool() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        val vm = vmCocktails()
        advanceUntilIdle()
        assertEquals(listOf("Mojito"), vm.etat.value.cocktails.map { it.apercu.nom })
        assertEquals(listOf(true), cocktails.listes)
        vm.type(TypeCocktailExplorer.AvecAlcool, false)
        advanceUntilIdle()
        assertEquals(listOf("Virgin Mojito"), vm.etat.value.cocktails.map { it.apercu.nom })
        assertEquals(listOf(true, false), cocktails.listes)
        vm.type(TypeCocktailExplorer.AvecAlcool, true)
        advanceUntilIdle()
        assertEquals(listOf("Mojito"), vm.etat.value.cocktails.map { it.apercu.nom })
        assertEquals(listOf(true, false, true), cocktails.listes)
    }

    @Test fun rechercheCocktailParNomAttendLaFinDeSaisie() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        val vm = vmCocktails()
        advanceUntilIdle()
        vm.chercher("mojito")
        advanceTimeBy(499.milliseconds)
        assertEquals(listOf(true), cocktails.listes)
        advanceTimeBy(1.milliseconds)
        advanceUntilIdle()
        assertEquals(listOf("mojito"), cocktails.recherches)
        assertEquals(listOf("Mojito"), vm.etat.value.cocktails.map { it.apercu.nom })
    }

    @Test fun changementVersProfilMineurPurgeLesCocktailsAlcoolises() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        val vm = vmCocktails()
        advanceUntilIdle()
        profil.terminerPremierLancement(Profil(majorite = Majorite.Mineur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        advanceUntilIdle()
        assertFalse(vm.etat.value.peutVoirAlcool)
        assertEquals(listOf("Virgin Mojito"), vm.etat.value.cocktails.map { it.apercu.nom })
    }

    @Test fun erreurApiEstExposeeEtConserveePendantLeFiltrage() = runTest {
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))
        cocktails.erreur = AppError.HorsLigne
        val vm = vmCocktails()
        advanceUntilIdle()
        assertEquals(UiState.Erreur(AppError.HorsLigne), vm.etat.value.resultat)
        vm.type(TypeCocktailExplorer.AvecAlcool, false)
        advanceUntilIdle()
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

    @Test fun unChoixManuelResisteAUnChangementDeProfilQuiGardeLAlcool() = runTest {
        majeur()
        val vm = vmCocktails()
        advanceUntilIdle()
        vm.type(TypeCocktailExplorer.AvecAlcool, false)
        advanceUntilIdle()

        profil.terminerPremierLancement(Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails, regimes = setOf(Regime.Vegetarien)))
        advanceUntilIdle()

        assertEquals(setOf(TypeCocktailExplorer.SansAlcool), vm.etat.value.types)
        assertEquals(listOf("Virgin Mojito"), vm.etat.value.cocktails.map { it.apercu.nom })
        assertEquals("Pas de nouvel appel réseau pour refiltrer", listOf(true, false), cocktails.listes)
    }

    @Test fun unMineurNeChangePasDeTypeEtSansAlcoolSeulNeSeRetirePas() = runTest {
        val mineur = vmCocktails()
        advanceUntilIdle()
        mineur.type(TypeCocktailExplorer.AvecAlcool, true)
        advanceUntilIdle()
        assertEquals(setOf(TypeCocktailExplorer.SansAlcool), mineur.etat.value.types)

        majeur()
        val adulte = vmCocktails()
        advanceUntilIdle()
        adulte.type(TypeCocktailExplorer.AvecAlcool, false)
        advanceUntilIdle()
        adulte.type(TypeCocktailExplorer.SansAlcool, false)
        advanceUntilIdle()
        assertEquals(setOf(TypeCocktailExplorer.SansAlcool), adulte.etat.value.types)
        assertEquals(listOf("Virgin Mojito"), adulte.etat.value.cocktails.map { it.apercu.nom })
    }

    @Test fun uneRechercheEnErreurSeReessaieEtLaMemeSaisieNeRelancePasRien() = runTest {
        majeur()
        val vm = vmCocktails()
        advanceUntilIdle()
        cocktails.erreur = AppError.HorsLigne
        vm.chercher("mojito")
        advanceUntilIdle()
        assertEquals(UiState.Erreur(AppError.HorsLigne), vm.etat.value.resultat)

        vm.chercher("mojito")
        advanceUntilIdle()
        assertEquals(listOf("mojito"), cocktails.recherches)

        cocktails.erreur = null
        vm.reessayer()
        advanceUntilIdle()
        assertEquals(listOf("Mojito"), vm.etat.value.cocktails.map { it.apercu.nom })
    }

    @Test fun perdreLAccesPendantUneRechercheRefiltreSansRelancer() = runTest {
        majeur()
        val vm = vmCocktails()
        advanceUntilIdle()
        vm.chercher("mojito")
        advanceUntilIdle()

        profil.terminerPremierLancement(Profil(majorite = Majorite.Mineur))
        advanceUntilIdle()

        assertEquals(listOf("Virgin Mojito"), vm.etat.value.cocktails.map { it.apercu.nom })
        assertEquals(listOf("mojito"), cocktails.recherches)
    }

    @Test fun unCatalogueDeVinsIllisibleSeReessaieEtGardeLErreurPendantLaSaisie() = runTest {
        majeur()
        vins.illisible = true
        val vm = vmVins()
        advanceUntilIdle()
        assertEquals(UiState.Erreur(AppError.Serveur), vm.etat.value.resultat)

        vm.chercher("merlot")
        assertEquals(UiState.Erreur(AppError.Serveur), vm.etat.value.resultat)

        vins.illisible = false
        vm.reessayer()
        advanceUntilIdle()
        assertEquals(listOf("Château Exemple"), vm.etat.value.vins.map { it.nom })
    }

    @Test fun sansAccesReessayerNeLitPasLeCatalogue() = runTest {
        vins.illisible = true
        val vm = vmVins()
        advanceUntilIdle()
        vm.reessayer()
        advanceUntilIdle()
        assertEquals(UiState.Contenu(emptyList<Vin>()), vm.etat.value.resultat)
    }

    @Test fun unReessaiQuiEchoueApresLaPerteDeLAccesNAfficheRien() = runTest {
        majeur()
        vins.illisible = true
        val vm = vmVins()
        advanceUntilIdle()
        vins.lecture = kotlinx.coroutines.CompletableDeferred()
        vm.reessayer()
        advanceUntilIdle()

        profil.terminerPremierLancement(Profil(majorite = Majorite.Mineur))
        advanceUntilIdle()
        vins.lecture!!.complete(Unit)
        advanceUntilIdle()

        assertEquals(UiState.Contenu(emptyList<Vin>()), vm.etat.value.resultat)
    }

    private suspend fun majeur() =
        profil.terminerPremierLancement(Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails))

    private fun vmCocktails() = CocktailsExplorerViewModel(SavedStateHandle(), cocktails, profil)
    private fun vmVins() = VinsExplorerViewModel(SavedStateHandle(), vins, profil)

    private class FauxCocktails : BoissonRepository {
        override fun observerCocktail(id: String): Flow<UiState<Cocktail>> = flowOf(UiState.Chargement)
        val recherches = mutableListOf<String>()
        val listes = mutableListOf<Boolean>()
        var erreur: AppError? = null
        private val donnees = listOf(
            Cocktail("cocktaildb:11007", "Mojito", true, emptyList(), listOf("Stir.")),
            Cocktail("cocktaildb:178332", "Virgin Mojito", false, emptyList(), listOf("Stir.")),
        )
        override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> {
            recherches += nom
            erreur?.let { return ResultatApi.Echec(it) }
            return ResultatApi.Succes(donnees.filter { it.nom.contains(nom, ignoreCase = true) })
        }
        override suspend fun listerCocktails(avecAlcool: Boolean): ResultatApi<List<Apercu>> {
            listes += avecAlcool
            erreur?.let { return ResultatApi.Echec(it) }
            return ResultatApi.Succes(donnees.filter { it.contientAlcool == avecAlcool }
                .map { Apercu(it.id, it.nom, it.photoUrl) })
        }
    }

    private class FauxVins : VinRepository {
        var illisible = false
        var lecture: kotlinx.coroutines.CompletableDeferred<Unit>? = null
        override suspend fun catalogue(): List<Vin> {
            lecture?.await()
            if (illisible) throw java.io.IOException("asset")
            return listOf(
                Vin("vin:merlot", "Château Exemple", "Merlot", CouleurVin.Rouge, "Souple", listOf("Viande"), temperatureServiceCelsius = 16),
                Vin("vin:chardonnay", "Domaine Blanc", "Chardonnay", CouleurVin.Blanc, "Sec", listOf("Poisson"), temperatureServiceCelsius = 10),
            )
        }
    }
}
