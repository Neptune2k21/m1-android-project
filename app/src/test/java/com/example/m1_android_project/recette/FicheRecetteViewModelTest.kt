package com.example.m1_android_project.recette

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxRecetteRepository
import com.example.m1_android_project.core.testing.Fixtures
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FicheRecetteViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val recettes = FauxRecetteRepository()
    private val recette = Fixtures.recette
    // Créé après la règle ->viewModelScope tourne sur le dispatcher de test
    private val viewModel by lazy { FicheRecetteViewModel(SavedStateHandle(mapOf("id" to recette.id)), recettes) }

    @Test
    fun `charge la fiche de la route`() = runTest {
        viewModel.etat.test {
            assertEquals(UiState.Chargement, awaitItem())
            recettes.etat.value = UiState.Contenu(recette)

            assertEquals(UiState.Contenu(FicheRecette(recette)), awaitItem())
            assertEquals(listOf(recette.id), recettes.observations)
        }
    }

    @Test
    fun `hors ligne la fiche en cache garde son erreur`() = runTest {
        recettes.etat.value = UiState.Contenu(recette, AppError.HorsLigne)

        viewModel.etat.test {
            skipItems(1)
            assertEquals(UiState.Contenu(FicheRecette(recette), AppError.HorsLigne), awaitItem())
        }
    }

    @Test
    fun `sans cache l'erreur passe telle quelle`() = runTest {
        recettes.etat.value = UiState.Erreur(AppError.DelaiDepasse)

        viewModel.etat.test {
            skipItems(1)
            assertEquals(UiState.Erreur(AppError.DelaiDepasse), awaitItem())
        }
    }

    @Test
    fun `les quantites suivent le nombre de personnes`() = runTest {
        recettes.etat.value = UiState.Contenu(recette)

        viewModel.etat.test {
            skipItems(2)
            viewModel.changerPortions(6)

            val fiche = (awaitItem() as UiState.Contenu).donnees
            assertEquals(6, fiche.portions)
            assertEquals(lireQuantite("375 g"), fiche.ingredients.first().quantite)
        }
    }

    @Test
    fun `on ne descend pas sous une personne`() = runTest {
        recettes.etat.value = UiState.Contenu(recette)

        viewModel.etat.test {
            skipItems(2)
            viewModel.changerPortions(0)

            assertEquals(1, (awaitItem() as UiState.Contenu).donnees.portions)
        }
    }

    @Test
    fun `cocher puis decocher un ingredient`() = runTest {
        recettes.etat.value = UiState.Contenu(recette)

        viewModel.etat.test {
            skipItems(2)
            viewModel.cocherIngredient(1, true)
            assertEquals(setOf(1), (awaitItem() as UiState.Contenu).donnees.coches)

            viewModel.cocherIngredient(1, false)
            assertEquals(emptySet<Int>(), (awaitItem() as UiState.Contenu).donnees.coches)
        }
    }

    @Test
    fun `reessayer observe la fiche a nouveau`() = runTest {
        recettes.etat.value = UiState.Erreur(AppError.HorsLigne)

        viewModel.etat.test {
            skipItems(2)
            viewModel.reessayer()
            recettes.etat.value = UiState.Contenu(recette)

            assertEquals(UiState.Contenu(FicheRecette(recette)), awaitItem())
            assertEquals(2, recettes.observations.size)
        }
    }
}
