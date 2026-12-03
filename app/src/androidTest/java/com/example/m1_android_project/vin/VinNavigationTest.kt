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

    @Test fun ouvreAssetLocalPuisRetour() {
        runBlocking {
            profils.terminerPremierLancement(
                Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails))
        }
        ouvrir()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Merlot souple").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Merlot souple").assertIsDisplayed()
        compose.onNodeWithContentDescription("Retour").performClick()
        compose.onNodeWithText("Ouvrir une autre fiche de boisson").assertIsDisplayed()
    }

    @Test fun accesDirectMasqueSansMajorite() {
        ouvrir()
        compose.onNodeWithText("Cette boisson ne correspond pas à votre profil.").assertIsDisplayed()
        compose.onNodeWithText("Merlot souple").assertDoesNotExist()
    }

    private fun ouvrir() {
        compose.onNode(hasText("Accords") and hasClickAction()).performClick()
        compose.onNodeWithText("Ouvrir une autre fiche de boisson").performClick()
    }
}
