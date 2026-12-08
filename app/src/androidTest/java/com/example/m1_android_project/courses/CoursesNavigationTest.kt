package com.example.m1_android_project.courses

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.m1_android_project.MainActivity
import com.example.m1_android_project.core.data.CoursesRepository
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.lireQuantite
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class CoursesNavigationTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    @Inject lateinit var courses: CoursesRepository

    @Before
    fun init() {
        hilt.inject()
    }

    @Test
    fun laListeVideProposeLaCarteDuJour() {
        onglet().performClick()
        compose.onNodeWithText("Rien à acheter pour l'instant").assertIsDisplayed()
        compose.onNodeWithText("Voir la carte du jour").performClick()
        compose.onNodeWithText("Salade de pâtes").assertIsDisplayed()
    }

    @Test
    fun toutAdditionneLesPlatsEtUnPlatSeRecalcule() {
        ajouterDeuxPlats()
        compose.onNode(hasText("Courses") and hasText("2") and hasClickAction()).assertExists()
        onglet().performClick()

        compose.onNodeWithText("2 plats · 2 articles à prendre").assertIsDisplayed()
        compose.onNodeWithContentDescription("Fruits et légumes").assertIsDisplayed()
        compose.onNodeWithText("3").assertIsDisplayed()

        compose.onNodeWithText("Tajine").performClick().assertIsSelected()
        compose.onNodeWithText("Pour Tajine").assertIsDisplayed()
        compose.onNodeWithContentDescription("Une personne de plus").performClick()
        compose.onNodeWithText("Rice").assertDoesNotExist()
        // 1 oignon pour 2, donc 1 ½ pour 3 : on en achète 2
        compose.onNode(hasText("onion") and hasText("2")).assertIsDisplayed()
    }

    @Test
    fun cocherRetirerPuisAnnulerEtRetirerUnPlat() {
        ajouterDeuxPlats()
        onglet().performClick()

        compose.onNodeWithText("Onions").assertIsOff().performClick().assertIsOn()
        compose.onNodeWithText("2 plats · 1 article à prendre").assertIsDisplayed()
        compose.onNode(hasText("Courses") and hasText("1") and hasClickAction()).assertExists()

        compose.onNodeWithText("Retirer les articles cochés").performScrollTo().performClick()
        compose.onNodeWithText("Onions").assertDoesNotExist()
        compose.onNodeWithText("1 article retiré").assertIsDisplayed()
        compose.onNodeWithText("Annuler").performClick()
        compose.onNodeWithText("Onions").assertIsOn()

        compose.onNodeWithText("Salade").performClick()
        compose.onNodeWithText("Retirer ce plat").performScrollTo().performClick()
        compose.onNodeWithText("Plat retiré : Salade").assertIsDisplayed()
        compose.onNodeWithText("Tout").assertIsSelected()
        // Les oignons du tajine sont revenus cochés
        compose.onNodeWithText("1 plat · Tout est dans le panier").assertIsDisplayed()
    }

    @Test
    fun laFicheEnvoieCeQuiNEstPasCocheEtOuvreLaListe() {
        compose.onNodeWithText("Salade de pâtes").performClick()
        compose.onNodeWithContentDescription("Une personne de plus").performScrollTo().performClick()
        // L'étagère d'abord, la liste ensuite
        compose.onAllNodes(hasText("Salt") and isToggleable())[1].performScrollTo().performClick()

        compose.onNode(hasText("Ajouter à la liste") and hasText("1")).performClick()
        compose.onNodeWithText("1 ingrédient pour 5 personnes.").assertIsDisplayed()
        compose.onNodeWithText("Voir la liste").performClick()

        compose.onNodeWithText("1 plat · 1 article à prendre").assertIsDisplayed()
        compose.onNode(hasText("Farfalle", ignoreCase = true) and hasText("438\u00A0g")).assertIsDisplayed()
        compose.onNodeWithText("Salt").assertDoesNotExist()
    }

    private fun ajouterDeuxPlats() = runBlocking {
        courses.ajouterPlat(
            Recette("mealdb:1", "Salade", listOf(Ingredient("Onions", lireQuantite("2")), Ingredient("Rice", lireQuantite("200 g"))), listOf("Mix.")),
            4,
        )
        courses.ajouterPlat(Recette("mealdb:2", "Tajine", listOf(Ingredient("onion", lireQuantite("1"))), listOf("Simmer."), portionsBase = 2), 2)
    }

    private fun onglet() = compose.onNode(hasText("Courses") and hasClickAction())
}
