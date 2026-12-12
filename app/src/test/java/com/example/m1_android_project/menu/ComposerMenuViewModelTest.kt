package com.example.m1_android_project.menu

import androidx.lifecycle.SavedStateHandle
import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.FausseListeCourses
import com.example.m1_android_project.core.data.FauxAccordsRepository
import com.example.m1_android_project.core.data.FauxFavorisRepository
import com.example.m1_android_project.core.data.FauxMenuRepository
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.data.TypeFavori
import com.example.m1_android_project.core.data.VinRepository
import com.example.m1_android_project.core.model.Accords
import com.example.m1_android_project.core.model.Apercu
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PlaceMenu
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.PrioriteAccord
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.ReglesRegimesTest
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.lignes
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ComposerMenuViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val shakshuka = Recette("mealdb:1", "Shakshuka", listOf(Ingredient("Eggs", lireQuantite("4")), Ingredient("Tomatoes", lireQuantite("400 g"))), listOf("Cook."))
    private val soupe = Recette("mealdb:2", "Soup", listOf(Ingredient("Leek", lireQuantite("2"))), listOf("Simmer."), portionsBase = 2)
    private val affogato = Recette("mealdb:3", "Affogato", listOf(Ingredient("Ice cream", lireQuantite("500 ml"))), listOf("Pour."))
    private val merlot = Vin("vin:merlot", "Merlot souple", "Merlot", CouleurVin.Rouge, "Souple", emptyList(), temperatureServiceCelsius = 16)
    private val mojito = Cocktail("cocktaildb:11000", "Mojito", true, listOf(Ingredient("Light rum", lireQuantite("2 oz"))), listOf("Muddle."))
    private val citronnade = Cocktail("cocktaildb:13036", "Lemonade", false, listOf(Ingredient("Lemon", lireQuantite("1"))), listOf("Stir."))

    private val fichesRecettes = mutableMapOf(shakshuka.id to shakshuka, soupe.id to soupe, affogato.id to affogato)
    private val recettes = object : RecetteRepository {
        override fun observerRecette(id: String): Flow<UiState<Recette>> =
            flowOf(fichesRecettes[id]?.let { UiState.Contenu(it) } ?: UiState.Erreur(AppError.HorsLigne))

        override suspend fun rechercher(nom: String): ResultatApi<List<Recette>> = ResultatApi.Succes(emptyList())
    }
    private val boissons = object : BoissonRepository {
        override fun observerCocktail(id: String): Flow<UiState<Cocktail>> =
            flowOf(listOf(mojito, citronnade).firstOrNull { it.id == id }?.let { UiState.Contenu(it) } ?: UiState.Erreur(AppError.HorsLigne))

        override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> = ResultatApi.Succes(emptyList())
        override suspend fun listerCocktails(avecAlcool: Boolean): ResultatApi<List<Apercu>> = ResultatApi.Succes(emptyList())
    }
    private val vins = object : VinRepository {
        override suspend fun catalogue(): List<Vin> = listOf(merlot)
    }
    private val accords = FauxAccordsRepository(Accords(PrioriteAccord.Vin, listOf(merlot.id), listOf(mojito.id), listOf(citronnade.id)))
    private val fiches = FichesMenu(recettes, boissons, vins, accords, ReglesRegimesTest.chargerRegles())

    private val menus = FauxMenuRepository()
    private val favoris = FauxFavorisRepository()
    private val courses = FausseListeCourses()
    private val profils = FauxProfilRepository()

    private fun viewModel(navigation: SavedStateHandle = SavedStateHandle()) =
        ComposerMenuViewModel(navigation, menus, favoris, courses, fiches, profils)

    private suspend fun adulte() = profils.terminerPremierLancement(Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails))

    @Test
    fun `le brouillon s ouvre vide puis se retrouve`() = runTest {
        val premier = viewModel().compose()
        viewModel().compose().let { assertEquals(premier.menu.id, it.menu.id) }

        assertTrue(premier.vide)
        assertEquals(4, premier.menu.convives)
    }

    @Test
    fun `choisir le plat sert un vin a un adulte`() = runTest {
        adulte()
        val viewModel = viewModel().also { garderOuvert(it) }

        viewModel.choisir(PlaceMenu.Plat, shakshuka.id)
        val compose = viewModel.compose { it.menu.elements.size == 2 && it.details.sansAlcool != null }

        assertEquals("Shakshuka", compose.menu.elements[PlaceMenu.Plat]?.nom)
        assertEquals(merlot.id to true, compose.menu.elements[PlaceMenu.Boisson]?.let { it.id to it.parAccord })
        assertEquals(listOf("Eggs", "Tomatoes"), compose.details.ingredients[PlaceMenu.Plat])
        assertEquals(true to "Lemonade", compose.details.alcool to compose.details.sansAlcool)
    }

    @Test
    fun `sans alcool le plat est servi avec une boisson sans alcool`() = runTest {
        val viewModel = viewModel().also { garderOuvert(it) }

        viewModel.choisir(PlaceMenu.Plat, shakshuka.id)
        val compose = viewModel.compose { it.menu.elements.size == 2 }

        assertEquals(citronnade.id, compose.menu.elements[PlaceMenu.Boisson]?.id)
        assertEquals(false to null, compose.details.alcool to compose.details.sansAlcool)
    }

    @Test
    fun `une boisson choisie a la main reste quand le plat change`() = runTest {
        adulte()
        val viewModel = viewModel().also { garderOuvert(it) }
        viewModel.choisir(PlaceMenu.Boisson, mojito.id)
        viewModel.compose { PlaceMenu.Boisson in it.menu.elements }

        viewModel.choisir(PlaceMenu.Plat, soupe.id)
        val compose = viewModel.compose { PlaceMenu.Plat in it.menu.elements && it.enCours.isEmpty() }

        assertEquals(mojito.id to false, compose.menu.elements[PlaceMenu.Boisson]?.let { it.id to it.parAccord })
    }

    @Test
    fun `les courses partent aux convives et le vin en bouteilles`() = runTest {
        adulte()
        val viewModel = viewModel().also { garderOuvert(it) }
        viewModel.choisir(PlaceMenu.Plat, shakshuka.id)
        viewModel.choisir(PlaceMenu.Dessert, affogato.id)
        val id = viewModel.compose { it.menu.elements.size == 3 }.menu.id
        viewModel.changer("Samedi soir", 6)
        viewModel.compose { it.menu.convives == 6 }

        viewModel.envoyerAuxCourses()
        runCurrent()

        val plats = courses.plats.value
        assertEquals(listOf("Shakshuka", "Affogato", "Merlot souple"), plats.map { it.nom })
        assertTrue(plats.all { it.menuId == id && it.portions == 6 })
        assertEquals(
            listOf("Eggs" to lireQuantite("6"), "Tomatoes" to lireQuantite("600 g"), "Ice cream" to lireQuantite("750 ml"), "Merlot wine" to lireQuantite("2 bottles")),
            plats.lignes().map { it.nom to it.quantite },
        )
        assertEquals(AvisMenu.Envoye(3, 6, misAJour = false), viewModel.avis.value)
        assertTrue(menus.observer(id).first()!!.garde)
    }

    @Test
    fun `renvoye le menu met la liste a jour`() = runTest {
        val viewModel = viewModel().also { garderOuvert(it) }
        viewModel.choisir(PlaceMenu.Entree, soupe.id)
        viewModel.compose { PlaceMenu.Entree in it.menu.elements }
        viewModel.envoyerAuxCourses()
        runCurrent()

        viewModel.envoyerAuxCourses()
        runCurrent()

        assertEquals(AvisMenu.Envoye(1, 4, misAJour = true), viewModel.avis.value)
    }

    @Test
    fun `le coeur garde le menu et le suivant repart de zero`() = runTest {
        val viewModel = viewModel().also { garderOuvert(it) }
        viewModel.choisir(PlaceMenu.Dessert, affogato.id)
        val menu = viewModel.compose { it.menu.elements.isNotEmpty() }.menu

        viewModel.basculerFavori()
        viewModel.compose { it.favori }

        assertEquals(listOf(menu.idFavori), favoris.observer(TypeFavori.Menu).first().map { it.id })
        assertNotEquals(menu.id, viewModel().compose().menu.id)
    }

    @Test
    fun `la table dressee remplit le menu une seule fois`() = runTest {
        adulte()
        val navigation = SavedStateHandle(mapOf("plat" to shakshuka.id, "dessert" to affogato.id, "boisson" to mojito.id))
        val viewModel = viewModel(navigation).also { garderOuvert(it) }
        val rempli = viewModel.compose { it.menu.elements.size == 3 }
        assertEquals(mojito.id to true, rempli.menu.elements[PlaceMenu.Boisson]?.let { it.id to it.parAccord })

        viewModel.retirer(PlaceMenu.Dessert)
        viewModel.compose { it.menu.elements.size == 2 }
        val rouvert = viewModel(navigation).compose()
        runCurrent()

        assertEquals(rempli.menu.id, rouvert.menu.id)
        assertNull(menus.observer(rouvert.menu.id).first()!!.elements[PlaceMenu.Dessert])
    }

    @Test
    fun `une fiche hors ligne previent sans toucher au menu`() = runTest {
        val viewModel = viewModel().also { garderOuvert(it) }
        viewModel.compose()

        viewModel.choisir(PlaceMenu.Plat, "mealdb:404")
        runCurrent()

        assertEquals(AvisMenu.Indisponible(AppError.HorsLigne), viewModel.avis.value)
        assertTrue(viewModel.compose().vide)
    }

    @Test
    fun `l occasion et les convives se modifient`() = runTest {
        val viewModel = viewModel().also { garderOuvert(it) }
        viewModel.compose()

        viewModel.changer("  Anniversaire ", 20)

        assertEquals("Anniversaire" to 12, viewModel.compose { it.menu.occasion != null }.menu.let { it.occasion to it.convives })
    }

    @Test
    fun `un menu supprime s ouvre sur une erreur`() = runTest {
        val viewModel = viewModel(SavedStateHandle(mapOf("id" to 999L)))

        assertEquals(UiState.Erreur(AppError.Introuvable), viewModel.etat.first { it !is UiState.Chargement })
    }

    @Test
    fun `retirer le coeur ne rend pas le menu au brouillon`() = runTest {
        val viewModel = viewModel().also { garderOuvert(it) }
        viewModel.compose()
        viewModel.basculerFavori()
        viewModel.compose { it.favori }

        viewModel.basculerFavori()

        assertTrue(!viewModel.compose { !it.favori }.favori)
        assertTrue(favoris.observer(TypeFavori.Menu).first().isEmpty())
    }

    @Test
    fun `un menu vide ne part pas et une fiche perdue bloque tout l envoi`() = runTest {
        val viewModel = viewModel().also { garderOuvert(it) }
        viewModel.compose()
        viewModel.envoyerAuxCourses()
        runCurrent()
        assertNull(viewModel.avis.value)

        viewModel.choisir(PlaceMenu.Plat, soupe.id)
        viewModel.compose { it.menu.elements.isNotEmpty() }
        fichesRecettes.remove(soupe.id)
        viewModel.envoyerAuxCourses()
        runCurrent()

        assertEquals(AvisMenu.Indisponible(AppError.HorsLigne), viewModel.avis.value)
        assertTrue(courses.plats.first().isEmpty())
    }

    private fun TestScope.garderOuvert(viewModel: ComposerMenuViewModel) {
        backgroundScope.launch { viewModel.etat.collect {} }
    }

    private suspend fun ComposerMenuViewModel.compose(condition: (MenuCompose) -> Boolean = { true }): MenuCompose =
        etat.map { (it as? UiState.Contenu)?.donnees }.filterNotNull().first(condition)
}
