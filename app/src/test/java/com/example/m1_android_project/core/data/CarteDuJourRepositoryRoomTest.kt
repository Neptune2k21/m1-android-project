package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.di.NetworkModule
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.ReglesRegimesTest
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.network.FauxServeur
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.mealdb.MealDbDataSource
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxCarteDuJourDao
import com.example.m1_android_project.core.testing.FauxRecetteDao
import java.io.IOException
import java.net.UnknownHostException
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CarteDuJourRepositoryRoomTest {

    private val serveur = FauxServeur()
    private val cartes = FauxCarteDuJourDao()
    private val recettes = FauxRecetteDao()
    private val source = MealDbDataSource(
        NetworkModule.provideMealApi(NetworkModule.provideMealDbRetrofit(serveur.client, NetworkModule.provideJson())),
    )
    private val sauvignon = Vin("vin:sauvignon-blanc", "Sauvignon blanc", "Sauvignon", CouleurVin.Blanc, "Vif", emptyList(), temperatureServiceCelsius = 9)
    private val vins = object : VinRepository {
        override suspend fun catalogue(): List<Vin> = listOf(sauvignon)
    }

    // Les boissons sans alcool de FauxAccordsRepository ; hors ligne, seules celles déjà ouvertes répondent
    private val compositions = mutableMapOf<String, List<String>>()
    private var boissonsHorsLigne = false
    private val boissonsOuvertes = mutableSetOf<String>()
    private val boissons = object : BoissonRepository {
        override fun observerCocktail(id: String): Flow<UiState<Cocktail>> = flowOf(
            if (boissonsHorsLigne && id !in boissonsOuvertes) {
                UiState.Erreur(AppError.HorsLigne)
            } else {
                boissonsOuvertes += id
                val composition = compositions[id].orEmpty().map { Ingredient(it) }
                UiState.Contenu(Cocktail(id, "Boisson $id", false, composition, listOf("Mélanger."), photoUrl = "https://boisson/$id.jpg"))
            },
        )

        override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> = ResultatApi.Succes(emptyList())
        override suspend fun listerCocktails(avecAlcool: Boolean) = ResultatApi.Succes(emptyList<com.example.m1_android_project.core.model.Apercu>())
    }
    private val photos = mutableListOf<List<String>>()

    private val adulte = Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails)

    @Test
    fun `le meme jour donne la meme carte sans rappeler le reseau`() = runTest {
        servir(*(1..8).map { plat(it, "Beef") }.toTypedArray())
        val premiere = repository(jour(6)).carte(Profil())
        val appels = serveur.demandes.size

        // Un nouveau repository : l'app a été relancée
        assertEquals(premiere, repository(jour(6)).carte(Profil()))
        assertEquals(appels, serveur.demandes.size)
    }

    @Test
    fun `chaque jour apporte un nouveau plat`() = runTest {
        servir(*(1..8).map { plat(it, "Chicken") }.toTypedArray())

        val plats = (6..10).map { repository(jour(it)).carte(Profil()).plat.id }

        assertEquals(plats.distinct(), plats)
    }

    @Test
    fun `respecte le regime sans ouvrir les categories qu'il exclut`() = runTest {
        servir(
            plat(1, "Beef", "beef"),
            plat(2, "Seafood", "salmon"),
            plat(3, "Pork", "pork"),
            plat(4, "Vegetarian", "gelatine"),
            plat(5, "Vegetarian", "tomato"),
            plat(6, "Pasta", "bacon"),
        )
        val vegetarien = Profil(regimes = setOf(Regime.Vegetarien))

        assertEquals("mealdb:5", repository(jour(6)).carte(vegetarien).plat.id)
        val ouvertes = serveur.demandes.mapNotNull { it.queryParameter("c") }.toSet()
        assertTrue("$ouvertes", ouvertes.none { it in setOf("Beef", "Chicken", "Lamb", "Goat", "Pork", "Seafood") })
    }

    @Test
    fun `ecarte un plat a l'alcool tant que le profil ne peut pas le voir`() = runTest {
        servir(plat(1, "Beef", "beef", "brandy"), plat(2, "Beef", "beef", "onion"))

        assertEquals("mealdb:2", repository(jour(6)).carte(Profil()).plat.id)
    }

    @Test
    fun `prefere un plat faisable avec le materiel du profil`() = runTest {
        servir(*(1..6).map { plat(it, "Lamb", etapes = AU_FOUR) }.toTypedArray(), plat(7, "Lamb", etapes = SUR_LE_FEU))
        val sansFour = Profil(equipements = setOf(Equipement.Plaques))

        assertEquals("mealdb:7", repository(jour(6)).carte(sansFour).plat.id)
    }

    @Test
    fun `sans plat faisable la carte propose quand meme un plat qui convient`() = runTest {
        servir(*(1..3).map { plat(it, "Lamb", etapes = AU_FOUR) }.toTypedArray())

        val carte = repository(jour(6)).carteDuJour(Profil(equipements = setOf(Equipement.MicroOndes)))

        assertTrue(carte is UiState.Contenu)
    }

    @Test
    fun `n'ouvre que les fiches d'un lot quand la premiere convient`() = runTest {
        servir(*(1..20).map { plat(it, "Beef") }.toTypedArray())

        repository(jour(6)).carte(Profil())

        assertEquals(4, serveur.demandes.count { it.encodedPath.endsWith("lookup.php") })
    }

    @Test
    fun `hors ligne la carte du jour reste la meme`() = runTest {
        servir(*(1..8).map { plat(it, "Beef") }.toTypedArray())
        val enLigne = repository(jour(6)).carte(Profil())

        serveur.couper(UnknownHostException())
        boissonsHorsLigne = true

        assertEquals(enLigne, repository(jour(6)).carte(Profil()))
    }

    @Test
    fun `un nouveau jour hors ligne tire parmi les fiches en cache`() = runTest {
        servir(*(1..8).map { plat(it, "Beef") }.toTypedArray())
        val hier = repository(jour(6)).carte(Profil()).plat.id

        serveur.couper(UnknownHostException())
        val aujourdhui = repository(jour(7)).carte(Profil()).plat.id

        assertNotEquals(hier, aujourdhui)
        assertTrue(recettes.lignes.value.containsKey(aujourdhui))
    }

    @Test
    fun `le reseau perdu apres les filtres tire quand meme dans le cache`() = runTest {
        servir(*(1..4).map { plat(it, "Beef") }.toTypedArray())
        val hier = repository(jour(6)).carte(Profil()).plat.id
        val enCache = recettes.lignes.value.keys.toSet()

        // Les filtres répondent encore, les fiches non : seules celles du cache restent
        servir(*(1..200).map { plat(it, "Beef") }.toTypedArray(), fichesCoupees = true)
        val aujourdhui = repository(jour(7)).carte(Profil()).plat.id

        assertTrue(aujourdhui in enCache)
        assertNotEquals(hier, aujourdhui)
    }

    @Test
    fun `hors ligne un plat deja servi revient plutot que rien`() = runTest {
        val vegetarien = Profil(regimes = setOf(Regime.Vegetarien))
        servir(plat(2, "Vegetarian", "tomato"), plat(4, "Vegetarian", "gelatine"))
        assertEquals("mealdb:2", repository(jour(6)).carte(vegetarien).plat.id)

        serveur.couper(UnknownHostException())

        assertEquals("mealdb:2", repository(jour(7)).carte(vegetarien).plat.id)
    }

    @Test
    fun `ne tire pas dans les divers`() = runTest {
        servir(plat(1, "Miscellaneous"), plat(2, "Beef"))

        assertEquals("mealdb:2", repository(jour(6)).carte(Profil()).plat.id)
        assertTrue(serveur.demandes.none { it.queryParameter("c") == "Miscellaneous" })
    }

    @Test
    fun `hors ligne sans fiche en cache rien ne s'affiche`() = runTest {
        serveur.couper(UnknownHostException())

        assertEquals(UiState.Erreur(AppError.HorsLigne), repository(jour(6)).carteDuJour(Profil()))
    }

    @Test
    fun `le verre est celui de la table et suit le profil`() = runTest {
        servir(plat(1, "Beef"))
        compositions["cocktaildb:13036"] = listOf("yogurt")

        assertEquals(sauvignon, repository(jour(6)).carte(adulte).verre.servi())
        cartes.lignes.value = emptyMap()
        assertEquals("cocktaildb:13036", repository(jour(6)).carte(Profil()).verre.servi()?.id)
        cartes.lignes.value = emptyMap()
        assertEquals("cocktaildb:12862", repository(jour(6)).carte(Profil(regimes = setOf(Regime.SansLactose))).verre.servi()?.id)
    }

    @Test
    fun `changer d'avis sur l'alcool garde le plat et change le verre`() = runTest {
        servir(*(1..8).map { plat(it, "Beef") }.toTypedArray())
        val avecVin = repository(jour(6)).carte(adulte)

        val sansAlcool = repository(jour(6)).carte(adulte.copy(preferenceBoissons = PreferenceBoissons.SansAlcool))

        assertEquals(avecVin.plat, sansAlcool.plat)
        assertEquals(sauvignon, avecVin.verre.servi())
        assertEquals("cocktaildb:13036", sansAlcool.verre.servi()?.id)
        assertEquals("cocktaildb:13036", cartes.lignes.value.getValue("2026-12-06").verreId)
    }

    @Test
    fun `un plat que le profil n'accepte plus est remplace`() = runTest {
        servir(plat(1, "Beef", "beef"), plat(2, "Vegetarian", "cheese"))
        assertEquals("mealdb:1", repository(jour(6)).carte(Profil(regimes = setOf(Regime.SansLactose))).plat.id)

        assertEquals("mealdb:2", repository(jour(6)).carte(Profil(regimes = setOf(Regime.Vegetarien))).plat.id)
    }

    @Test
    fun `un verre indisponible hors ligne se complete au passage suivant`() = runTest {
        servir(plat(1, "Beef"))
        boissonsHorsLigne = true
        assertEquals(Place.Indisponible(AppError.HorsLigne), repository(jour(6)).carte(Profil()).verre)
        assertNull(cartes.lignes.value.getValue("2026-12-06").verreId)

        boissonsHorsLigne = false

        assertEquals("cocktaildb:13036", repository(jour(6)).carte(Profil()).verre.servi()?.id)
        assertEquals("cocktaildb:13036", cartes.lignes.value.getValue("2026-12-06").verreId)
    }

    @Test
    fun `le dessert est celui du plat`() = runTest {
        servir(plat(1, "Beef"))

        assertEquals(FauxDessertRepository.Exemple, repository(jour(6)).carte(Profil()).dessert.servi())
        assertEquals("mealdb:52791", cartes.lignes.value.getValue("2026-12-06").dessertId)
    }

    @Test
    fun `garde les fiches et les photos de la carte`() = runTest {
        servir(plat(1, "Beef"))

        repository(jour(6)).carte(Profil())

        assertTrue(recettes.lignes.value.containsKey("mealdb:1"))
        assertEquals(listOf("https://plat/1.jpg", "https://boisson/cocktaildb:13036.jpg"), photos.last())
    }

    @Test
    fun `oublie les cartes de plus de trente jours`() = runTest {
        servir(*(1..8).map { plat(it, "Beef") }.toTypedArray())
        repository(jour(1)).carte(Profil())

        repository(LocalDate.of(2027, 1, 6)).carte(Profil())

        assertEquals(setOf("2027-01-06"), cartes.lignes.value.keys)
    }

    private fun TestScope.repository(date: LocalDate) = CarteDuJourRepositoryRoom(
        cartes,
        recettes,
        source,
        FauxAccordsRepository(),
        vins,
        boissons,
        FauxDessertRepository(),
        ReglesRegimesTest.chargerRegles(),
        { photos += it },
        Clock.fixed(date.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC),
        UnconfinedTestDispatcher(testScheduler),
    )

    private fun jour(jour: Int): LocalDate = LocalDate.of(2026, 12, jour)

    private suspend fun CarteDuJourRepositoryRoom.carte(profil: Profil): CarteDuJour =
        (carteDuJour(profil) as UiState.Contenu).donnees

    private fun <T> Place<T>.servi(): T? = (this as? Place.Servie)?.contenu

    /** Un petit TheMealDB : filtres par catégorie et fiches */
    private fun servir(vararg plats: Plat, fichesCoupees: Boolean = false) = serveur.repondreSelon { url ->
        if (url.encodedPath.endsWith("lookup.php")) {
            if (fichesCoupees) throw IOException("coupé")
            plats.firstOrNull { it.id.toString() == url.queryParameter("i") }?.json() ?: VIDE
        } else {
            val trouves = plats.filter { it.categorie == url.queryParameter("c") }
            if (trouves.isEmpty()) VIDE else trouves.joinToString(",", """{"meals":[""", "]}") { """{"idMeal":"${it.id}","strMeal":"Plat ${it.id}"}""" }
        }
    }

    private class Plat(val id: Int, val categorie: String, val ingredients: List<String>, val etapes: String) {
        fun json(): String {
            val champs = ingredients.mapIndexed { i, nom -> """"strIngredient${i + 1}":"$nom","strMeasure${i + 1}":"1"""" }
            return """{"meals":[{"idMeal":"$id","strMeal":"Plat $id","strCategory":"$categorie","strCountry":"France",""" +
                """"strMealThumb":"https://plat/$id.jpg","strInstructions":"$etapes",${champs.joinToString(",")}}]}"""
        }
    }

    private fun plat(id: Int, categorie: String, vararg ingredients: String, etapes: String = SUR_LE_FEU) =
        Plat(id, categorie, ingredients.toList().ifEmpty { listOf("onion") }, etapes)

    private companion object {
        const val VIDE = """{"meals":null}"""
        const val SUR_LE_FEU = "Simmer in a saucepan for 20 minutes."
        const val AU_FOUR = "Preheat the oven to 200C. Bake for 30 minutes."
    }
}
