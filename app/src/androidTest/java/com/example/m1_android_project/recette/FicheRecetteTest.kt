package com.example.m1_android_project.recette

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.Compatibilite
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.Remplacement
import com.example.m1_android_project.core.model.Substitution
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FicheRecetteTest {

    @get:Rule
    val regle = createComposeRule()

    private var essais = 0
    private var portions: Int? = null
    private val coches = mutableListOf<Pair<Int, Boolean>>()
    private var ajouts = 0
    private var listeOuverte = 0

    private val recette = Recette(
        id = "mealdb:52777",
        nom = "Salade de pâtes",
        ingredients = listOf(Ingredient("farfalle", lireQuantite("350 g")), Ingredient("salt", lireQuantite("to taste"))),
        etapes = listOf("Faire cuire les pâtes.", "Mélanger."),
        pays = "IT",
        categorie = "Seafood",
    )

    @Test
    fun laFicheMontreSesIngredientsEtSesEtapes() {
        afficher(UiState.Contenu(FicheRecette(recette)))

        regle.onNodeWithText("Salade de pâtes").assertIsDisplayed()
        regle.onAllNodesWithText("350\u00A0g").assertCountEquals(2)
        regle.onNodeWithText("Mélanger.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun lesQuantitesSuiventLeNombreDePersonnes() {
        afficher(UiState.Contenu(FicheRecette(recette, portions = 6)))

        regle.onAllNodesWithText("525\u00A0g").assertCountEquals(2)
        regle.onNodeWithContentDescription("Une personne de plus").performScrollTo().performClick()

        assertEquals(7, portions)
    }

    @Test
    fun cocherUnIngredientDeLaListe() {
        afficher(UiState.Contenu(FicheRecette(recette)))

        // L'étagère d'abord, la liste ensuite
        regle.onAllNodes(hasText("Farfalle") and isToggleable())[1].performScrollTo().performClick()

        assertEquals(listOf(0 to true), coches)
    }

    @Test
    fun horsLigneLaFicheEnCacheResteAvecSonBandeau() {
        afficher(UiState.Contenu(FicheRecette(recette), AppError.HorsLigne))

        regle.onNodeWithText("Salade de pâtes").assertIsDisplayed()
        regle.onNodeWithText("Hors ligne").assertIsDisplayed()
        regle.onNodeWithText("Réessayer").performClick()

        assertEquals(1, essais)
    }

    @Test
    fun lEnTeteDitLesTempsLeMaterielEtLeProfil() {
        val etapes = listOf(
            "Cook the pasta in a saucepan for 10 minutes.",
            "Blitz the basil in a blender until smooth.",
            "Let it rest for 30 minutes.",
        )
        afficher(
            UiState.Contenu(
                FicheRecette(
                    recette.copy(etapes = etapes),
                    profil = Profil(regimes = setOf(Regime.SansGluten), equipements = setOf(Equipement.Plaques)),
                    compatibilite = Compatibilite.Adaptable(listOf(Substitution("farfalle", Remplacement.PatesSansGluten))),
                ),
            ),
        )

        regle.onNodeWithText("10\u00A0min").assertIsDisplayed()
        regle.onNodeWithText("30\u00A0min").assertIsDisplayed()
        regle.onNodeWithText("Il vous manque\u00A0: mixeur.").performScrollTo().assertIsDisplayed()
        regle.onNodeWithText("Remplacez farfalle par des pâtes sans gluten.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun sansDureeNiMaterielEcritsLEnTeteNInventeRien() {
        afficher(UiState.Contenu(FicheRecette(recette)))

        regle.onNodeWithText("PRÉPARATION").assertDoesNotExist()
        regle.onNodeWithText("MATÉRIEL").assertDoesNotExist()
        regle.onNodeWithText("FICHE N° 52777").assertDoesNotExist()
    }

    @Test
    fun leBoutonCompteLesIngredientsNonCoches() {
        afficher(UiState.Contenu(FicheRecette(recette, coches = setOf(1))))

        regle.onNode(hasText("Ajouter à la liste") and hasText("1")).assertIsDisplayed().performClick()

        assertEquals(1, ajouts)
    }

    @Test
    fun toutCocheRienNePart() {
        afficher(UiState.Contenu(FicheRecette(recette, coches = setOf(0, 1))))

        regle.onNodeWithText("Ajouter à la liste").assertIsNotEnabled()
    }

    @Test
    fun leBandeauConfirmeEtOuvreLaListe() {
        afficher(UiState.Contenu(FicheRecette(recette)), AjoutCourses(ingredients = 2, portions = 4, misAJour = true))

        regle.onNodeWithText("Liste mise à jour").assertIsDisplayed()
        regle.onNodeWithText("2 ingrédients pour 4 personnes.").assertIsDisplayed()
        regle.onNodeWithText("Voir la liste").performClick()

        assertEquals(1, listeOuverte)
    }

    @Test
    fun sansCacheLArdoiseProposeDeReessayer() {
        afficher(UiState.Erreur(AppError.HorsLigne))

        regle.onNodeWithText("Pas de réseau, pas de service.").assertIsDisplayed()
        regle.onNodeWithText("Réessayer").performClick()

        assertEquals(1, essais)
    }

    private fun afficher(etat: UiState<FicheRecette>, ajout: AjoutCourses? = null) = regle.setContent {
        TableTheme {
            FicheRecetteEcran(
                id = recette.id,
                etat = etat,
                onRetour = {},
                onReessayer = { essais++ },
                onPortionsChange = { portions = it },
                onCocheChange = { index, coche -> coches += index to coche },
                ajout = ajout,
                onAjouterAuxCourses = { ajouts++ },
                onOuvrirCourses = { listeOuverte++ },
            )
        }
    }
}
