package com.example.m1_android_project.recette

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.m1_android_project.core.data.FausseListeCourses
import com.example.m1_android_project.core.model.ArticleCourses
import com.example.m1_android_project.core.model.Compatibilite
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Quantite
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.ReglesRegimesTest
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.FauxRecetteRepository
import com.example.m1_android_project.core.testing.Fixtures
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FicheRecetteViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val recettes = FauxRecetteRepository()
    private val profils = FauxProfilRepository()
    private val courses = FausseListeCourses()
    private val recette = Fixtures.recette
    // Créé après la règle ->viewModelScope tourne sur le dispatcher de test
    private val viewModel by lazy {
        FicheRecetteViewModel(SavedStateHandle(mapOf("id" to recette.id)), recettes, profils, courses, ReglesRegimesTest.chargerRegles())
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
    fun `de tout choisi explicitement ne juge pas non plus la recette`() = runTest {
        profils.terminerPremierLancement(Profil(regimes = setOf(Regime.DeTout)))
        recettes.etat.value = UiState.Contenu(recette)

        viewModel.etat.test {
            skipItems(1)
            assertNull((awaitItem() as UiState.Contenu).donnees.compatibilite)
        }
    }

    @Test
    fun `rien ne part aux courses tant que la fiche charge`() = runTest {
        backgroundScope.launch { viewModel.etat.collect {} }
        runCurrent()

        viewModel.ajouterAuxCourses()
        runCurrent()

        assertNull(viewModel.ajout.value)
        assertEquals(emptyList<Any>(), courses.plats.first())
    }

    @Test
    fun `une route sans id est une erreur de programmation`() {
        assertThrows(IllegalStateException::class.java) {
            FicheRecetteViewModel(SavedStateHandle(), recettes, profils, courses, ReglesRegimesTest.chargerRegles())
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
    fun `le plat part avec les personnes choisies et les quantites de la recette`() = runTest {
        suivre()
        viewModel.changerPortions(6)
        runCurrent()

        viewModel.ajouterAuxCourses()
        runCurrent()

        val plat = courses.plats.value.single()
        assertEquals(recette.id to 6, plat.recetteId to plat.portions)
        assertEquals(lireQuantite("250g"), plat.articles.first().quantite)
        assertEquals(lireQuantite("375 g"), plat.articlesAjustes.first().quantite)
    }

    @Test
    fun `seuls les ingredients non coches partent et au gout part sans quantite`() = runTest {
        suivre()
        viewModel.cocherIngredient(0, true)
        runCurrent()

        viewModel.ajouterAuxCourses()
        runCurrent()

        assertEquals(listOf(ArticleCourses("Sel", Quantite.NonRenseignee, id = 1)), courses.plats.value.single().articles)
        assertEquals(AjoutCourses(ingredients = 1, portions = 4, misAJour = false), viewModel.ajout.value)
    }

    @Test
    fun `tout coche rien ne part`() = runTest {
        suivre()
        viewModel.cocherIngredient(0, true)
        viewModel.cocherIngredient(1, true)
        runCurrent()

        viewModel.ajouterAuxCourses()
        runCurrent()

        assertEquals(emptyList<Any>(), courses.plats.value)
        assertNull(viewModel.ajout.value)
    }

    @Test
    fun `un plat rajoute est mis a jour sans doublon`() = runTest {
        suivre()
        viewModel.ajouterAuxCourses()
        runCurrent()

        viewModel.changerPortions(2)
        viewModel.cocherIngredient(1, true)
        runCurrent()
        viewModel.ajouterAuxCourses()
        runCurrent()

        val plat = courses.plats.value.single()
        assertEquals(2, plat.portions)
        assertEquals(listOf("Tomates cerises"), plat.articles.map { it.nom })
        assertEquals(AjoutCourses(ingredients = 1, portions = 2, misAJour = true), viewModel.ajout.value)
    }

    @Test
    fun `le bandeau s'efface apres le delai`() = runTest {
        suivre()
        viewModel.ajouterAuxCourses()
        runCurrent()
        assertEquals(AjoutCourses(ingredients = 2, portions = 4, misAJour = false), viewModel.ajout.value)

        advanceTimeBy(FicheRecetteViewModel.DELAI_BANDEAU + 1)
        assertNull(viewModel.ajout.value)
    }

    @Test
    fun `ce qui part dans les courses garde les quantites de base`() {
        val fiche = FicheRecette(recette, portions = 8, coches = setOf(1))

        assertEquals(listOf(Ingredient("Tomates cerises", lireQuantite("250g"))), fiche.aAcheter)
    }

    @Test
    fun `rien de coche au premier lancement rien ne manque`() {
        val fiche = FicheRecette(recette.copy(etapes = listOf("Blitz in a food processor.")))

        assertEquals(setOf(Equipement.Mixeur), fiche.materiel)
        assertEquals(emptySet<Equipement>(), fiche.manquant)
    }

    // Charge la fiche et la garde observée, comme l'écran
    private fun TestScope.suivre() {
        recettes.etat.value = UiState.Contenu(recette)
        backgroundScope.launch { viewModel.etat.collect {} }
        runCurrent()
    }
}
