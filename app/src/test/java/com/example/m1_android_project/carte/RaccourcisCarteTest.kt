package com.example.m1_android_project.carte

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Une faute de frappe dans un raccourci ouvrirait un Explorer vide */
class RaccourcisCarteTest {

    @Test
    fun `chaque envie filtre soit une categorie MealDB soit un regime`() {
        envies.forEach { envie ->
            assertTrue("${envie.libelle} : une catégorie ou un régime", (envie.categorie == null) != (envie.regime == null))
            envie.categorie?.let { assertTrue("$it n'est pas une catégorie MealDB", it in CATEGORIES_MEALDB) }
        }
        assertEquals(envies.size, envies.map { it.libelle }.toSet().size)
    }

    @Test
    fun `les pays en vedette sont des codes ISO distincts`() {
        val iso = Locale.getISOCountries().toSet()
        paysEnVedette.forEach { assertTrue("${it.code} n'est pas un code ISO", it.code in iso) }
        assertEquals(paysEnVedette.size, paysEnVedette.map { it.code }.toSet().size)
    }

    private companion object {
        val CATEGORIES_MEALDB = setOf(
            "Beef", "Breakfast", "Chicken", "Dessert", "Goat", "Lamb", "Miscellaneous",
            "Pasta", "Pork", "Seafood", "Side", "Starter", "Vegan", "Vegetarian",
        )
    }
}
