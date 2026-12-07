package com.example.m1_android_project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.onAllNodesWithText
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import androidx.test.espresso.Espresso
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject
import kotlinx.coroutines.runBlocking

// Noms en camelCase : Android avant la 11 refuse les espaces dans les noms de méthode
@HiltAndroidTest
class NavigationTest {

    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    // L'app telle qu'elle se lance, avec les fiches de FauxDataModule
    @get:Rule(order = 1)
    val regle = createAndroidComposeRule<MainActivity>()

    @Inject lateinit var profils: ProfilRepository

    @Before
    fun lancer() {
        hilt.inject()
    }

    @Test
    fun unOngletRetrouveSonDefilement() {
        onglet("Explorer").performClick()
        regle.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).performScrollToNode(hasText("Plat 18"))

        onglet("Carte").performClick()
        onglet("Explorer").performClick()

        regle.onNodeWithText("Plat 18").assertIsDisplayed()
    }

    @Test
    fun raccourciVegetarienOuvreExplorerAvecUnFiltreRetirable() {
        regle.onNodeWithText("Par envie").performScrollTo()
        regle.onNodeWithText("Végétarien").performClick()

        regle.onNodeWithText("Végétarien").assertIsDisplayed()
        regle.onNodeWithText("Plat 1").assertIsDisplayed()
        regle.onNodeWithText("Végétarien").performClick()
        regle.onNodeWithText("Végétarien").assertDoesNotExist()
    }

    @Test
    fun revenirALaCarteApresUnRaccourci() {
        regle.onNodeWithText("Par envie").performScrollTo()
        regle.onNodeWithText("Végétarien").performClick()
        regle.onNodeWithText("Végétarien").assertIsDisplayed()

        onglet("Carte").performClick()
        regle.onNode(hasText("Carte") and SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)).assertIsDisplayed()
        regle.onNodeWithText("Le verre").performScrollTo().assertIsDisplayed()

        regle.onNodeWithText("Par envie").performScrollTo()
        regle.onNodeWithText("Végétarien").performClick()
        Espresso.pressBack()
        regle.onNode(hasText("Carte") and SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)).assertIsDisplayed()
    }

    @Test
    fun raccourciItalieOuvreExplorerAvecLePays() {
        regle.onNodeWithText("Par pays").performScrollTo()
        regle.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
            .performTouchInput { swipeUp() }
        val raccourci = regle.onNode(hasText("Italie") and SemanticsMatcher.expectValue(SemanticsProperties.Selected, false))
        raccourci.performClick()

        regle.onNode(hasText("Italie") and SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)).assertIsDisplayed()
        regle.onNodeWithText("Plat 1").assertIsDisplayed()
    }

    @Test
    fun cocktailDepuisExplorerOuvreSaFiche() {
        runBlocking {
            profils.terminerPremierLancement(
                Profil(majorite = Majorite.Majeur, preferenceBoissons = PreferenceBoissons.VinsEtCocktails),
            )
            try {
                onglet("Explorer").performClick()
                regle.onNodeWithText("Cocktails").performClick()
                regle.waitUntil(5_000) {
                    regle.onAllNodesWithText("Mojito", substring = false).fetchSemanticsNodes().isNotEmpty()
                }
                regle.onNodeWithText("Mojito", substring = false).performClick()
                regle.onNodeWithText("Margarita").assertIsDisplayed()
            } finally {
                profils.terminerPremierLancement(Profil())
            }
        }
    }

    @Test
    fun leRetourSystemeFermeLaFiche() {
        regle.onNodeWithText("Salade de pâtes").performClick()
        regle.onNodeWithText("Salade de pâtes").assertIsDisplayed()
        onglet("Explorer").assertDoesNotExist()

        Espresso.pressBack()

        regle.onNodeWithText("Le verre").assertIsDisplayed()
        onglet("Explorer").assertIsDisplayed()
    }

    @Test
    fun leBoutonRetourFermeLaFiche() {
        regle.onNodeWithText("Salade de pâtes").performClick()
        regle.onNodeWithContentDescription("Retour").performClick()

        regle.onNodeWithText("Le verre").assertIsDisplayed()
    }

    @Test
    fun toucherLOngletActifRemonteEnHaut() {
        onglet("Explorer").performClick()
        regle.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).performScrollToNode(hasText("Plat 18"))

        onglet("Explorer").performClick()

        regle.onNodeWithText("Plat 1").assertIsDisplayed()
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
        regle.onNodeWithText("Salade de pâtes").performClick()
        regle.onNodeWithText("Dresser la table").performScrollTo().performClick()
        regle.onNodeWithText("La table est dressée").assertIsDisplayed()

        regle.onNodeWithText("Salade de pâtes").performScrollTo().performClick()
        regle.onNodeWithText("Dresser la table").assertExists()
        Espresso.pressBack()

        // Une seule fiche dans la pile : le retour ramène à la carte
        regle.onNodeWithText("Le verre").assertIsDisplayed()
    }

    private fun onglet(nom: String) = regle.onNode(hasText(nom) and hasClickAction())
}
