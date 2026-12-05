package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.di.NetworkModule
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.ReglesRegimesTest
import com.example.m1_android_project.core.network.FauxServeur
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.mealdb.MealDbDataSource
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.testing.FauxRecetteDao
import java.io.IOException
import java.net.UnknownHostException
import kotlinx.coroutines.test.TestScope
import okhttp3.HttpUrl
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DessertRepositoryMealDbTest {

    private val serveur = FauxServeur()
    private val dao = FauxRecetteDao()
    private val source = MealDbDataSource(
        NetworkModule.provideMealApi(NetworkModule.provideMealDbRetrofit(serveur.client, NetworkModule.provideJson())),
    )
    private val adulte = Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails)
    private val vegetalien = Profil(regimes = setOf(Regime.Vegetalien))

    @Test
    fun `propose un dessert du meme pays`() = runTest {
        servir(
            dessert(101, "United Kingdom", "sugar"),
            dessert(102, "France", "apple"),
            dessert(103, "Jamaica", "banana"),
        )

        assertEquals("mealdb:101", repository().dessertPour(plat("GB"), Profil()).id())
    }

    @Test
    fun `se replie sur la region puis sur ailleurs`() = runTest {
        servir(dessert(201, "Laos", "tapioca"), dessert(202, "United Kingdom", "sugar"))

        assertEquals("mealdb:201", repository().dessertPour(plat("CN"), Profil()).id())
        assertEquals("mealdb:202", repository().dessertPour(plat("IE"), Profil()).id())
        assertTrue(repository().dessertPour(plat("KE"), Profil()).id() in setOf("mealdb:201", "mealdb:202"))
    }

    @Test
    fun `accepte un dessert adaptable et ecarte un dessert signale`() = runTest {
        servir(dessert(301, "United Kingdom", "double cream"), dessert(302, "United Kingdom", "milk", "sugar"))

        assertEquals("mealdb:302", repository().dessertPour(plat("GB"), vegetalien).id())
    }

    @Test
    fun `aucun dessert ne convient`() = runTest {
        servir(dessert(401, "United Kingdom", "eggs"), dessert(402, "France", "honey"))

        assertEquals(ResultatApi.Succes(null), repository().dessertPour(plat("GB"), vegetalien))
    }

    @Test
    fun `ecarte l'alcool tant que le profil ne peut pas le voir`() = runTest {
        servir(dessert(501, "United Kingdom", "brandy", "sugar"), dessert(502, "France", "apple", "cider vinegar"))

        assertEquals("mealdb:502", repository().dessertPour(plat("GB"), Profil()).id())
        assertEquals("mealdb:502", repository().dessertPour(plat("GB"), adulte.copy(preferenceBoissons = PreferenceBoissons.SansAlcool)).id())
        assertEquals("mealdb:501", repository().dessertPour(plat("GB"), adulte).id())
    }

    @Test
    fun `un plat donne toujours le meme dessert meme hors ligne`() = runTest {
        servir(*(601..612).map { dessert(it, "United Kingdom", "sugar") }.toTypedArray())
        val enLigne = repository().dessertPour(plat("GB"), Profil()).id()

        assertEquals(enLigne, repository().dessertPour(plat("GB"), Profil()).id())
        serveur.couper(UnknownHostException())
        assertEquals(enLigne, repository().dessertPour(plat("GB"), Profil()).id())
    }

    @Test
    fun `hors ligne sans dessert en cache`() = runTest {
        serveur.couper(UnknownHostException())

        assertEquals(ResultatApi.Echec(AppError.HorsLigne), repository().dessertPour(plat("GB"), Profil()))
    }

    @Test
    fun `une coupure en route finit avec le cache`() = runTest {
        servir(dessert(701, "France", "apple"))
        repository().dessertPour(plat("FR"), Profil())
        serveur.repondreSelon { url ->
            if (url.encodedPath.endsWith("lookup.php")) throw IOException("coupé")
            resumes(listOf(dessert(702, "United Kingdom", "sugar"), dessert(701, "France", "apple")), url)
        }

        assertEquals("mealdb:701", repository().dessertPour(plat("GB"), Profil()).id())
    }

    @Test
    fun `un dessert n'appelle pas le reseau`() = runTest {
        servir(dessert(801, "United Kingdom", "sugar"))

        assertEquals(ResultatApi.Succes(null), repository().dessertPour(plat("GB", CATEGORIE_DESSERT), Profil()))
        assertTrue(serveur.demandes.isEmpty())
    }

    @Test
    fun `n'ouvre que les fiches necessaires et garde les filtres`() = runTest {
        servir(*(901..920).map { dessert(it, "United Kingdom", "sugar") }.toTypedArray())
        val repository = repository()

        repository.dessertPour(plat("GB"), Profil())
        val fiches = serveur.demandes.count { it.encodedPath.endsWith("lookup.php") }
        val filtres = serveur.demandes.count { it.encodedPath.endsWith("filter.php") }
        repository.dessertPour(plat("GB"), Profil())

        assertTrue("$fiches fiches ouvertes", fiches <= 4)
        // Le filtre Dessert, puis le Royaume-Uni et l'Irlande
        assertEquals(3, filtres)
        assertEquals(fiches + filtres, serveur.demandes.size)
    }

    private fun TestScope.repository() =
        DessertRepositoryMealDb(dao, source, ReglesRegimesTest.chargerRegles(), UnconfinedTestDispatcher(testScheduler))

    private fun plat(pays: String, categorie: String = "Beef") =
        Recette("mealdb:1", "Plat", emptyList(), emptyList(), pays = pays, categorie = categorie)

    private fun ResultatApi<Recette?>.id(): String? = (this as ResultatApi.Succes).valeur?.id

    /** Un petit TheMealDB : filtres par catégorie ou par pays, et fiches */
    private fun servir(vararg desserts: Dessert) = serveur.repondreSelon { url ->
        if (url.encodedPath.endsWith("lookup.php")) {
            desserts.firstOrNull { it.id.toString() == url.queryParameter("i") }?.json() ?: VIDE
        } else {
            resumes(desserts.toList(), url)
        }
    }

    private fun resumes(desserts: List<Dessert>, url: HttpUrl): String {
        val trouves = desserts.filter { url.queryParameter("c") == CATEGORIE_DESSERT || url.queryParameter("a") == it.pays }
        if (trouves.isEmpty()) return VIDE
        return trouves.joinToString(",", """{"meals":[""", "]}") { """{"idMeal":"${it.id}","strMeal":"Dessert ${it.id}"}""" }
    }

    private class Dessert(val id: Int, val pays: String, val ingredients: List<String>) {
        fun json(): String {
            val champs = ingredients.mapIndexed { i, nom -> """"strIngredient${i + 1}":"$nom","strMeasure${i + 1}":"1"""" }
            return """{"meals":[{"idMeal":"$id","strMeal":"Dessert $id","strCategory":"$CATEGORIE_DESSERT",""" +
                """"strCountry":"$pays","strInstructions":"Mix.",${champs.joinToString(",")}}]}"""
        }
    }

    private fun dessert(id: Int, pays: String, vararg ingredients: String) = Dessert(id, pays, ingredients.toList())

    private companion object {
        const val VIDE = """{"meals":null}"""
    }
}
