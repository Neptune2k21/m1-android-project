package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import com.example.m1_android_project.core.testing.FauxMenuDao
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Le même contrat pour les vrais menus et pour leur faux */
abstract class MenuRepositoryContrat {
    abstract fun creer(): MenuRepository

    private val depot by lazy { creer() }
    private val shakshuka = ElementMenu("mealdb:1", "Shakshuka", "https://exemple.test/shakshuka.jpg")
    private val affogato = ElementMenu("mealdb:2", "Affogato")
    private val vin = ElementMenu("vin:merlot", "Merlot souple", parAccord = true)

    @Test
    fun `le brouillon est cree vide une fois puis repris`() = runTest {
        val id = depot.brouillon()

        assertEquals(id, depot.brouillon())
        val menu = menu(id)
        assertEquals(Triple(null, Menu.CONVIVES_PAR_DEFAUT, emptyMap<PlaceMenu, ElementMenu>()), Triple(menu.occasion, menu.convives, menu.elements))
        assertEquals(false, menu.garde)
    }

    @Test
    fun `un menu garde laisse la place a un nouveau brouillon`() = runTest {
        val premier = depot.brouillon()
        depot.placer(premier, PlaceMenu.Plat, shakshuka)

        depot.garder(premier)
        val second = depot.brouillon()

        assertNotEquals(premier, second)
        assertEquals(true, menu(premier).garde)
        assertEquals(mapOf(PlaceMenu.Plat to shakshuka), menu(premier).elements)
        assertEquals(emptyMap<PlaceMenu, ElementMenu>(), menu(second).elements)
    }

    @Test
    fun `placer remplace la place et null la libere`() = runTest {
        val id = depot.brouillon()
        depot.placer(id, PlaceMenu.Plat, affogato)
        depot.placer(id, PlaceMenu.Boisson, vin)

        depot.placer(id, PlaceMenu.Plat, shakshuka)
        depot.placer(id, PlaceMenu.Dessert, affogato)
        depot.placer(id, PlaceMenu.Boisson, null)

        assertEquals(mapOf(PlaceMenu.Plat to shakshuka, PlaceMenu.Dessert to affogato), menu(id).elements)
    }

    @Test
    fun `les convives restent entre 1 et 12 et une occasion vide revient au jour`() = runTest {
        val id = depot.brouillon()

        depot.changer(id, "  Samedi soir ", 40)
        assertEquals("Samedi soir" to 12, menu(id).let { it.occasion to it.convives })

        depot.changer(id, " ", 0)
        assertEquals(null to 1, menu(id).let { it.occasion to it.convives })
    }

    @Test
    fun `plusieurs menus reviennent dans l ordre demande sans les absents`() = runTest {
        val premier = depot.brouillon()
        depot.garder(premier)
        val second = depot.brouillon()

        assertEquals(listOf(second, premier), depot.observerParIds(listOf(second, 99, premier)).first().map { it.id })
        assertNull(depot.observer(99).first())
    }

    private suspend fun menu(id: Long) = depot.observer(id).first()!!
}

class MenuRepositoryRoomTest : MenuRepositoryContrat() {
    private val horloge = Clock.fixed(Instant.ofEpochMilli(42), ZoneOffset.UTC)

    override fun creer(): MenuRepository = MenuRepositoryRoom(FauxMenuDao(), horloge)
}

class FauxMenuRepositoryTest : MenuRepositoryContrat() {
    override fun creer(): MenuRepository = FauxMenuRepository()
}
