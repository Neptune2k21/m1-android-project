package com.example.m1_android_project.vin

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.m1_android_project.MainActivity
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.model.*
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class VinNavigationTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()
    @Inject lateinit var profils: ProfilRepository

    @Before fun injecter() = hilt.inject()

    @Test fun laTableOuvreLeVinDuCatalogueLocalPuisRetour() {
        runBlocking {
            profils.terminerPremierLancement(
                Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails))
        }
        ouvrirAccords()
        compose.waitUntil(5_000) { compose.onAllNodes(vin).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(vin).performScrollTo().performClick()
        compose.onNodeWithText("Cépage").assertIsDisplayed()
        compose.onNodeWithContentDescription("Retour").performClick()
        compose.onNodeWithText("La table est dressée").assertIsDisplayed()
    }

    @Test fun sansMajoriteLaTableNeSertAucunVin() {
        ouvrirAccords()
        compose.onNodeWithText("La table est dressée").assertIsDisplayed()
        compose.onNodeWithText("Avec alcool").assertDoesNotExist()
        compose.onAllNodes(vin).assertCountEquals(0)
    }

    // Le badge « Vin blanc », « Vin rouge »… de la ligne du vin
    private val vin = hasText("Vin ", substring = true) and hasClickAction()

    private fun ouvrirAccords() {
        compose.onNode(hasText("Accords") and hasClickAction()).performClick()
    }
}
