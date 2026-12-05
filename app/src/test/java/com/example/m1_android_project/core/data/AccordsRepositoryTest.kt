package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.*
import java.io.File
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class AccordsRepositoryTest {
    private val adulte = Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails)
    private fun recette(categorie: String?, origine: String? = null) =
        Recette("mealdb:test", "Plat", emptyList(), emptyList(), categorie = categorie, origineCulinaire = origine)

    private fun json() = File("src/main/assets/accords.json").readText()

    @Test fun chaqueCategoriePossedeUnAccordAvecEtSansAlcool() = runTest {
        val categories = setOf("Beef", "Chicken", "Dessert", "Lamb", "Miscellaneous", "Pasta",
            "Pork", "Seafood", "Side", "Starter", "Vegan", "Vegetarian", "Breakfast", "Goat")
        val catalogue = decoderCatalogueAccords(json())
        assertEquals(categories, catalogue.categories)
        val repository = AccordsRepositoryAsset(::json, StandardTestDispatcher(testScheduler))
        for (categorie in categories) {
            val avec = repository.accords(recette(categorie), adulte)
            assertFalse(avec.vins.isEmpty())
            assertFalse(avec.cocktails.isEmpty())
            assertFalse(avec.mocktails.isEmpty())
            assertNotEquals(PrioriteAccord.SansAlcool, avec.priorite)
            val sans = repository.accords(recette(categorie), Profil())
            assertTrue(sans.vins.isEmpty())
            assertTrue(sans.cocktails.isEmpty())
            assertFalse(sans.mocktails.isEmpty())
            assertEquals(PrioriteAccord.SansAlcool, sans.priorite)
        }
    }

    @Test fun origineAffineLaCategorieEtLePaysNeLaRemplacePas() = runTest {
        val repository = AccordsRepositoryAsset(::json, StandardTestDispatcher(testScheduler))
        val plat = recette("Pasta", "Italian").copy(pays = "Italy")
        val accords = repository.accords(plat, adulte)
        assertEquals(PrioriteAccord.Vin, accords.priorite)
        assertEquals("vin:glera-effervescent", accords.vins.first())
        assertEquals("cocktaildb:178325", accords.cocktails.first())
        assertEquals(PrioriteAccord.Mixte, repository.accords(recette("Pasta", "Unknown"), adulte).priorite)
    }

    @Test fun exceptionsPaysConserventPrioriteEtOrdreDesAlternativesDansLesDeuxModes() = runTest {
        val repository = AccordsRepositoryAsset(::json, StandardTestDispatcher(testScheduler))
        val attentes = listOf(
            Triple("Pasta", "Italian", "178325"),
            Triple("Pasta", "French", "17213"),
            Triple("Beef", "Argentine", "13020"),
            Triple("Beef", "American", "11001"),
            Triple("Seafood", "Japanese", "11006"),
            Triple("Seafood", "Thai", "11007"),
            Triple("Lamb", "Moroccan", "11009"),
            Triple("Dessert", "French", "17212"),
            Triple("Chicken", "Indian", "11000"),
            Triple("Pork", "German", "17206"),
        )
        for ((categorie, origine, principal) in attentes) {
            val plat = recette(categorie, origine)
            val accord = repository.accords(plat, adulte)
            assertEquals("$categorie/$origine", "cocktaildb:$principal", accord.cocktails.first())
            assertTrue(accord.cocktails.size > 1)
            assertEquals(accord, repository.accords(plat, adulte))
            val sans = repository.accords(plat, Profil())
            assertEquals(accord.mocktails, sans.mocktails)
            assertTrue(sans.vins.isEmpty() && sans.cocktails.isEmpty())
        }
    }

    @Test fun categorieInconnueOuAbsenteUtiliseLeDefautDeterministe() = runTest {
        val repository = AccordsRepositoryAsset(::json, StandardTestDispatcher(testScheduler))
        val attendu = repository.accords(recette(null), adulte)
        assertEquals(attendu, repository.accords(recette("Inconnue", "Italian"), adulte))
        assertEquals(attendu, repository.accords(recette(null), adulte))
        assertEquals("cocktaildb:13036", attendu.mocktails.first())
    }

    @Test fun lesBoissonsDeLaRegionDuPlatPassentEnTeteSansDoublon() = runTest {
        val repository = AccordsRepositoryAsset(::json, StandardTestDispatcher(testScheduler))
        val indien = repository.accords(recette("Chicken").copy(pays = "IN"), Profil())
        assertEquals("cocktaildb:12698", indien.mocktails.first())
        assertEquals(indien.mocktails.distinct(), indien.mocktails)
        assertEquals("cocktaildb:12786", repository.accords(recette("Seafood").copy(pays = "TH"), Profil()).mocktails.first())
        // Sans boisson régionale, la règle de la catégorie reste telle quelle
        assertEquals(repository.accords(recette("Seafood"), adulte), repository.accords(recette("Seafood").copy(pays = "FR"), adulte))
    }

    @Test fun chaqueRegleProposeAuMoinsQuatreBoissonsSansAlcool() {
        assertTrue(decoderCatalogueAccords(json()).tousLesAccords.all { it.mocktails.size >= 4 })
    }

    @Test fun alcoolExigeMajoriteExpliciteEtPreferenceCompatible() = runTest {
        val repository = AccordsRepositoryAsset(::json, StandardTestDispatcher(testScheduler))
        for (majorite in Majorite.entries) for (preference in PreferenceBoissons.entries) {
            val profil = Profil(majorite, preference)
            val resultat = repository.accords(recette("Beef"), profil)
            assertEquals(profil.peutVoirAlcool(), resultat.vins.isNotEmpty())
            assertEquals(profil.peutVoirAlcool(), resultat.cocktails.isNotEmpty())
        }
    }

    @Test fun chargementsConcurrentsPartagentUneLectureEtUnEchecPeutEtreReessaye() = runTest {
        var lectures = 0
        var echoue = true
        val repository = AccordsRepositoryAsset({
            lectures++
            if (echoue) throw IOException("asset indisponible")
            json()
        }, StandardTestDispatcher(testScheduler))
        try { repository.accords(recette("Beef"), adulte); fail("Erreur attendue") } catch (_: IOException) {}
        echoue = false
        val premier = async { repository.accords(recette("Beef"), adulte) }
        val second = async { repository.accords(recette("Beef"), adulte) }
        assertEquals(premier.await(), second.await())
        assertEquals(2, lectures)
    }

    @Test fun fauxRespecteLeContratEtLeProfil() = runTest {
        val repository: AccordsRepository = FauxAccordsRepository()
        assertFalse(repository.accords(recette("Seafood"), adulte).vins.isEmpty())
        val sans = repository.accords(recette("Seafood"), Profil())
        assertTrue(sans.vins.isEmpty())
        assertTrue(sans.cocktails.isEmpty())
        assertFalse(sans.mocktails.isEmpty())
    }

    @Test fun referencesVinsExistentEtMocktailsSontStrictementSansAlcool() {
        val catalogue = decoderCatalogueAccords(json())
        val vins = decoderCatalogueVins(File("src/main/assets/vins.json").readText()).map { it.id }.toSet()
        for (accord in catalogue.tousLesAccords) {
            assertTrue(vins.containsAll(accord.vins))
            assertTrue(accord.mocktails.all { catalogue.statutsCocktails[it] == "Non alcoholic" })
            assertTrue(accord.cocktails.all { catalogue.statutsCocktails[it] == "Alcoholic" })
        }
    }

    @Test fun catalogueRefuseDoublonsReferencesAbsentesEtAlcoolOptionnelDansMocktails() {
        val original = json()
        val invalides = listOf(
            original.replace("Non alcoholic", "Optional alcohol"),
            original.replace("vin:syrah", "absent"),
            original.replace("\"categorie\": \"Chicken\"", "\"categorie\": \"Beef\""),
            original.replace("\"id\": \"13036\"", "\"id\": \"12862\""),
            original.replace("\"13036\"", "\"999999\"").replace("\"id\": \"999999\"", "\"id\": \"13036\""),
            original.replace("\"region\": \"Caraibes\"", "\"region\": \"AsieDuSud\""),
            original.replace("\"region\": \"Caraibes\"", "\"region\": \"Atlantide\""),
        )
        for (invalide in invalides) {
            try { decoderCatalogueAccords(invalide); fail("Catalogue invalide accepté") }
            catch (_: IllegalArgumentException) {}
        }
    }
}
