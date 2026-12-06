package com.example.m1_android_project.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CoursesTest {

    @Test
    fun `un meme ingredient dans la meme unite s additionne`() {
        val lignes = regrouper(listOf(article("Butter", "25g", 1), article("butter", "50 grams", 2)))

        assertEquals(listOf(LigneCourses("Butter", lireQuantite("75 g"), false, listOf(1, 2))), lignes)
    }

    @Test
    fun `deux unites differentes restent sur deux lignes`() {
        val lignes = regrouper(listOf(article("Flour", "200 g", 1), article("Flour", "0.5 kg", 2)))

        assertEquals(listOf(lireQuantite("200 g"), lireQuantite("0.5 kg")), lignes.map { it.quantite })
    }

    @Test
    fun `le pluriel et la casse ne separent pas un ingredient`() {
        val lignes = regrouper(listOf(article("Eggs", "2", 1), article("egg", "1", 2)))

        assertEquals(listOf("Eggs" to lireQuantite("3")), lignes.map { it.nom to it.quantite })
    }

    @Test
    fun `une ligne cochee ne s additionne pas a une ligne a prendre`() {
        val lignes = regrouper(listOf(article("Milk", "200 ml", 1, coche = true), article("Milk", "100 ml", 2), article("milk", "50 ml", 3, coche = true)))

        assertEquals(
            listOf(true to lireQuantite("250 ml"), false to lireQuantite("100 ml")),
            lignes.map { it.coche to it.quantite },
        )
        assertEquals(listOf(listOf(1L, 3L), listOf(2L)), lignes.map { it.ids })
    }

    @Test
    fun `un meme texte libre ne se repete pas et un autre fait une ligne`() {
        val lignes = regrouper(listOf(article("Pepper", "to taste", 1), article("pepper", "To  taste", 2), article("Pepper", "pinch", 3)))

        assertEquals(listOf(lireQuantite("to taste"), lireQuantite("pinch")), lignes.map { it.quantite })
    }

    @Test
    fun `une quantite non renseignee se complete et n ajoute rien`() {
        val lignes = regrouper(listOf(ArticleCourses("Basil", id = 1), article("basil", "1 bunch", 2), ArticleCourses("Basil", id = 3)))

        assertEquals(listOf(LigneCourses("Basil", lireQuantite("1 bunch"), false, listOf(1, 2, 3))), lignes)
    }

    @Test
    fun `les personnes recalculent depuis la recette et les plats s additionnent`() {
        val salade = PlatCourses("mealdb:1", "Salade", 4, 6, listOf(article("Onions", "2", 1), article("Salt", "to taste", 2)))
        val tajine = PlatCourses("mealdb:2", "Tajine", 2, 2, listOf(article("onion", "1", 3)))

        assertEquals(listOf(lireQuantite("3"), lireQuantite("to taste")), salade.articlesAjustes.map { it.quantite })
        assertEquals(
            listOf("Onions" to lireQuantite("4"), "Salt" to lireQuantite("to taste")),
            listOf(salade, tajine).lignes().map { it.nom to it.quantite },
        )
    }

    @Test
    fun `ce qui se compte s arrondit au dessus apres l addition et une mesure reste`() {
        val lignes = regrouper(
            listOf(
                article("Onions", "0.5", 1),
                article("onion", "0.5", 2),
                article("Basil", "1.5 bunch", 3),
                article("Lemons", "0.25 piece", 4),
                article("Butter", "37.5 g", 5),
                article("Sugar", "1.5 tsp", 6),
            ),
        )

        assertEquals(
            listOf(lireQuantite("1"), lireQuantite("2 bunch"), lireQuantite("1 piece"), lireQuantite("37.5 g"), lireQuantite("1.5 tsp")),
            lignes.map { it.quantite },
        )
    }

    @Test
    fun `la cle ignore accents ponctuation et pluriels courants`() {
        listOf(
            "Tomatoes" to "tomato",
            "Berries" to "berry",
            "Cookies" to "cookie",
            "Peaches" to "peach",
            "Crème Fraîche" to "creme fraiche",
            "Extra-virgin olive oil" to "Extra Virgin Olive Oil",
            "Pies" to "pie",
        ).forEach { (a, b) -> assertEquals("$a / $b", cleIngredient(a), cleIngredient(b)) }
    }

    @Test
    fun `la cle garde distincts les ingredients differents`() {
        listOf(
            "Cherry Tomatoes" to "Tomatoes",
            "Egg Yolks" to "Eggs",
            "Garlic Clove" to "Garlic",
        ).forEach { (a, b) -> assertNotEquals("$a / $b", cleIngredient(a), cleIngredient(b)) }
        // Ni pluriels ni singuliers à couper
        assertEquals("asparagus swiss chard", cleIngredient("Asparagus, Swiss Chard"))
    }

    private fun article(nom: String, quantite: String, id: Long, coche: Boolean = false) =
        ArticleCourses(nom, lireQuantite(quantite), coche, id)
}
