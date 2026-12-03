package com.example.m1_android_project.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.Quantite
import java.math.BigDecimal
import org.junit.Rule
import org.junit.Test

class QuantitesAffichageTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun tasseEtPieceAffichentLeNombreUneSeuleFoisEtLeBonAccord() {
        compose.setContent {
            TableTheme {
                Column {
                    Text(texteQuantite(Quantite.Numerique(BigDecimal("1"), "cup")))
                    Text(texteQuantite(Quantite.Numerique(BigDecimal("2"), "cup")))
                    Text(texteQuantite(Quantite.Numerique(BigDecimal("1.5"), "cup")))
                    Text(texteQuantite(Quantite.Numerique(BigDecimal("1"), "piece")))
                    Text(texteQuantite(Quantite.Numerique(BigDecimal("3"), "piece")))
                    Text(texteQuantite(Quantite.Numerique(BigDecimal("1.5"), "piece")))
                }
            }
        }

        compose.onNodeWithText("1\u00A0tasse").assertIsDisplayed()
        compose.onNodeWithText("2\u00A0tasses").assertIsDisplayed()
        compose.onNodeWithText("1\u00A0½\u00A0tasses").assertIsDisplayed()
        compose.onNodeWithText("1\u00A0pièce").assertIsDisplayed()
        compose.onNodeWithText("3\u00A0pièces").assertIsDisplayed()
        compose.onNodeWithText("1\u00A0½\u00A0pièces").assertIsDisplayed()
    }
}
