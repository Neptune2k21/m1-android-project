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

    @Test(expected = IllegalArgumentException::class)
    fun refuseZeroVerre() {
        Cocktail("cocktaildb:1", "Drink", false, emptyList(), listOf("Mix.")).preparer(0)
    }
}
