package com.example.m1_android_project.core.database.mapper

import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Quantite as QuantiteMetier
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.mettreAEchelle
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.testing.Fixtures
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FicheMapperTest {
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
        val valeurPrecise = BigDecimal("0.3333333333333333333333333333333333")
        val recette = recetteTest(
            listOf(Ingredient("Un tiers", QuantiteMetier.Numerique(valeurPrecise, "g"))),
        )

        val restored = recette.toEntity(123L).toDomain()

        assertEquals(recette, restored)
        val quantiteRestaures = restored.ingredients.single().quantite as QuantiteMetier.Numerique
        assertEquals(0, valeurPrecise.compareTo(quantiteRestaures.valeur))
        assertEquals("g", quantiteRestaures.unite)
    }

    @Test
    fun recette_preserveLesChampsFacultatifsAbsents() {
        val restored = recetteTest(listOf(Ingredient("Tomate")))
            .toEntity(10L)
            .toDomain()

        assertNull(restored.photoUrl)
        assertNull(restored.pays)
        assertNull(restored.origineCulinaire)
        assertNull(restored.categorie)
    }

    @Test
    fun recette_preserveMaterielInconnuEtEnsembleVide() {
        val inconnue = recetteTest(emptyList(), materiel = null)
        val aucun = recetteTest(emptyList(), materiel = emptySet())

        assertNull(inconnue.toEntity(1L).toDomain().materiel)
        assertEquals(emptySet<Equipement>(), aucun.toEntity(1L).toDomain().materiel)
    }

    @Test
    fun recette_preserveMaterielRenseigne() {
        val recette = recetteTest(emptyList(), materiel = setOf(Equipement.Four, Equipement.Plaques))

        assertEquals(recette, recette.toEntity(1L).toDomain())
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
        assertEquals("COCKTAIL", entity.type)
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
    fun vin_conserveLesDetailsDuCatalogueLocal() {
        val vin = Vin(
            id = "vin:merlot",
            nom = "Merlot rouge",
            cepage = "Merlot",
            couleur = CouleurVin.Rouge,
            profilGustatif = "Fruité et souple",
            accords = listOf("Plats mijotés", "Légumes rôtis"),
            temperatureServiceCelsius = 16,
        )

        val entity = vin.toEntity(99L)
        val restored = entity.toDomain() as Vin

        assertEquals(vin, restored)
        assertEquals("VIN", entity.type)
        assertEquals(99L, entity.dateMiseEnCacheEpochMillis)
    }

    @Test
    fun vin_preserveAccordsEtTemperatureAbsents() {
        val vin = Vin(
            id = "vin:fixture-minimal",
            nom = "Vin du catalogue",
            cepage = "Cépage",
            couleur = CouleurVin.Blanc,
            profilGustatif = "Sec",
            accords = emptyList(),
        )

        val restored = vin.toEntity(1L).toDomain() as Vin

        assertEquals(emptyList<String>(), restored.accords)
        assertNull(restored.temperatureServiceCelsius)
    }

    @Test
    fun quantiteNumeriqueRestaureeResteUtilisableDansUnCalcul() {
        val quantite = recetteTest(
            listOf(Ingredient("Farine", lireQuantite("250 g"))),
        ).toEntity(0L).toDomain().ingredients.single().quantite

        assertEquals(lireQuantite("375 g"), quantite.mettreAEchelle(2, 3))
    }

    @Test
    fun ligneIllisible_compteCommeAbsente() {
        val recette = recetteTest(listOf(Ingredient("Tomate"))).toEntity(0L)
        val cocktail = Fixtures.cocktailSansAlcool.toEntity(0L)
        val vin = Fixtures.vins.first().toEntity(0L)

        assertNull(recette.copy(ingredientsJson = "pas du json").toDomainOuNull())
        assertNull(recette.copy(materielJson = "[\"Barbecue\"]").toDomainOuNull())
        assertNull(recette.copy(portionsBase = 0).toDomainOuNull())
        assertNull(cocktail.copy(type = "BIERE").toDomainOuNull())
        assertNull(cocktail.copy(etapesJson = null).toDomainOuNull())
        assertNull(vin.copy(couleur = "Orange").toDomainOuNull())
        assertEquals(Fixtures.vins.first(), vin.toDomainOuNull())
    }

    private fun recetteTest(
        ingredients: List<Ingredient>,
        materiel: Set<Equipement>? = null,
    ) = Recette(
        id = "mealdb:test",
        nom = "Recette de test",
        ingredients = ingredients,
        etapes = listOf("Mélanger."),
        materiel = materiel,
    )
}
