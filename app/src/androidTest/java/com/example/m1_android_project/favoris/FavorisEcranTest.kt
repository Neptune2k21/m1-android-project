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

    @Test
    fun lOngletMenusComposeEtOuvreUnMenuGarde() {
        var composer = false
        var ouvert = 0L
        val menu = com.example.m1_android_project.core.model.Menu(
            7, "Samedi soir", 6,
            mapOf(com.example.m1_android_project.core.model.PlaceMenu.Plat to com.example.m1_android_project.core.model.ElementMenu("mealdb:1", "Shakshuka")),
            creeLe = 0, garde = true,
        )
        compose.setContent {
            TableTheme {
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
                    menus = listOf(menu),
                    onOuvrirMenu = { ouvert = it },
                    onComposerMenu = { composer = true },
                )
            }
        }

        compose.onNodeWithText("Menus").performClick()
        compose.onNodeWithText("Composer un menu").performClick()
        compose.onNodeWithText("Shakshuka").performClick()

        assertEquals(true to 7L, composer to ouvert)
    }
}
