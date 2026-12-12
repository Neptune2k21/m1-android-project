package com.example.m1_android_project.explorer

import androidx.lifecycle.SavedStateHandle
import com.example.m1_android_project.core.data.*
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.*
import com.example.m1_android_project.core.testing.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExplorerViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val source = FauxExplorer()
    private val profils = FauxProfilRepository()
    private val regles = ReglesRegimes(mapOf(Regime.SansGluten to RegleRegime(mots = listOf("flour"))))
    private fun vm(handle: SavedStateHandle = SavedStateHandle()) = ExplorerViewModel(handle, source, profils, regles)

    @Test fun filtreInitialDeNavigationEstAppliqueEtLaNavigationNormaleResteSansFiltre() = runTest {
        val normal = vm()
        advanceUntilIdle()
        assertNull(normal.etat.value.categorie)
        assertNull(normal.etat.value.pays)

        val depuisRaccourci = vm(SavedStateHandle(mapOf("categorie" to "Pasta", "pays" to "India", "regime" to "Vegetarien")))
        advanceUntilIdle()
        assertEquals("Pasta", depuisRaccourci.etat.value.categorie)
        assertEquals("India", depuisRaccourci.etat.value.pays)
        assertTrue(Regime.Vegetarien in depuisRaccourci.etat.value.regimes)
    }

    @Test fun placeLePlatEmblematiqueEnPremierPourUnPays() = runTest {
        source.origine = "Italian"
        val vm = vm(SavedStateHandle(mapOf("pays" to "Italian", "emblematique" to "mealdb:25")))
        advanceUntilIdle()
        assertEquals("mealdb:25", vm.resultats().first().recette.id)
        assertEquals("Italian", vm.etat.value.pays)
    }

    @Test fun platEmblematiqueRestePremierMemeSiLeProfilLeSignale() = runTest {
        profils.terminerPremierLancement(Profil(regimes = setOf(Regime.SansGluten)))
        source.origine = "Greek"
        source.code = "GR"
        val vm = vm(SavedStateHandle(mapOf("pays" to "Greece", "paysCode" to "GR", "emblematique" to "mealdb:1")))
        advanceUntilIdle()
        assertEquals("mealdb:1", vm.resultats().first().recette.id)
        assertTrue(vm.resultats().first().compatibilite is Compatibilite.Signalee)
    }

    @Test fun paysSansOrigineCulinaireUtiliseSonCode() = runTest {
        source.code = "AO"
        val vm = vm(SavedStateHandle(mapOf("pays" to "Angola", "paysCode" to "AO", "emblematique" to "mealdb:25")))
        advanceUntilIdle()
        assertEquals(20, vm.resultats().size)
        assertEquals("mealdb:25", vm.resultats().first().recette.id)
    }

    @Test fun attendLaPauseDeSaisieEtAnnuleLaRecherchePrecedente() = runTest {
        val vm = vm()
        advanceUntilIdle()
        vm.chercher("ch")
        advanceTimeBy(300)
        vm.chercher("chicken")
        advanceTimeBy(499)
        assertFalse("chicken" in source.recherches)
        advanceUntilIdle()
        assertEquals(listOf("", "chicken"), source.recherches)
    }

    @Test fun afficheLePremierPlatAvantLesOptionsEtLaSecondeFiche() = runTest {
        val options = CompletableDeferred<Unit>()
        val secondeFiche = CompletableDeferred<Unit>()
        source.optionsBloquees = options
        source.secondeFicheBloquee = secondeFiche

        val vm = vm()
        runCurrent()
        assertEquals(listOf("mealdb:1"), vm.resultats().map { it.recette.id })
        assertTrue(vm.etat.value.categories.isEmpty())

        secondeFiche.complete(Unit)
        options.complete(Unit)
        advanceUntilIdle()
        assertEquals(20, vm.resultats().size)
    }

    @Test fun borneLesLotsEtReutiliseLesFichesPourLesFiltres() = runTest {
        val vm = vm()
        advanceUntilIdle()
        assertEquals(20, source.lookups)
        vm.voirPlus()
        advanceUntilIdle()
        assertEquals(25, source.lookups)
        vm.categorie("Vegetarian")
        advanceUntilIdle()
        assertEquals(25, source.lookups)
    }

    @Test fun profilPreactiveUnVraiFiltreRetirable() = runTest {
        profils.terminerPremierLancement(Profil(regimes = setOf(Regime.SansGluten)))
        val vm = vm()
        advanceUntilIdle()
        assertTrue(vm.resultats().all { it.recette.id != "mealdb:1" })
        vm.regime(Regime.SansGluten)
        advanceUntilIdle()
        assertTrue(vm.resultats().any { it.recette.id == "mealdb:1" })
    }

    @Test fun horsLigneNestPasUneListeVideEtPeutSeReessayer() = runTest {
        source.horsLigne = true
        val vm = vm()
        advanceUntilIdle()
        assertEquals(UiState.Erreur(AppError.HorsLigne), vm.etat.value.resultats)
        source.horsLigne = false
        vm.reessayer()
        advanceUntilIdle()
        assertEquals(20, vm.resultats().size)
    }

    @Test fun filtreLeMaterielConnuEtConserveLeMaterielInconnu() = runTest {
        profils.terminerPremierLancement(Profil(equipements = setOf(Equipement.Plaques)))
        source.etapes = listOf("Bake in the oven.")
        val vm = vm()
        advanceUntilIdle()
        assertTrue(vm.resultats().isEmpty())
        assertEquals(20, source.lookups)
        assertTrue(vm.etat.value.suite)
        vm.materiel(Equipement.Plaques)
        advanceUntilIdle()
        assertEquals(20, vm.resultats().size)
    }

    @Test fun changerUnFiltreApresUnEchecNeRessuscitePasLaRecherchePrecedente() = runTest {
        val vm = vm()
        advanceUntilIdle()
        source.horsLigne = true
        vm.chercher("nouvelle")
        advanceUntilIdle()
        vm.regime(Regime.SansGluten)
        advanceUntilIdle()
        assertEquals(UiState.Erreur(AppError.HorsLigne), vm.etat.value.resultats)
    }

    @Test fun lesFiltresDuneRechercheNeRelancentPasLesTroisSources() = runTest {
        val vm = vm()
        advanceUntilIdle()
        vm.chercher("pasta")
        advanceUntilIdle()
        vm.categorie("Vegetarian")
        advanceUntilIdle()
        vm.pays("Italian")
        advanceUntilIdle()
        assertEquals(listOf("", "pasta"), source.recherches)
        assertTrue(vm.resultats().isEmpty())
    }

    @Test fun desFiltresIndisponiblesSeRechargentAvecReessayer() = runTest {
        source.optionsHorsLigne = true
        val vm = vm()
        advanceUntilIdle()
        assertEquals(AppError.HorsLigne, vm.etat.value.erreurOptions)
        assertTrue(vm.etat.value.categories.isEmpty())

        source.optionsHorsLigne = false
        vm.reessayerOptions()
        advanceUntilIdle()
        assertNull(vm.etat.value.erreurOptions)
        assertEquals(listOf("Vegetarian"), vm.etat.value.categories.map { it.nom })
    }

    @Test fun desFichesPerduesEnRouteGardentLesAutresAvecUneAlerte() = runTest {
        source.fichesHorsLigne = { it == "mealdb:3" }
        val vm = vm()
        advanceUntilIdle()
        val contenu = vm.etat.value.resultats as UiState.Contenu
        assertEquals(AppError.HorsLigne, contenu.erreur)
        assertTrue(contenu.donnees.none { it.recette.id == "mealdb:3" })

        // Les fiches déjà lues restent en mémoire : seul un écran neuf se retrouve sans rien
        source.fichesHorsLigne = { true }
        val neuf = vm()
        advanceUntilIdle()
        assertEquals(UiState.Erreur(AppError.HorsLigne), neuf.etat.value.resultats)
    }

    @Test fun retoucherUnRegimeOuUnAppareilLeRetireEtLaMemeSaisieNeRelancePas() = runTest {
        val vm = vm()
        advanceUntilIdle()
        vm.regime(Regime.Vegetarien)
        vm.regime(Regime.Vegetarien)
        vm.materiel(Equipement.Four)
        vm.materiel(Equipement.Four)
        advanceUntilIdle()
        assertTrue(vm.etat.value.regimes.isEmpty())
        assertNull(vm.etat.value.materiel)

        vm.chercher("")
        advanceUntilIdle()
        assertEquals(listOf(""), source.recherches)
    }

    private fun ExplorerViewModel.resultats() = (etat.value.resultats as UiState.Contenu).donnees

    private class FauxExplorer : ExplorerRepository {
        var horsLigne = false
        var optionsHorsLigne = false
        var fichesHorsLigne: (String) -> Boolean = { false }
        var lookups = 0
        var etapes = emptyList<String>()
        var origine: String? = null
        var code: String? = null
        var optionsBloquees: CompletableDeferred<Unit>? = null
        var secondeFicheBloquee: CompletableDeferred<Unit>? = null
        val recherches = mutableListOf<String>()
        override suspend fun categories(): ResultatApi<List<Categorie>> {
            optionsBloquees?.await()
            if (optionsHorsLigne) return ResultatApi.Echec(AppError.HorsLigne)
            return ResultatApi.Succes(listOf(Categorie("Vegetarian")))
        }
        override suspend fun pays(): ResultatApi<List<Pays>> {
            optionsBloquees?.await()
            return ResultatApi.Succes(emptyList())
        }
        override suspend fun rechercher(texte: String, categorie: String?, pays: String?): ResultatApi<RecherchePlats> {
            recherches += texte
            return if (horsLigne) ResultatApi.Echec(AppError.HorsLigne) else ResultatApi.Succes(
                RecherchePlats((1..25).map { Apercu("mealdb:$it", "Plat $it") }))
        }
        override suspend fun fiche(id: String): ResultatApi<Recette?> {
            if (id == "mealdb:2") secondeFicheBloquee?.await()
            lookups++
            if (fichesHorsLigne(id)) return ResultatApi.Echec(AppError.HorsLigne)
            return ResultatApi.Succes(Recette(id, "Plat $id",
                if (id == "mealdb:1") listOf(Ingredient("flour", lireQuantite("100 g"))) else emptyList(),
                etapes, pays = code, origineCulinaire = origine, categorie = "Vegetarian"))
        }
    }
}
