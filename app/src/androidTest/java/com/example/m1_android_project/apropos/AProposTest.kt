package com.example.m1_android_project.apropos

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AProposTest {
    @get:Rule val compose = createComposeRule()

    @Test fun pageClaire() = verifier(false)
    @Test fun pageSombre() = verifier(true)

    private fun verifier(sombre: Boolean) {
        var retour = false
        var lien = ""
        compose.setContent {
            TableTheme(sombre = sombre) {
                AProposEcran("1.2.3", listOf(Notice("coil", "Coil", "3.6.3", "Coil contributors",
                    listOf(Licence("Apache 2.0", "Texte de licence", null)))), "SIL OFL 1.1", true,
                    onRetour = { retour = true }, onLien = { lien = it })
            }
        }
        compose.onNodeWithText("Version 1.2.3").assertIsDisplayed()
        compose.onNodeWithText("TheMealDB").performClick()
        assertTrue(lien.startsWith("https://"))
        compose.onNodeWithText("Mentions").performScrollTo().assertIsDisplayed()
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Coil"))
        compose.onNodeWithText("Coil").performClick()
        compose.onNodeWithText("Apache 2.0\n\nTexte de licence").assertExists()
        compose.onNodeWithText("Fermer").performClick()
        compose.onNodeWithContentDescription("Retour").performClick()
        assertTrue(retour)
    }

    @Test fun noticesEtPolicesSontEmbarquees() {
        val contexte = InstrumentationRegistry.getInstrumentation().targetContext
        val notices = contexte.resources.openRawResource(R.raw.aboutlibraries).bufferedReader().use { lireNotices(it.readText()) }
        for (nom in listOf("coil", "retrofit", "rive")) {
            assertTrue(nom, notices.any { it.id.contains(nom, ignoreCase = true) })
        }
        assertTrue(notices.size > 30)
        assertTrue("Une notice manque", notices.all { it.licences.isNotEmpty() && it.licences.all { l -> l.texte.isNotBlank() } })
        for (police in listOf("onest", "schibsted")) {
            val licence = contexte.assets.open("licences/$police.txt").bufferedReader().use { it.readText() }
            assertTrue(licence.contains("SIL OPEN FONT LICENSE"))
            assertTrue(licence.contains("Copyright"))
        }
    }
}
