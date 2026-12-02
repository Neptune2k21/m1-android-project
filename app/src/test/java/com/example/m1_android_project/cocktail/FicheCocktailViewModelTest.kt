package com.example.m1_android_project.cocktail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.*
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class FicheCocktailViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val cocktail = Cocktail("cocktaildb:11000", "Mojito", true, emptyList(), listOf("Mix."))
    private val source = MutableStateFlow<UiState<Cocktail>>(UiState.Chargement)
    private var observations = 0
    private val profils = FauxProfilRepository()
    private val boissons = object : BoissonRepository {
        override fun observerCocktail(id: String): Flow<UiState<Cocktail>> {
            assertEquals(cocktail.id, id)
            observations++
            return source
        }
        override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> = error("inutilisé")
    }
    private fun viewModel() = FicheCocktailViewModel(SavedStateHandle(mapOf("id" to cocktail.id)), boissons, profils)

    @Test fun regleAlcoolExigeMajoriteEtChoixExplicites() {
        Majorite.entries.forEach { age ->
            PreferenceBoissons.entries.forEach { choix ->
                assertEquals(age == Majorite.Majeur && choix == PreferenceBoissons.VinsEtCocktails,
                    Profil(age, choix).peutVoirAlcool())
            }
        }
    }

    @Test fun chargeEtConserveErreurCachePuisMasqueSiProfilChange() = runTest {
        profils.terminerPremierLancement(Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails))
        viewModel().etat.test {
            assertEquals(UiState.Chargement, awaitItem())
            source.value = UiState.Contenu(cocktail, AppError.HorsLigne)
            assertEquals(UiState.Contenu(FicheCocktail.Visible(cocktail), AppError.HorsLigne), awaitItem())
            profils.terminerPremierLancement(Profil())
            assertEquals(UiState.Contenu(FicheCocktail.Masque), awaitItem())
            assertEquals(1, observations)
        }
    }

    @Test fun sansAlcoolAccessibleSansMajorite() = runTest {
        source.value = UiState.Contenu(cocktail.copy(contientAlcool = false))
        viewModel().etat.test {
            awaitItem()
            assertTrue((awaitItem() as UiState.Contenu).donnees is FicheCocktail.Visible)
        }
    }

    @Test fun erreurSansCacheEtRelance() = runTest {
        val vm = viewModel()
        source.value = UiState.Erreur(AppError.DelaiDepasse)
        vm.etat.test {
            awaitItem()
            assertEquals(UiState.Erreur(AppError.DelaiDepasse), awaitItem())
            vm.reessayer()
            source.value = UiState.Contenu(cocktail.copy(contientAlcool = false))
            assertTrue((awaitItem() as UiState.Contenu).donnees is FicheCocktail.Visible)
            assertEquals(2, observations)
        }
    }
}
