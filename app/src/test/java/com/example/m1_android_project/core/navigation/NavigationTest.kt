package com.example.m1_android_project.core.navigation

import android.net.Uri
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestinationBuilder
import androidx.navigation.NavGraph
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavGraphNavigator
import androidx.navigation.NavOptions
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.Navigator
import androidx.navigation.NavigatorProvider
import androidx.navigation.navOptions
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.slot
import io.mockk.verify
import kotlin.reflect.KClass
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Test

class NavigationTest {
    init {
        // Les routes passent par Uri.parse, absent de la JVM
        mockkStatic(Uri::class)
        every { Uri.parse(any()) } answers { mockk<Uri>(relaxed = true) }
    }

    private val fournisseur = NavigatorProvider().apply {
        addNavigator(NavGraphNavigator(this))
        addNavigator(Ecrans())
    }

    private val graphe: NavGraph = NavGraphBuilder(fournisseur, Routes.Carte::class, null, emptyMap()).apply {
        Onglet.entries.forEach { ecran(it.route::class) }
        ecran(Routes.Fiche::class)
    }.build()

    @Test
    fun `les cinq onglets gardent leur ordre`() {
        assertEquals(
            listOf(Routes.Carte, Routes.Explorer(), Routes.Accords, Routes.Courses, Routes.Favoris),
            Onglet.entries.map { it.route },
        )
    }

    @Test
    fun `chaque onglet se reconnait et un ecran par-dessus n en est pas un`() {
        Onglet.entries.forEach { onglet -> assertEquals(onglet, destination(onglet.route::class).onglet()) }
        assertNull(destination(Routes.Fiche::class).onglet())
        assertNull((null as NavDestination?).onglet())
    }

    @Test
    fun `changer d onglet garde la pile du precedent et la retrouve`() {
        val options = naviguer(Routes.Courses) { allerA(Onglet.Courses) }

        assertTrue(options.shouldLaunchSingleTop())
        assertTrue(options.shouldRestoreState())
        assertTrue(options.shouldPopUpToSaveState())
        assertEquals(graphe.findStartDestination().id, options.popUpToId)
    }

    @Test
    fun `un raccourci de la carte ouvre un explorer neuf avec son filtre`() {
        val filtre = Routes.Explorer(categorie = "Pasta")

        val options = naviguer(filtre) { ouvrirExplorerAvecFiltre(filtre) }

        assertTrue(options.shouldLaunchSingleTop())
        assertFalse("Le filtre ne doit pas être écrasé par l'Explorer sauvegardé", options.shouldRestoreState())
        assertEquals(graphe.findStartDestination().id, options.popUpToId)
    }

    @Test
    fun `les routes survivent a la sauvegarde de l etat`() {
        val routes = listOf(
            Routes.Explorer("Pasta", "Italian", "Vegetarien", "mealdb:1", "IT"),
            Routes.Fiche("mealdb:52777"),
            Routes.Cocktail("cocktaildb:11000"),
            Routes.Cuisine("mealdb:52777", 6),
            Routes.Vin("vin:merlot"),
            Routes.Table("mealdb:52777"),
            Routes.ComposerMenu(3, plat = "mealdb:1", boisson = "vin:merlot"),
            Routes.ChoixMenu("Entree", "Starter"),
        )
        routes.forEach { route -> assertEquals(route, allerRetour(route)) }
        listOf(Routes.CarteMonde, Routes.APropos, Routes.Reglages, Routes.Nappe, Routes.PremierLancement)
            .forEach { route -> assertEquals(route, allerRetour(route)) }
    }

    @After
    fun liberer() = unmockkStatic(Uri::class)

    private fun naviguer(route: Any, action: NavController.() -> Unit): NavOptions {
        val options = slot<NavOptionsBuilder.() -> Unit>()
        val controleur = mockk<NavController>(relaxed = true)
        every { controleur.graph } returns graphe
        controleur.action()
        verify { controleur.navigate(route, capture(options)) }
        return navOptions(options.captured)
    }

    private fun NavGraphBuilder.ecran(route: KClass<*>) =
        destination(NavDestinationBuilder(fournisseur.getNavigator(Ecrans::class.java), route, emptyMap()))

    private fun destination(route: KClass<*>): NavDestination = graphe.first { it.hasRoute(route) }

    @Suppress("UNCHECKED_CAST")
    private fun <T : Any> allerRetour(route: T): T {
        val serialiseur = serializer(route::class.java) as kotlinx.serialization.KSerializer<T>
        return Json.decodeFromString(serialiseur, Json.encodeToString(serialiseur, route))
    }

    /** Un navigateur sans écran : le graphe se construit sur la JVM */
    @Navigator.Name("ecran")
    private class Ecrans : Navigator<NavDestination>() {
        override fun createDestination() = NavDestination(this)
    }
}
