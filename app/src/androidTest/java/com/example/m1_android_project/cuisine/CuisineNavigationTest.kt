package com.example.m1_android_project.cuisine

import android.view.View
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso
import com.example.m1_android_project.MainActivity
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.testing.FauxProfilRepository
import dagger.hilt.android.testing.*
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*

@HiltAndroidTest
class CuisineNavigationTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()
    @Inject lateinit var profils: FauxProfilRepository
    @Before fun init() { hilt.inject() }

    @Test fun platPortionsRetourRotationEtConfirmationMinuteur() {
        compose.onNodeWithText("Salade de pâtes").performClick()
        compose.onNodeWithContentDescription("Une personne de plus").performScrollTo().performClick()
        compose.onNodeWithText("Cuisiner").performClick()
        compose.onNodeWithText("Étape 1 sur 3").assertIsDisplayed()
        compose.onNodeWithText("Étape suivante").performClick()
        Espresso.pressBack()
        compose.onNodeWithText("Étape 1 sur 3").assertIsDisplayed()
        compose.onNodeWithText("Étape suivante").performClick()
        compose.onNodeWithText("Étape suivante").performClick()
        compose.onNodeWithText("Minuteur · 10 minutes").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Mettre en pause").performClick()
        compose.activityRule.scenario.recreate()
        compose.activityRule.scenario.onActivity {
            it.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        compose.onNodeWithText("Étape 3 sur 3").assertIsDisplayed()
        compose.onNodeWithText("10:00").assertIsDisplayed()
        compose.onNodeWithContentDescription("Reprendre").assertIsDisplayed()
        compose.runOnIdle { assertTrue(gardeEcran(compose.activity.window.decorView)) }
        compose.onNodeWithText("Terminer").performClick()
        compose.onNodeWithText("Quitter la préparation ?").assertIsDisplayed()
        compose.onNodeWithText("Annuler").performClick()
        compose.onNodeWithText("Étape 3 sur 3").assertIsDisplayed()
        compose.onNodeWithContentDescription("Fermer la préparation").performClick()
        compose.onNodeWithText("Quitter la préparation ?").assertIsDisplayed()
        compose.onNodeWithText("Annuler").performClick()
        compose.onNodeWithText("10:00").assertExists()
        compose.onNodeWithText("Arrêter le minuteur").performClick()
        compose.onNodeWithText("10:00").assertDoesNotExist()
        compose.onNodeWithText("Étape 3 sur 3").assertIsDisplayed()
        compose.onNodeWithText("Minuteur · 10 minutes").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Mettre en pause").performClick()
        compose.onNodeWithContentDescription("Fermer la préparation").performClick()
        compose.onNodeWithText("Quitter", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Cuisiner").assertExists()
        compose.runOnIdle { assertFalse(gardeEcran(compose.activity.window.decorView)) }
    }

    @Test fun cocktailPrepareLesVerresChoisis() {
        runBlocking { profils.terminerPremierLancement(Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails)) }
        compose.onNode(hasText("Accords") and hasClickAction()).performClick()
        val cocktailOuvrable = hasText("Margarita") and hasClickAction()
        compose.waitUntil(5_000) {
            compose.onAllNodes(cocktailOuvrable).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNode(cocktailOuvrable).performScrollTo().performClick()
        compose.onNodeWithContentDescription("Ajouter un verre").performScrollTo().performClick()
        compose.onNodeWithContentDescription("2 verres").assertExists()
        compose.onNodeWithText("Préparer").performScrollTo().performClick()
        compose.onNodeWithText("Étape 1 sur 1").assertIsDisplayed()
        compose.onNodeWithText("Shake.").assertIsDisplayed()
        Espresso.pressBack()
        compose.onNodeWithContentDescription("2 verres").assertExists()
    }

    private fun gardeEcran(vue: View): Boolean =
        vue.keepScreenOn || (vue is android.view.ViewGroup && (0 until vue.childCount).any { gardeEcran(vue.getChildAt(it)) })
}
