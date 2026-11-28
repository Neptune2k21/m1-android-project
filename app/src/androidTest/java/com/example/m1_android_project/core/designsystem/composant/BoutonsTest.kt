package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.core.designsystem.icone.Picto
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BoutonsTest {

    @get:Rule
    val regle = createComposeRule()

    @Test
    fun leBoutonPrincipalSAnnonceCommeBoutonEtReagit() {
        var clics = 0
        regle.setContent {
            TableTheme { BoutonPrincipal("Continuer", onClick = { clics++ }, fleche = true) }
        }

        regle.onNodeWithText("Continuer")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertEquals(1, clics)
    }

    @Test
    fun unBoutonInactifNeReagitPas() {
        var clics = 0
        regle.setContent {
            TableTheme { BoutonSecondaire("Cuisiner", onClick = { clics++ }, actif = false) }
        }

        regle.onNodeWithText("Cuisiner").assertIsNotEnabled().performClick()
        assertEquals(0, clics)
    }

    @Test
    fun leBoutonIconeSeDecritEtFaitQuaranteHuitDp() {
        regle.setContent {
            TableTheme { BoutonIcone(Picto.Panier, "Ajouter aux courses", onClick = {}) }
        }

        regle.onNodeWithContentDescription("Ajouter aux courses")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
    }

    @Test
    fun leCoeurSeCocheEtAnnonceSiLePlatEstEnFavori() {
        var favori by mutableStateOf(false)
        regle.setContent {
            TableTheme { BoutonFavori(favori, onFavoriChange = { favori = it }, surPhoto = true) }
        }

        regle.onNodeWithContentDescription("Favori")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Pas dans vos favoris"))
            .assertIsOff()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
            .assertIsOn()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Dans vos favoris"))
    }

    @Test
    fun leCompteurAnnonceLesPersonnesEtSArreteAuMinimum() {
        var portions by mutableIntStateOf(2)
        regle.setContent {
            TableTheme { CompteurPortions(portions, onPortionsChange = { portions = it }) }
        }

        regle.onNodeWithContentDescription("2 personnes").assertExists()
        regle.onNodeWithContentDescription("Une personne de moins").performClick()
        regle.onNodeWithContentDescription("1 personne").assertExists()
        regle.onNodeWithContentDescription("Une personne de moins").assertIsNotEnabled()
        regle.onNodeWithContentDescription("Une personne de plus")
            .assertIsEnabled()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
    }
}
