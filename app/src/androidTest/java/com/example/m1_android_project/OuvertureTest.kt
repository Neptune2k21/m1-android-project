package com.example.m1_android_project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import com.example.m1_android_project.core.testing.FauxProfilRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class OuvertureTest {

    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    // L'activité se lance dans chaque test, une fois le profil choisi
    @get:Rule(order = 1)
    val regle = createEmptyComposeRule()

    @Inject
    lateinit var profils: FauxProfilRepository

    @Before
    fun injecter() {
        hilt.inject()
    }

    @Test
    fun unPremierLancementPasseParLaNappePuisLAge() {
        profils.termine.value = false

        ActivityScenario.launch(MainActivity::class.java).use {
            attendreLAge()
            regle.onNode(hasText("Explorer") and hasClickAction()).assertDoesNotExist()
        }
    }

    @Test
    fun lesLancementsSuivantsOuvrentLaCarte() {
        ActivityScenario.launch(MainActivity::class.java).use {
            regle.onNodeWithText("Ouvrir une fiche d'exemple").assertIsDisplayed()
        }
    }

    @Test
    fun leRetourDepuisLAgeQuitteLAppSansRevoirLaNappe() {
        profils.termine.value = false

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            attendreLAge()
            Espresso.pressBackUnconditionally()

            assertEquals(Lifecycle.State.DESTROYED, scenario.state)
        }
    }

    // La nappe dure 3,3 s, et elle est sautée si les animations sont coupées
    private fun attendreLAge() = regle.waitUntil(timeoutMillis = 10_000) {
        regle.onAllNodes(hasText("Oui, j'ai 18 ans ou plus")).fetchSemanticsNodes().isNotEmpty()
    }
}
