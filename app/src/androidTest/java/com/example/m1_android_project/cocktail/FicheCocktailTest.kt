package com.example.m1_android_project.cocktail

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.state.*
import org.junit.Rule
import org.junit.Test

class FicheCocktailTest {
    @get:Rule val compose = createComposeRule()
    private val cocktail = Cocktail("cocktaildb:11000", "Mojito", true,
        listOf(Ingredient("Lime", lireQuantite("1"))), listOf("Mélanger."), verre = "Highball glass")

    @Test fun contenuEtBandeauHorsLigne() {
        afficher(UiState.Contenu(FicheCocktail.Visible(cocktail), AppError.HorsLigne))
        compose.onNodeWithText("Mojito").assertIsDisplayed()
        compose.onNodeWithText("Hors ligne").assertIsDisplayed()
        compose.onNodeWithText("Avec alcool").assertExists()
        compose.onNodeWithText("Highball glass").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Mélanger.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("L’abus d’alcool est dangereux pour la santé. À consommer avec modération.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test fun sansAlcoolSansMentionSanitaireEnSombre() {
        afficher(UiState.Contenu(FicheCocktail.Visible(cocktail.copy(contientAlcool = false))), sombre = true)
        compose.onNodeWithText("Sans alcool").assertExists()
        compose.onNodeWithText("Avec alcool").assertDoesNotExist()
        compose.onNodeWithText("L’abus d’alcool est dangereux pour la santé. À consommer avec modération.")
            .assertDoesNotExist()
    }

    @Test fun masqueNeReveleAucunDetail() {
        afficher(UiState.Contenu(FicheCocktail.Masque))
        compose.onNodeWithText("Mojito").assertDoesNotExist()
        compose.onNodeWithText("Lime").assertDoesNotExist()
        compose.onNodeWithText("Cette boisson ne correspond pas à votre profil.").assertIsDisplayed()
    }

    private fun afficher(etat: UiState<FicheCocktail>, sombre: Boolean = false) {
        compose.setContent {
            TableTheme(sombre = sombre) {
                FicheCocktailEcran(cocktail.id, etat, {}, {})
            }
        }
    }
}
