package com.example.m1_android_project.premierlancement

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.example.m1_android_project.core.data.ProfilRepositoryDataStore
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.preferences.StockagePreferences
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test


class PremierLancementTest {

    @get:Rule
    val regle = createComposeRule()

    // Un vrai DataStore dans un fichier propre à chaque test
    private val fichier = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir, "test_${UUID.randomUUID()}.preferences_pb")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val profils = ProfilRepositoryDataStore(StockagePreferences(PreferenceDataStoreFactory.create(scope = scope) { fichier }))
    private lateinit var viewModel: PremierLancementViewModel
    private var termine = false

    @After
    fun nettoyer() {
        scope.cancel()
        fichier.delete()
    }

    @Before
    fun lancer() {
        viewModel = PremierLancementViewModel(profils)
        regle.setContent {
            TableTheme {
                PremierLancementRoute(onTermine = { termine = true }, viewModel = viewModel)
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
        assertTrue(runBlocking { profils.premierLancementTermine.first() })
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
