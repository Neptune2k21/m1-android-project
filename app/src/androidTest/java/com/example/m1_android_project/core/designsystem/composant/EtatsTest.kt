package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class EtatsTest {

    @get:Rule
    val regle = createComposeRule()

    @Test
    fun lActionDuBandeauEstUnBoutonDeQuaranteHuitDp() {
        var essais = 0
        regle.setContent {
            TableTheme { Bandeau("Hors ligne", "Dernière version enregistrée.", action = "Réessayer", onAction = { essais++ }) }
        }

        regle.onNodeWithText("Réessayer")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertEquals(1, essais)
    }

    @Test
    fun lEtatVideAnnonceSonTitreEtProposeSonAction() {
        var clics = 0
        regle.setContent {
            TableTheme {
                EtatVide(
                    rubrique = "Vos favoris",
                    titre = "La carte est encore blanche.",
                    texte = "Touchez le cœur d'un plat pour l'inscrire ici.",
                    action = "Voir la carte du jour",
                    onAction = { clics++ },
                )
            }
        }

        regle.onNodeWithText("La carte est encore blanche.").assert(isHeading())
        regle.onNodeWithText("Voir la carte du jour").assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(1, clics)
    }

    @Test
    fun laDateDuBandeauEstUnTitre() {
        regle.setContent {
            TableTheme { BandeauDate(LocalDate.of(2026, 11, 5), meteo = "13° éclaircies") }
        }

        regle.onNode(isHeading()).assertExists()
    }
}
