package com.example.m1_android_project.cuisine

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.*
import org.junit.Rule
import org.junit.Test

class CuisineEcranTest {
    @get:Rule val compose = createComposeRule()
    private val preparation = Preparation("Soupe", listOf(Ingredient("Water", lireQuantite("200 ml"))),
        listOf(EtapePreparation("Boil for 10 seconds."), EtapePreparation("Serve.")))

    @Test fun etapeUniqueListeSepareeEtMinuteurOrigineEnClair() {
        afficher(false)
        compose.onNodeWithText("Étape 2 sur 2").assertIsDisplayed()
        compose.onNodeWithText("Serve.").assertIsDisplayed()
        compose.onNodeWithText("Boil for 10 seconds.").assertDoesNotExist()
        compose.onNodeWithText("Soupe · étape 1").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("00:07").assertIsDisplayed()
    }

    @Test fun afficheLesIngredientsDeLEtapeEtLeursQuantites() {
        val plat = Preparation("Salade", listOf(
            Ingredient("Cherry Tomatoes", lireQuantite("250 g")), Ingredient("Fresh Basil", lireQuantite("1 bunch")),
            Ingredient("Eggs", lireQuantite("2")),
        ), listOf(EtapePreparation("Quarter the tomatoes and add basil.")))
        compose.setContent { TableTheme { CuisineEcran(plat, 0, null, {}, {}, {}, {}, {}) } }
        compose.onNodeWithText("Cherry Tomatoes", substring = true).assertExists()
        compose.onNodeWithText("250 g").assertExists()
        compose.onNodeWithText("Fresh Basil", substring = true).assertExists()
        compose.onNodeWithText("Eggs").assertDoesNotExist()
    }

    @Test fun minuteurEtNavigationEnSombre() {
        afficher(true)
        compose.onNodeWithText("Terminer").assertIsDisplayed()
        compose.onNodeWithContentDescription("Mettre en pause").performScrollTo().assertIsDisplayed()
    }

    @Test fun arreterRetireLeBlocSansChangerLEtape() {
        compose.setContent {
            val minuteur = androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf<EtatMinuteur?>(EtatMinuteur(0, 10, 7, true))
            }
            TableTheme {
                CuisineEcran(preparation, 1, minuteur.value,
                    onPrecedent = {}, onSuivant = {}, onFermer = {}, onDemarrer = {}, onPause = {},
                    onArreter = { minuteur.value = null })
            }
        }
        compose.onNodeWithText("Arrêter le minuteur").performScrollTo().performClick()
        compose.onNodeWithText("00:07").assertDoesNotExist()
        compose.onNodeWithText("Soupe · étape 1").assertDoesNotExist()
        compose.onNodeWithText("Étape 2 sur 2").assertIsDisplayed()
        compose.onNodeWithText("Serve.").assertExists()
    }

    private fun afficher(sombre: Boolean) {
        compose.setContent {
            TableTheme(sombre = sombre) {
                CuisineEcran(preparation, 1, EtatMinuteur(0, 10, 7, true),
                    onPrecedent = {}, onSuivant = {}, onFermer = {}, onDemarrer = {}, onPause = {})
            }
        }
    }
}
