package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.testing.FauxCoursesDao
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Le même contrat pour la vraie liste et pour son faux */
abstract class CoursesRepositoryContrat {
    abstract fun creer(): CoursesRepository

    private val depot by lazy { creer() }
    private val salade = Recette(
        "mealdb:1", "Salade", listOf(Ingredient("Onions", lireQuantite("2")), Ingredient("Salt", lireQuantite("to taste"))),
        listOf("Mix."), photoUrl = "https://exemple.test/salade.jpg",
    )
    private val tajine = Recette("mealdb:2", "Tajine", listOf(Ingredient("Onion", lireQuantite("1"))), listOf("Simmer."), portionsBase = 2)

    @Test
    fun `un plat garde les quantites de la recette et son nombre de personnes`() = runTest {
        depot.ajouterPlat(salade, 6)
        depot.ajouterPlat(tajine, 2)

        val (plat, autre) = plats()
        assertEquals(listOf("mealdb:1", "mealdb:2"), listOf(plat.recetteId, autre.recetteId))
        assertEquals(PlatCourses("mealdb:1", "Salade", 4, 6, plat.articles, salade.photoUrl, plat.ajouteLe), plat)
        assertEquals(listOf("Onions" to lireQuantite("2"), "Salt" to lireQuantite("to taste")), plat.articles.map { it.nom to it.quantite })
    }

    @Test
    fun `rajouter un plat le remplace a sa place sans doublon`() = runTest {
        depot.ajouterPlat(salade, 4)
        depot.ajouterPlat(tajine, 2)

        depot.ajouterPlat(salade, 2, listOf(Ingredient("Salt", lireQuantite("to taste"))))

        assertEquals(listOf("Salade" to 2, "Tajine" to 2), plats().map { it.nom to it.portions })
        assertEquals(listOf("Salt"), plats().first().articles.map { it.nom })
    }

    @Test
    fun `changer les personnes et cocher touchent le bon plat`() = runTest {
        depot.ajouterPlat(salade, 4)
        depot.ajouterPlat(tajine, 2)
        val oignons = plats().flatMap { it.articles }.filter { it.nom.startsWith("Onion") }.map { it.id }

        depot.changerPortions("mealdb:2", 5)
        depot.cocher(oignons, true)

        assertEquals(listOf(4, 5), plats().map { it.portions })
        assertEquals(listOf(true, false, true), plats().flatMap { it.articles }.map { it.coche })
    }

    @Test
    fun `retirer des articles emporte le plat vide et annuler remet tout en place`() = runTest {
        depot.ajouterPlat(salade, 4)
        depot.ajouterPlat(tajine, 2)
        val avant = plats()
        val oignons = avant.flatMap { it.articles }.filter { it.nom.startsWith("Onion") }.map { it.id }

        val retires = depot.retirerArticles(oignons)

        assertEquals(listOf("Salade" to listOf("Salt")), plats().map { plat -> plat.nom to plat.articles.map { it.nom } })
        depot.remettre(retires)
        assertEquals(avant, plats())
    }

    @Test
    fun `retirer un plat puis annuler le rend tel quel`() = runTest {
        depot.ajouterPlat(salade, 6)
        depot.ajouterPlat(tajine, 2)
        val avant = plats()

        val retire = depot.retirerPlat("mealdb:1")

        assertEquals(listOf("Tajine"), plats().map { it.nom })
        depot.remettre(retire)
        assertEquals(avant, plats())
    }

    @Test
    fun `un menu envoie ses plats aux convives dans l ordre du repas`() = runTest {
        val dessert = Recette("mealdb:3", "Affogato", listOf(Ingredient("Ice cream", lireQuantite("500 ml"))), listOf("Pour."))

        depot.envoyerMenu(7, listOf(tajine, salade, dessert), 6)

        assertEquals(
            listOf(Triple("Tajine", 6, 7L), Triple("Salade", 6, 7L), Triple("Affogato", 6, 7L)),
            plats().map { Triple(it.nom, it.portions, it.menuId) },
        )
        assertEquals(lireQuantite("3"), plats().first().articlesAjustes.single().quantite)
    }

    @Test
    fun `renvoyer le menu retire les plats qui n en font plus partie`() = runTest {
        val seul = Recette("mealdb:9", "Soupe", listOf(Ingredient("Leek", lireQuantite("1"))), listOf("Simmer."))
        depot.ajouterPlat(seul, 2)
        depot.envoyerMenu(7, listOf(salade, tajine), 4)

        depot.envoyerMenu(7, listOf(salade), 2)

        assertEquals(listOf("Soupe" to null, "Salade" to 7L), plats().map { it.nom to it.menuId })
        assertEquals(2, plats().last().portions)
    }

    @Test
    fun `rajoute depuis sa fiche un plat reste dans son menu`() = runTest {
        depot.envoyerMenu(7, listOf(salade), 6)

        depot.ajouterPlat(salade, 2, listOf(Ingredient("Salt", lireQuantite("to taste"))))

        assertEquals(Triple("Salade", 2, 7L), plats().single().let { Triple(it.nom, it.portions, it.menuId) })
    }

    private suspend fun plats() = depot.plats.first()
}

class CoursesRepositoryRoomTest : CoursesRepositoryContrat() {
    private var instant = 0L
    private val horloge = object : Clock() {
        override fun getZone() = ZoneOffset.UTC
        override fun withZone(zone: java.time.ZoneId?) = this
        override fun instant(): Instant = Instant.ofEpochMilli(++instant)
    }

    override fun creer(): CoursesRepository = CoursesRepositoryRoom(FauxCoursesDao(), horloge)
}

class FausseListeCoursesTest : CoursesRepositoryContrat() {
    override fun creer(): CoursesRepository = FausseListeCourses()
}
