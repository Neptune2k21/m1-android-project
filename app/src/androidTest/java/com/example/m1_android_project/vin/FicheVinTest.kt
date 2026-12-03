package com.example.m1_android_project.vin

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.state.UiState
import org.junit.Rule
import org.junit.Test

class FicheVinTest {
    @get:Rule val compose = createComposeRule()
    private val vin = Vin("vin:merlot", "Merlot souple", "Merlot", CouleurVin.Rouge,
        "Fruits rouges et tanins souples", listOf("Volaille rôtie"),
        photoUrl = "file:///android_asset/vins/rouge.jpg", temperatureServiceCelsius = 16)

    @Test fun ficheClaireAfficheDetailsEtMention() = verifier(false)
    @Test fun ficheSombreAfficheDetailsEtMention() = verifier(true)

    private fun verifier(sombre: Boolean) {
        compose.setContent {
            TableTheme(sombre = sombre) {
                FicheVinEcran(vin.id, UiState.Contenu(FicheVin.Visible(vin)), {}, {})
            }
        }
        compose.onNodeWithText("Merlot souple").assertIsDisplayed()
        compose.onNodeWithText("Rouge").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("16 °C").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(vin.profilGustatif).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Volaille rôtie").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("L’abus d’alcool est dangereux pour la santé. À consommer avec modération.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test fun profilMasqueSansNomNiMention() {
        compose.setContent { TableTheme {
            FicheVinEcran(vin.id, UiState.Contenu(FicheVin.Masque), {}, {})
        } }
        compose.onNodeWithText("Merlot souple").assertDoesNotExist()
        compose.onNodeWithText("Cette boisson ne correspond pas à votre profil.").assertIsDisplayed()
    }

    @Test fun erreurLecturePermetRelance() {
        var tentatives = 0
        compose.setContent { TableTheme {
            FicheVinEcran(vin.id, UiState.Contenu(FicheVin.EchecLecture), {}, { tentatives++ })
        } }
        compose.onNodeWithText("Réessayer").performClick()
        compose.runOnIdle { org.junit.Assert.assertEquals(1, tentatives) }
    }
}
