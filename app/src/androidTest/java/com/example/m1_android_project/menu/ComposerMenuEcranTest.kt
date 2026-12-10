package com.example.m1_android_project.menu

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import com.example.m1_android_project.core.state.UiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ComposerMenuEcranTest {
    @get:Rule
    val compose = createComposeRule()

    private val vide = Menu(1, "Samedi soir", 6, emptyMap(), creeLe = 0)

    @Test
    fun un_menu_vide_propose_chaque_place_et_ne_part_nulle_part() {
        var choisie: PlaceMenu? = null
        afficher(MenuCompose(vide), onChoisir = { choisie = it })

        compose.onNodeWithText("Samedi soir · 6 convives").assertIsDisplayed()
        compose.onNodeWithText("Choisir un dessert").performScrollTo().performClick()
        assertEquals(PlaceMenu.Dessert, choisie)
        compose.onNodeWithText("Courses").assertIsNotEnabled()
        compose.onNodeWithText("Partager le menu").assertIsNotEnabled()
    }

    @Test
    fun un_vin_montre_son_alternative_et_la_mention_sanitaire() {
        val menu = vide.copy(elements = mapOf(PlaceMenu.Boisson to ElementMenu("vin:merlot", "Merlot souple", parAccord = true)))
        afficher(MenuCompose(menu, details = DetailsMenu(alcool = true, sansAlcool = "Lemonade")))

        compose.onNodeWithText("Merlot souple").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("ou Lemonade").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("L’abus d’alcool est dangereux pour la santé. À consommer avec modération.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun le_partage_envoie_une_ligne_par_place() {
        var texte = ""
        val menu = vide.copy(elements = mapOf(PlaceMenu.Plat to ElementMenu("mealdb:1", "Shakshuka"), PlaceMenu.Dessert to ElementMenu("mealdb:2", "Affogato")))
        afficher(MenuCompose(menu), onPartager = { texte = it })

        compose.onNodeWithText("Partager le menu").performClick()

        assertEquals("Samedi soir · 6 convives\nPlat : Shakshuka\nDessert : Affogato", texte)
    }

    @Test
    fun modifier_ouvre_l_occasion_et_les_convives() {
        var change: Pair<String?, Int>? = null
        afficher(MenuCompose(vide), onChanger = { occasion, convives -> change = occasion to convives })

        compose.onNodeWithText("Modifier").performClick()
        compose.onNodeWithText("Les convives").assertIsDisplayed()
        compose.onNodeWithText("Valider").performClick()

        assertEquals("Samedi soir" to 6, change)
    }

    private fun afficher(
        compose: MenuCompose,
        onChoisir: (PlaceMenu) -> Unit = {},
        onPartager: (String) -> Unit = {},
        onChanger: (String?, Int) -> Unit = { _, _ -> },
    ) {
        this.compose.setContent {
            TableTheme {
                ComposerMenuEcran(
                    etat = UiState.Contenu(compose),
                    avis = null,
                    onRetour = {},
                    onChoisir = onChoisir,
                    onRetirer = {},
                    onOuvrirFiche = {},
                    onChanger = onChanger,
                    onBasculerFavori = {},
                    onEnvoyer = {},
                    onOuvrirCourses = {},
                    onPartager = onPartager,
                )
            }
        }
    }
}
