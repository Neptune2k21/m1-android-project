package com.example.m1_android_project.cuisine

import com.example.m1_android_project.core.model.*
import org.junit.Assert.*
import org.junit.Test

class PreparationTest {
    @Test fun portionsEtVerresPartentToujoursDesDosesDeReference() {
        val ingredient = Ingredient("Sugar", lireQuantite("20 g"))
        val recette = Recette("mealdb:1", "Cake", listOf(ingredient), listOf("Bake for 10 minutes."))
        val plat = recette.preparer(8)
        assertEquals(lireQuantite("40 g"), plat.ingredients.single().quantite)
        assertEquals(600, plat.etapes.single().durees.single().secondes.last)
        val cocktail = Cocktail("cocktaildb:1", "Drink", false, listOf(ingredient), listOf("Shake for 10 seconds."))
        assertEquals(lireQuantite("60 g"), cocktail.preparer(3).ingredients.single().quantite)
        assertEquals(10, cocktail.preparer(3).etapes.single().durees.single().secondes.last)
    }

    @Test fun quantitesLibresEtEtapesRestentIntactes() {
        val ingredient = Ingredient("Salt", lireQuantite("to taste"))
        val recette = Recette("mealdb:1", "Soup", listOf(ingredient), listOf("Stir.", "Serve."))
        val preparation = recette.preparer(2)
        assertEquals(listOf(ingredient), preparation.ingredients)
        assertEquals(recette.etapes, preparation.etapes.map { it.texte })
    }

    @Test fun rapprocheLesIngredientsDesEtapesSansInventerDeCorrespondance() {
        val recette = Recette("mealdb:52777", "Mediterranean Pasta Salad", listOf(
            Ingredient("Eggs", lireQuantite("2")),
            Ingredient("Cherry Tomatoes", lireQuantite("250 g")),
            Ingredient("Fresh Basil", lireQuantite("1 bunch")),
            Ingredient("Sugar", lireQuantite("20 g")),
        ), listOf("Beat the EGG, then quarter the tomatoes.", "Scatter fresh basil on top."))
        val preparation = recette.preparer(8)
        assertEquals(listOf("Eggs", "Cherry Tomatoes"), preparation.ingredientsEtape(0).map { it.nom })
        assertEquals(lireQuantite("4"), preparation.ingredientsEtape(0).first().quantite)
        assertEquals(lireQuantite("500 g"), preparation.ingredientsEtape(0)[1].quantite)
        assertEquals(listOf("Fresh Basil"), preparation.ingredientsEtape(1).map { it.nom })
        assertTrue(preparation.ingredientsEtape(99).isEmpty())
    }

    @Test fun rapprocheLaShakshoukaMealDbEtRespecteLaQuantite() {
        // Extraits de la réponse MealDB lookup-53215.json conservée dans test/resources.
        val recette = Recette("mealdb:53215", "Shakshouka", listOf(
            Ingredient("Tomato", lireQuantite("250g")),
            Ingredient("Extra Virgin Olive Oil", lireQuantite("40 ml")),
            Ingredient("Egg", lireQuantite("4")),
            Ingredient("Garlic Clove", lireQuantite("4 sliced")),
            Ingredient("Black Pepper", lireQuantite("to taste")),
        ), listOf(
            "First, pan fry the black pepper and garlic over a dry medium heat until fragrant.",
            "Add a good amount of extra virgin olive oil and infuse for a minute.",
            "Make craters for the eggs and lower the heat.",
            "Serve with flatbread. Enjoy!",
        ))
        val preparation = recette.preparer(8)
        assertEquals(listOf("Black Pepper", "Garlic Clove"), preparation.ingredientsEtape(0).map { it.nom }.sorted())
        assertEquals(listOf("Extra Virgin Olive Oil"), preparation.ingredientsEtape(1).map { it.nom })
        assertEquals(lireQuantite("80 ml"), preparation.ingredientsEtape(1).single().quantite)
        assertEquals(listOf("Egg"), preparation.ingredientsEtape(2).map { it.nom })
        assertTrue(preparation.ingredientsEtape(3).isEmpty())
    }

    @Test fun reconnaitUnNomComposeQuandLeTexteNeGardeQueLesDerniersMots() {
        val preparation = Preparation("Salade", listOf(Ingredient("Extra Virgin Olive Oil")),
            listOf(EtapePreparation("Drizzle with olive oil.")))
        assertEquals("Extra Virgin Olive Oil", preparation.ingredientsEtape(0).single().nom)
    }

    @Test fun eviteLesMorceauxDeMotsEtLesTermesComposesTropGeneriques() {
        val preparation = Preparation("Test", listOf(
            Ingredient("Egg"), Ingredient("Olive Oil"), Ingredient("Tomato Sauce"),
        ), listOf(EtapePreparation("Add eggplant, oil and tomatoes.")))
        assertTrue(preparation.ingredientsEtape(0).isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun refuseZeroVerre() {
        Cocktail("cocktaildb:1", "Drink", false, emptyList(), listOf("Mix.")).preparer(0)
    }
}
