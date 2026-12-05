package com.example.m1_android_project.recette

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.m1_android_project.core.model.Compatibilite
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.ReglesRegimesTest
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.FauxRecetteRepository
import com.example.m1_android_project.core.testing.Fixtures
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class FicheRecetteViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val recettes = FauxRecetteRepository()
    private val profils = FauxProfilRepository()
    private val recette = Fixtures.recette
    // Créé après la règle ->viewModelScope tourne sur le dispatcher de test
    private val viewModel by lazy {
        FicheRecetteViewModel(SavedStateHandle(mapOf("id" to recette.id)), recettes, profils, ReglesRegimesTest.chargerRegles())
    }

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

    @Test
    fun `sans regime la fiche ne juge pas la recette`() = runTest {
        recettes.etat.value = UiState.Contenu(recette)

        viewModel.etat.test {
            skipItems(1)
            assertNull((awaitItem() as UiState.Contenu).donnees.compatibilite)
        }
    }

    @Test
    fun `le regime du profil marque la recette`() = runTest {
        profils.terminerPremierLancement(Profil(regimes = setOf(Regime.Vegetarien)))
        recettes.etat.value = UiState.Contenu(recette)

        viewModel.etat.test {
            skipItems(1)
            assertEquals(Compatibilite.Compatible, (awaitItem() as UiState.Contenu).donnees.compatibilite)
        }
    }

    @Test
    fun `le materiel absent du profil est signale`() = runTest {
        profils.terminerPremierLancement(Profil(equipements = setOf(Equipement.Plaques, Equipement.Four)))
        recettes.etat.value = UiState.Contenu(
            recette.copy(etapes = listOf("Preheat the oven to 200C.", "Blitz the soup in a blender until smooth.")),
        )

        viewModel.etat.test {
            skipItems(1)
            val fiche = (awaitItem() as UiState.Contenu).donnees
            assertEquals(setOf(Equipement.Four, Equipement.Mixeur), fiche.materiel)
            assertEquals(setOf(Equipement.Mixeur), fiche.manquant)
        }
    }

    @Test
    fun `rien de coche au premier lancement rien ne manque`() {
        val fiche = FicheRecette(recette.copy(etapes = listOf("Blitz in a food processor.")))

        assertEquals(setOf(Equipement.Mixeur), fiche.materiel)
        assertEquals(emptySet<Equipement>(), fiche.manquant)
    }
}
