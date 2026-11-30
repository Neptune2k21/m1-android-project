package com.example.m1_android_project.core.database.mapper

import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.Quantite as QuantiteMetier
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.mettreAEchelle
import com.example.m1_android_project.core.model.lireQuantite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FicheEntityMapperTest {
    @Test
    fun recette_conserveLesChampsRetenusEtLOrdreDesListes() {
        val recette = Recette(
            id = "mealdb:52771",
            nom = "Pâtes",
            ingredients = listOf(
                Ingredient("Penne", lireQuantite("1 1/2 cups")),
                Ingredient("Sel", QuantiteMetier.Libre("to taste")),
                Ingredient("Eau", QuantiteMetier.NonRenseignee),
            ),
            etapes = listOf("Faire bouillir.", "Ajouter les pâtes."),
            photoUrl = "https://example.test/pates.jpg",
            pays = "Italy",
            origineCulinaire = "Italian",
            categorie = "Vegetarian",
        )

        val entity = recette.toEntity(1_700_000_000_000L)
        val restored = entity.toDomain()

        assertEquals(recette, restored)
        assertEquals(1_700_000_000_000L, entity.dateMiseEnCacheEpochMillis)
        assertEquals(listOf("Penne", "Sel", "Eau"), restored.ingredients.map(Ingredient::nom))
        assertEquals(listOf("Faire bouillir.", "Ajouter les pâtes."), restored.etapes)
    }

    @Test
    fun recette_preserveLesQuantitesNumeriquesPrecisesEtLeursUnites() {
        val quantite = QuantiteMetier.Numerique(
            java.math.BigDecimal("0.3333333333333333333333333333333333"),
            "g",
        )
        val recette = Recette(
            id = "mealdb:precision",
            nom = "Test",
            ingredients = listOf(Ingredient("Un tiers", quantite)),
            etapes = listOf("Mélanger."),
        )

        val restored = recette.toEntity(123L).toDomain()

        assertEquals(recette, restored)
        val quantiteRestaures = restored.ingredients.single().quantite as QuantiteMetier.Numerique
        assertEquals(0, quantite.valeur.compareTo(quantiteRestaures.valeur))
        assertEquals("g", quantiteRestaures.unite)
    }

    @Test
    fun recette_preserveLesChampsFacultatifsAbsents() {
        val recette = Recette(
            id = "mealdb:minimal",
            nom = "Simple",
            ingredients = listOf(Ingredient("Tomate")),
            etapes = listOf("Couper."),
        )

        val restored = recette.toEntity(10L).toDomain()

        assertNull(restored.photoUrl)
        assertNull(restored.pays)
        assertNull(restored.origineCulinaire)
        assertNull(restored.categorie)
    }

    @Test
    fun cocktail_conserveLesMesuresLibresEtLesChampsFacultatifs() {
        val cocktail = Cocktail(
            id = "cocktaildb:11000",
            nom = "Mojito",
            contientAlcool = true,
            ingredients = listOf(
                Ingredient("Rhum", lireQuantite("2-3 oz")),
                Ingredient("Menthe", QuantiteMetier.NonRenseignee),
            ),
            etapes = listOf("Écraser.", "Mélanger."),
            photoUrl = "https://example.test/mojito.jpg",
            verre = "Highball glass",
        )

        val entity = cocktail.toEntity(88L)
        val restored = entity.toDomain() as Cocktail

        assertEquals(cocktail, restored)
        assertEquals(88L, entity.dateMiseEnCacheEpochMillis)
    }

    @Test
    fun cocktail_sansVerreNiPhoto_conserveLesValeursNulles() {
        val cocktail = Cocktail(
            id = "cocktaildb:basic",
            nom = "Eau",
            contientAlcool = false,
            ingredients = emptyList(),
            etapes = listOf("Servir."),
        )

        val restored = cocktail.toEntity(0L).toDomain() as Cocktail

        assertNull(restored.verre)
        assertNull(restored.photoUrl)
    }

    @Test
    fun quantiteNumeriqueRestaureeResteUtilisableDansUnCalcul() {
        val recette = Recette(
            id = "mealdb:scale",
            nom = "Échelle",
            ingredients = listOf(Ingredient("Farine", lireQuantite("250 g"))),
            etapes = listOf("Mélanger."),
        )

        val quantite = recette.toEntity(0L).toDomain().ingredients.single().quantite

        assertEquals(lireQuantite("375 g"), quantite.mettreAEchelle(2, 3))
    }
}
