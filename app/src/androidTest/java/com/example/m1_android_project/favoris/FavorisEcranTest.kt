package com.example.m1_android_project.favoris

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FavorisEcranTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun ongletsPlatsBoissonsMenusEtEtatVideEnSombre() {
        compose.setContent {
            TableTheme(sombre = true) {
                FavorisEcran(
                    plats = emptyList(),
                    boissons = emptyList(),
                    idsPlats = emptySet(),
                    idsBoissons = emptySet(),
                    onOuvrirPlat = {},
                    onOuvrirCocktail = {},
                    onOuvrirVin = {},
                    onBasculerPlat = {},
                    onBasculerBoisson = {},
                )
            }
        }

        compose.onNodeWithText("Plats").assertExists()
        compose.onNodeWithText("Boissons").performClick()
        compose.onNodeWithText("Aucune boisson favorite pour le moment.").assertIsDisplayed()
        compose.onNodeWithText("Menus").performClick()
        compose.onNodeWithText("Les menus favoris apparaîtront ici.").assertIsDisplayed()
    }

    @Test
    fun uneCarteOuvreLaFicheEtSonCoeurRetireLeFavori() {
        val platId = "mealdb:52777"
        var ficheOuverte = ""
        var favoriRetire = ""

        compose.setContent {
            TableTheme {
                FavorisEcran(
                    plats = listOf(
                        com.example.m1_android_project.core.model.Recette(
                            id = platId,
                            nom = "Salade de pâtes",
                            ingredients = emptyList(),
                            etapes = emptyList(),
                        ),
                    ),
                    boissons = emptyList(),
                    idsPlats = setOf(platId),
                    idsBoissons = emptySet(),
                    onOuvrirPlat = { ficheOuverte = it },
                    onOuvrirCocktail = {},
                    onOuvrirVin = {},
                    onBasculerPlat = { favoriRetire = it },
                    onBasculerBoisson = {},
                )
            }
        }

        compose.onNodeWithText("Salade de pâtes").performClick()
        assertEquals(platId, ficheOuverte)
        compose.onNode(hasContentDescription("Favori")).performClick()
        assertEquals(platId, favoriRetire)
    }
}
