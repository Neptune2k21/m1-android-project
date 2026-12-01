package com.example.m1_android_project.core.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StateScreenTest {

    @get:Rule
    val regle = createComposeRule()

    private var essais = 0

    @Test
    fun laTableNeSeDresseQuApresQuatreCentsMillisecondes() {
        regle.mainClock.autoAdvance = false
        regle.setContent { Ecran(UiState.Chargement) }

        regle.mainClock.advanceTimeBy(300)
        regle.onNodeWithText("ON DRESSE LA TABLE").assertDoesNotExist()
        regle.mainClock.advanceTimeBy(200)
        regle.onNodeWithText("ON DRESSE LA TABLE").assertExists()
    }

    @Test
    fun uneErreurSansCacheProposeDeReessayer() {
        regle.setContent { Ecran(UiState.Erreur(AppError.HorsLigne)) }

        regle.onNodeWithText("Pas de réseau, pas de service.").assertExists()
        regle.onNodeWithText("Réessayer").performClick()
        assertEquals(1, essais)
    }

    @Test
    fun uneFicheInconnueDeLaSourceLeDit() {
        regle.setContent { Ecran(UiState.Erreur(AppError.Introuvable)) }

        regle.onNodeWithText("Cette fiche n'est plus à la carte.").assertExists()
    }

    @Test
    fun leContenuEnCacheResteAfficheSousLeBandeauHorsLigne() {
        regle.setContent { Ecran(UiState.Contenu("Salade de pâtes", AppError.HorsLigne)) }

        regle.onNodeWithText("Salade de pâtes").assertExists()
        regle.onNodeWithText("Hors ligne").assertExists()
        regle.onNodeWithText("Réessayer").performClick()
        assertEquals(1, essais)
    }

    @Test
    fun sansErreurLeContenuSAfficheSansBandeau() {
        regle.setContent { Ecran(UiState.Contenu("Salade de pâtes")) }

        regle.onNodeWithText("Salade de pâtes").assertExists()
        regle.onNodeWithText("Réessayer").assertDoesNotExist()
    }

    @Composable
    private fun Ecran(etat: UiState<String>) = TableTheme {
        StateScreen(etat, onReessayer = { essais++ }) { Text(it) }
    }
}
