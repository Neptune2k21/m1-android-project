package com.example.m1_android_project.premierlancement

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso
import com.example.m1_android_project.core.data.ProfilRepositoryEnMemoire
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Regime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test


class PremierLancementTest {

    @get:Rule
    val regle = createComposeRule()

    private val profils = ProfilRepositoryEnMemoire()
    private var termine = false

    @Before
    fun lancer() {
        regle.setContent {
            TableTheme {
                PremierLancementRoute(onTermine = { termine = true }, viewModel = PremierLancementViewModel(profils))
            }
        }
    }

    @Test
    fun leParcoursCompletEnregistreLesChoixPuisSeTermine() {
        cliquer("Oui, j'ai 18 ans ou plus")
        cocher("Végétarien")
        cliquer("Continuer")
        cocher("Sans gluten")
        cliquer("Continuer")
        cocher("Four")
        cliquer("Continuer")
        cliquer("Dresser ma table")

        regle.waitUntil { termine }
        val attendu = Profil(
            majorite = Majorite.Majeur,
            preferenceBoissons = PreferenceBoissons.VinsEtCocktails,
            regimes = setOf(Regime.Vegetarien, Regime.SansGluten),
            equipements = setOf(Equipement.Four),
        )
        assertEquals(attendu, runBlocking { profils.profil.first() })
    }

    @Test
    fun unMineurNeVoitQueLeSansAlcool() {
        cliquer("Non, continuer sans alcool")
        repeat(3) { cliquer("Continuer") }

        regle.onNodeWithText("Uniquement sans alcool").assertIsSelected()
        regle.onNodeWithText("Vins et cocktails").assertDoesNotExist()
    }

    @Test
    fun lesRegimesSeChoisissentCommeDesBoutonsRadio() {
        cliquer("Oui, j'ai 18 ans ou plus")
        cocher("Végétarien")
        cocher("Pescétarien")

        regle.onNodeWithText("Pescétarien").assertIsSelected()
        regle.onNodeWithText("Végétarien").assertIsNotSelected()
    }

    @Test
    fun leVegetalienCocheDOfficeCeQuIlExclutDeja() {
        cliquer("Oui, j'ai 18 ans ou plus")
        cocher("Végétalien")
        cliquer("Continuer")

        listOf("Sans lactose", "Sans porc", "Sans œufs", "Sans poisson", "Sans fruits de mer").forEach {
            regle.onNodeWithText(it).performScrollTo().assertIsOn().assertIsNotEnabled()
        }
        regle.onNodeWithText("Sans gluten").performScrollTo().assertIsOff()
        regle.onAllNodesWithText("Déjà exclu en végétalien").assertCountEquals(5)
    }

    @Test
    fun leRetourSystemeRevientPageParPage() {
        cliquer("Oui, j'ai 18 ans ou plus")
        cliquer("Continuer")
        cliquer("Continuer")
        regle.onNodeWithText("Qu'y a-t-il dans votre", substring = true).assertIsDisplayed()

        Espresso.pressBack()
        regle.onNodeWithText("Qu'évitez-vous", substring = true).assertIsDisplayed()

        Espresso.pressBack()
        regle.onNodeWithText("Comment mangez-vous", substring = true).assertIsDisplayed()
    }

    private fun cliquer(texte: String) {
        regle.onNodeWithText(texte).performClick()
    }

    private fun cocher(texte: String) {
        regle.onNodeWithText(texte).performScrollTo().performClick()
    }
}
