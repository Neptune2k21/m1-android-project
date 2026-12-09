package com.example.m1_android_project.reglages

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.preferences.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ReglagesEcranTest {
    @get:Rule val compose = createComposeRule()

    @Test fun majeurPeutChangerLesChoixEnJour() = verifier(false, Majorite.Majeur)
    @Test fun mineurGardeLeSansAlcoolEnNuit() = verifier(true, Majorite.Mineur)

    private fun verifier(sombre: Boolean, majorite: Majorite) {
        var theme: Theme? = null
        var alcool: Boolean? = null
        var retour = false
        compose.setContent {
            TableTheme(sombre = sombre) {
                ReglagesEcran(
                    EtatReglages(PreferencesUtilisateur(Profil(majorite = majorite))),
                    onRetour = { retour = true }, onRegime = {}, onEviction = {}, onEquipement = {},
                    onAlcool = { alcool = it }, onTheme = { theme = it }, onHaptique = {}, onReessayer = {},
                )
            }
        }
        compose.onNodeWithText("Uniquement sans alcool").performScrollTo()
        if (majorite == Majorite.Mineur) {
            compose.onNode(hasText("Uniquement sans alcool") and isToggleable()).assertIsNotEnabled().assertIsOn()
            assertNull(alcool)
        } else {
            compose.onNodeWithText("Uniquement sans alcool").performClick()
            assertEquals(true, alcool)
        }
        compose.onNodeWithText("Nuit").performScrollTo().performClick()
        assertEquals(Theme.Sombre, theme)
        compose.onNodeWithContentDescription("Retour").performClick()
        assertTrue(retour)
    }
}
