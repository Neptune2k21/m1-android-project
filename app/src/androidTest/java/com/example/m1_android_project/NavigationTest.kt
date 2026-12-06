package com.example.m1_android_project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.espresso.Espresso
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// Noms en camelCase : Android avant la 11 refuse les espaces dans les noms de méthode
@HiltAndroidTest
class NavigationTest {

    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    // L'app telle qu'elle se lance, avec les fiches de FauxDataModule
    @get:Rule(order = 1)
    val regle = createAndroidComposeRule<MainActivity>()

    @Before
    fun lancer() {
        hilt.inject()
    }

    @Test
    fun unOngletRetrouveSonDefilement() {
        onglet("Explorer").performClick()
        regle.onNode(hasScrollAction()).performScrollToNode(hasText("Élément 30"))

        onglet("Carte").performClick()
        onglet("Explorer").performClick()

        regle.onNodeWithText("Élément 30").assertIsDisplayed()
    }

    @Test
    fun leRetourSystemeFermeLaFiche() {
        regle.onNodeWithText("Ouvrir une fiche d'exemple").performClick()
        regle.onNodeWithText("Salade de pâtes").assertIsDisplayed()
        onglet("Explorer").assertDoesNotExist()

        Espresso.pressBack()

        regle.onNodeWithText("Ouvrir une fiche d'exemple").assertIsDisplayed()
        onglet("Explorer").assertIsDisplayed()
    }

    @Test
    fun leBoutonRetourFermeLaFiche() {
        regle.onNodeWithText("Ouvrir une fiche d'exemple").performClick()
        regle.onNodeWithContentDescription("Retour").performClick()

        regle.onNodeWithText("Ouvrir une fiche d'exemple").assertIsDisplayed()
    }

    @Test
    fun toucherLOngletActifRemonteEnHaut() {
        onglet("Explorer").performClick()
        regle.onNode(hasScrollAction()).performScrollToNode(hasText("Élément 30"))

        onglet("Explorer").performClick()

        regle.onNodeWithText("Élément 1").assertIsDisplayed()
    }

    @Test
    fun accordsOuvreLeDessertEtRetourRetrouveLOnglet() {
        onglet("Accords").performClick()
        regle.onNodeWithText("La table est dressée").assertIsDisplayed()
        regle.onNodeWithText("Eton Mess").performScrollTo().performClick()
        onglet("Explorer").assertDoesNotExist()

        regle.onNodeWithContentDescription("Retour").performClick()

        regle.onNodeWithText("La table est dressée").assertIsDisplayed()
        onglet("Explorer").assertIsDisplayed()
    }

    @Test
    fun laFicheDresseLaTableEtLePlatRameneASaFiche() {
        regle.onNodeWithText("Ouvrir une fiche d'exemple").performClick()
        regle.onNodeWithText("Dresser la table").performScrollTo().performClick()
        regle.onNodeWithText("La table est dressée").assertIsDisplayed()

        regle.onNodeWithText("Salade de pâtes").performScrollTo().performClick()
        regle.onNodeWithText("Dresser la table").assertExists()
        Espresso.pressBack()

        // Une seule fiche dans la pile : le retour ramène à la carte
        regle.onNodeWithText("Ouvrir une fiche d'exemple").assertIsDisplayed()
    }

    private fun onglet(nom: String) = regle.onNode(hasText(nom) and hasClickAction())
}
