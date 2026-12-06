package com.example.m1_android_project.core.model

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/** Vérifie assets/rayons.json lui-même, sur des noms tels que MealDB les écrit */
class RayonsTest {
    private val regles = chargerRayons()

    @Test
    fun `chaque produit va dans son rayon`() {
        verifier(
            Rayon.FruitsLegumes to listOf("Cherry Tomatoes", "Garlic Clove", "Red Pepper", "Green Beans", "Lemon Juice", "Fresh Basil"),
            Rayon.Boucherie to listOf("Chicken Thighs", "Ground Beef", "Streaky Bacon", "Chorizo"),
            Rayon.Poissonnerie to listOf("Salmon", "King Prawns", "Anchovy Fillet", "White Fish Fillets"),
            Rayon.Cremerie to listOf("Eggs", "Double Cream", "Goats Cheese", "Unsalted Butter", "Almond Milk"),
            Rayon.Boulangerie to listOf("Bread", "Naan Bread", "Pitta Bread"),
            Rayon.Epicerie to listOf("Plain Flour", "Olive Oil", "Black Pepper", "Basmati Rice", "Kidney Beans", "Breadcrumbs"),
            Rayon.Surgeles to listOf("Frozen Peas", "Ice Cream"),
            Rayon.Boissons to listOf("Red Wine", "Dark Rum", "Soda Water"),
        )
    }

    @Test
    fun `une forme transformee part en epicerie avant le produit frais`() {
        verifier(
            Rayon.Epicerie to listOf(
                "Garlic Powder", "Red Pepper Flakes", "Chicken Stock", "Fish Sauce", "Chopped Tomatoes", "Coconut Milk",
                "Peanut Butter", "Ground Ginger", "Dried Oregano", "Red Wine Vinegar", "Egg Noodles", "Cream of Tartar",
            ),
        )
    }

    @Test
    fun `un inconnu et l eau vont dans Autres`() {
        verifier(Rayon.Autres to listOf("Water", "Boiling Water", "Sauerkraut", ""))
    }

    private fun verifier(vararg attendus: Pair<Rayon, List<String>>) {
        for ((rayon, noms) in attendus) for (nom in noms) assertEquals(nom, rayon, regles.rayonDe(nom))
    }

    companion object {
        fun chargerRayons(): ReglesRayons = lireReglesRayons(File("src/main/assets/rayons.json").readText())
    }
}
