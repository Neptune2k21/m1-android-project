package com.example.m1_android_project.explorer

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.state.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ExplorerEcranTest {
    @get:Rule val compose = createComposeRule()
    private val recette = Recette("mealdb:1", "Shakshuka", emptyList(), emptyList())

    @Test fun rechercheRetraitDuFiltreEtOuvertureEnClair() {
        var texte = ""
        var ouvert = ""
        var retire: Regime? = null
        compose.setContent {
            TableTheme {
                ExplorerEcran(EtatExplorer(regimes = setOf(Regime.SansGluten), resultats = UiState.Contenu(
                    listOf(PlatExplorer(recette, Compatibilite.Compatible, emptySet())))),
                    { texte = it }, { ouvert = it }, {}, {}, {}, {}, { retire = it }, {}, {})
            }
        }
        compose.onNode(hasSetTextAction()).performTextInput("chicken")
        assertEquals("chicken", texte)
        compose.onNodeWithText("Sans gluten").performClick()
        assertEquals(Regime.SansGluten, retire)
        compose.onNodeWithText("Shakshuka").performClick()
        assertEquals(recette.id, ouvert)
    }

    @Test fun horsLigneAvecReessaiEnSombre() {
        var essais = 0
        afficher(EtatExplorer(resultats = UiState.Erreur(AppError.HorsLigne)), true) { essais++ }
        compose.onNodeWithText("Pas de réseau, pas de service.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Réessayer").performScrollTo().performClick()
        assertEquals(1, essais)
        compose.onNodeWithText("Aucun plat", substring = true).assertDoesNotExist()
    }

    @Test fun ongletsBoissonsRestentExplicites() {
        afficher(EtatExplorer(resultats = UiState.Contenu(emptyList())), false)
        compose.onNodeWithText("Cocktails").performClick()
        compose.onNodeWithText("Ce catalogue arrive prochainement.").assertIsDisplayed()
        compose.onNodeWithText("Vins").performClick()
        compose.onNodeWithText("Ce catalogue arrive prochainement.").assertIsDisplayed()
    }

    private fun afficher(etat: EtatExplorer, sombre: Boolean, reessayer: () -> Unit = {}) {
        compose.setContent {
            TableTheme(sombre = sombre) { ExplorerEcran(etat, {}, {}, {}, reessayer, {}, {}, {}, {}, {}) }
        }
    }
}
