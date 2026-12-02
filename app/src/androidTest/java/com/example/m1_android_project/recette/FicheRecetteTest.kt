package com.example.m1_android_project.recette

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FicheRecetteTest {

    @get:Rule
    val regle = createComposeRule()

    private var essais = 0
    private var portions: Int? = null
    private val coches = mutableListOf<Pair<Int, Boolean>>()

    private val recette = Recette(
        id = "mealdb:52777",
        nom = "Salade de pâtes",
        ingredients = listOf(Ingredient("farfalle", lireQuantite("350 g")), Ingredient("salt", lireQuantite("to taste"))),
        etapes = listOf("Faire cuire les pâtes.", "Mélanger."),
        pays = "IT",
        categorie = "Seafood",
    )

    @Test
    fun laFicheMontreSesIngredientsEtSesEtapes() {
        afficher(UiState.Contenu(FicheRecette(recette)))

        regle.onNodeWithText("Salade de pâtes").assertIsDisplayed()
        regle.onAllNodesWithText("350\u00A0g").assertCountEquals(2)
        regle.onNodeWithText("Mélanger.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun lesQuantitesSuiventLeNombreDePersonnes() {
        afficher(UiState.Contenu(FicheRecette(recette, portions = 6)))

        regle.onAllNodesWithText("525\u00A0g").assertCountEquals(2)
        regle.onNodeWithContentDescription("Une personne de plus").performScrollTo().performClick()

        assertEquals(7, portions)
    }

    @Test
    fun cocherUnIngredientDeLaListe() {
        afficher(UiState.Contenu(FicheRecette(recette)))

        // L'étagère d'abord, la liste ensuite
        regle.onAllNodes(hasText("Farfalle") and isToggleable())[1].performScrollTo().performClick()

        assertEquals(listOf(0 to true), coches)
    }

    @Test
    fun horsLigneLaFicheEnCacheResteAvecSonBandeau() {
        afficher(UiState.Contenu(FicheRecette(recette), AppError.HorsLigne))

        regle.onNodeWithText("Salade de pâtes").assertIsDisplayed()
        regle.onNodeWithText("Hors ligne").assertIsDisplayed()
        regle.onNodeWithText("Réessayer").performClick()

        assertEquals(1, essais)
    }

    @Test
    fun sansCacheLArdoiseProposeDeReessayer() {
        afficher(UiState.Erreur(AppError.HorsLigne))

        regle.onNodeWithText("Pas de réseau, pas de service.").assertIsDisplayed()
        regle.onNodeWithText("Réessayer").performClick()

        assertEquals(1, essais)
    }

    private fun afficher(etat: UiState<FicheRecette>) = regle.setContent {
        TableTheme {
            FicheRecetteEcran(
                id = recette.id,
                etat = etat,
                onRetour = {},
                onReessayer = { essais++ },
                onPortionsChange = { portions = it },
                onCocheChange = { index, coche -> coches += index to coche },
            )
        }
    }
}
