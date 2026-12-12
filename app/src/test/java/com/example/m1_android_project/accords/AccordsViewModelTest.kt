package com.example.m1_android_project.accords

import androidx.lifecycle.SavedStateHandle
import com.example.m1_android_project.core.data.AccordsRepository
import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.CarteDuJour
import com.example.m1_android_project.core.data.CarteDuJourRepository
import com.example.m1_android_project.core.data.DessertRepository
import com.example.m1_android_project.core.data.FauxAccordsRepository
import com.example.m1_android_project.core.data.FauxDessertRepository
import com.example.m1_android_project.core.data.VinRepository
import com.example.m1_android_project.core.model.Accords
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.PrioriteAccord
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.ReglesRegimesTest
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.servie
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.FauxRecetteRepository
import com.example.m1_android_project.core.testing.Fixtures
import com.example.m1_android_project.core.testing.MainDispatcherRule
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AccordsViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val plat = Fixtures.recette
    private val recettes = FauxRecetteRepository().apply { etat.value = UiState.Contenu(plat) }
    private val profils = FauxProfilRepository()
    private var accords: AccordsRepository = FauxAccordsRepository()
    private var desserts: DessertRepository = FauxDessertRepository()
    private val alcoolises = mutableSetOf("cocktaildb:11000", "cocktaildb:11007")
    private val sauvignon = Vin("vin:sauvignon-blanc", "Sauvignon blanc", "Sauvignon", CouleurVin.Blanc, "Vif", emptyList(), temperatureServiceCelsius = 9)

    private var lireVins: () -> List<Vin> = { listOf(sauvignon) }
    private val vins = object : VinRepository {
        override suspend fun catalogue(): List<Vin> = lireVins()
    }
    private val etatsBoissons = mutableMapOf<String, UiState<Cocktail>>()
    private val ingredients = mutableMapOf<String, List<String>>()
    private val boissons = object : BoissonRepository {
        override fun observerCocktail(id: String): Flow<UiState<Cocktail>> {
            etatsBoissons[id]?.let { return flowOf(it) }
            val composition = ingredients[id].orEmpty().map { Ingredient(it) }
            return flowOf(UiState.Contenu(Cocktail(id, "Boisson $id", id in alcoolises, composition, listOf("Mélanger."))))
        }

        override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> = ResultatApi.Succes(emptyList())
        override suspend fun listerCocktails(avecAlcool: Boolean) = ResultatApi.Succes(emptyList<com.example.m1_android_project.core.model.Apercu>())
    }

    private val platDuJour = Recette("mealdb:52772", "Teriyaki Chicken Casserole", emptyList(), listOf("Bake."), categorie = "Chicken")
    private val cartes = object : CarteDuJourRepository {
        override suspend fun carteDuJour(profil: Profil) =
            UiState.Contenu(CarteDuJour(LocalDate.of(2026, 12, 6), platDuJour, Place.Vide, Place.Vide))
    }

    private fun viewModel(navigation: SavedStateHandle = SavedStateHandle(mapOf("id" to plat.id))) =
        AccordsViewModel(navigation, recettes, profils, cartes, accords, vins, boissons, desserts, ReglesRegimesTest.chargerRegles())

    private suspend fun adulte() = profils.terminerPremierLancement(Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails))

    @Test
    fun `un adulte voit un vin et un cocktail autour du plat`() = runTest {
        adulte()

        val table = viewModel().servie()

        assertEquals(plat, table.plat)
        assertTrue(table.selecteur && table.avecAlcool)
        assertEquals(Place.Servie(sauvignon), table.verre)
        assertEquals("cocktaildb:11000", table.cocktail.servie()?.id)
        assertEquals(Place.Servie(FauxDessertRepository.Exemple), table.dessert)
        assertTrue(table.alcoolServi)
    }

    @Test
    fun `sans alcool les verres et le dessert le sont aussi`() = runTest {
        adulte()
        val demandes = mutableListOf<PreferenceBoissons>()
        desserts = object : DessertRepository {
            override suspend fun dessertPour(recette: Recette, profil: Profil): ResultatApi<Recette?> {
                demandes += profil.preferenceBoissons
                return ResultatApi.Succes(FauxDessertRepository.Exemple)
            }
        }
        val viewModel = viewModel()
        garderOuvert(viewModel)
        viewModel.servie()

        viewModel.choisirAlcool(false)
        val table = viewModel.servie { !it.avecAlcool }

        assertTrue(table.selecteur)
        assertEquals(listOf("cocktaildb:13036", "cocktaildb:12862"), listOf(table.verre.servie()?.id, table.cocktail.servie()?.id))
        assertFalse(table.alcoolServi)
        assertEquals(listOf(PreferenceBoissons.VinsEtCocktails, PreferenceBoissons.SansAlcool), demandes)
        // Le même dessert reste servi pendant qu'on le vérifie
        assertEquals(Place.Servie(FauxDessertRepository.Exemple), table.dessert)
    }

    @Test
    fun `un mineur n'a ni selecteur ni alcool`() = runTest {
        profils.terminerPremierLancement(Profil(Majorite.Mineur, PreferenceBoissons.VinsEtCocktails))
        val viewModel = viewModel()
        viewModel.choisirAlcool(true)

        val table = viewModel.servie()

        assertFalse(table.selecteur || table.avecAlcool || table.alcoolServi)
        assertEquals("cocktaildb:13036", table.verre.servie()?.id)
    }

    @Test
    fun `une boisson sans alcool mal rangee n'est jamais servie`() = runTest {
        alcoolises += "cocktaildb:12862"

        val table = viewModel().servie()

        assertEquals(Place.Vide, table.cocktail)
    }

    @Test
    fun `une boisson qui ne convient pas au regime laisse sa place a la suivante`() = runTest {
        accords = sansAlcool("cocktaildb:lassi", "cocktaildb:limeade", "cocktaildb:orangeade")
        ingredients["cocktaildb:lassi"] = listOf("Yoghurt", "Mango")
        profils.terminerPremierLancement(Profil(regimes = setOf(Regime.Vegetalien)))

        val table = viewModel().servie()

        assertEquals("cocktaildb:limeade", table.verre.servie()?.id)
        assertEquals("cocktaildb:orangeade", table.cocktail.servie()?.id)
    }

    @Test
    fun `la seconde boisson change d'un plat a l'autre mais pas d'une ouverture a l'autre`() = runTest {
        val liste = (1..6).map { "cocktaildb:boisson-$it" }
        accords = sansAlcool(*liste.toTypedArray())

        val secondes = (1..12).map { numero ->
            val plat = plat.copy(id = "mealdb:$numero")
            recettes.etat.value = UiState.Contenu(plat)
            val table = viewModel(SavedStateHandle(mapOf("id" to plat.id))).servie()
            assertEquals("La boisson phare reste la première", liste.first(), table.verre.servie()?.id)
            assertEquals(table, viewModel(SavedStateHandle(mapOf("id" to plat.id))).servie())
            table.cocktail.servie()?.id
        }

        assertTrue(secondes.toSet().size > 1)
    }

    @Test
    fun `un dessert hors ligne ou absent laisse la table servie`() = runTest {
        desserts = FauxDessertRepository(ResultatApi.Echec(AppError.HorsLigne))
        assertEquals(Place.Indisponible(AppError.HorsLigne), viewModel().servie().dessert)

        desserts = FauxDessertRepository(ResultatApi.Succes(null))
        assertEquals(Place.Vide, viewModel().servie().dessert)
    }

    @Test
    fun `des regles illisibles rendent les verres indisponibles sans cacher le plat`() = runTest {
        accords = object : AccordsRepository {
            override suspend fun accords(recette: Recette, profil: Profil): Accords = throw IOException("illisible")
        }

        val table = viewModel().servie()

        assertEquals(Place.Indisponible(AppError.Serveur), table.verre)
        assertEquals(Place.Indisponible(AppError.Serveur), table.cocktail)
        assertEquals(plat, table.plat)
    }

    @Test
    fun `le plat introuvable est une erreur de l'ecran`() = runTest {
        recettes.etat.value = UiState.Erreur(AppError.Introuvable)

        assertEquals(UiState.Erreur(AppError.Introuvable), viewModel().etat.first { it !is UiState.Chargement })
    }

    @Test
    fun `l'onglet seul dresse la table du plat de la carte du jour`() = runTest {
        val table = viewModel(SavedStateHandle()).servie()

        assertEquals(platDuJour, table.plat)
        assertTrue(recettes.observations.isEmpty())
    }

    @Test
    fun `un vin absent du catalogue ou illisible laisse le cocktail servi`() = runTest {
        adulte()
        lireVins = { emptyList() }
        val absent = viewModel().servie()
        assertEquals(Place.Indisponible(AppError.Introuvable), absent.verre)
        assertEquals("cocktaildb:11000", absent.cocktail.servie()?.id)

        lireVins = { throw IOException("illisible") }
        assertEquals(Place.Indisponible(AppError.Serveur), viewModel().servie().verre)
    }

    @Test
    fun `un accord sans vin sert les boissons sans alcool meme a un adulte`() = runTest {
        adulte()
        accords = FauxAccordsRepository(Accords(PrioriteAccord.SansAlcool, emptyList(), emptyList(), listOf("cocktaildb:13036")))

        val table = viewModel().servie()

        assertTrue(table.avecAlcool)
        assertEquals("cocktaildb:13036", table.verre.servie()?.id)
        assertEquals(Place.Vide, table.cocktail)
    }

    @Test
    fun `une boisson hors ligne rend sa place indisponible et une boisson en chargement la laisse en cours`() = runTest {
        etatsBoissons["cocktaildb:13036"] = UiState.Erreur(AppError.HorsLigne)
        etatsBoissons["cocktaildb:12862"] = UiState.Erreur(AppError.HorsLigne)
        val horsLigne = viewModel().servie()
        assertEquals(Place.Indisponible(AppError.HorsLigne), horsLigne.verre)
        assertEquals(Place.Indisponible(AppError.HorsLigne), horsLigne.cocktail)

        etatsBoissons["cocktaildb:12862"] = UiState.Chargement
        val enCours = viewModel().etat.map { (it as? UiState.Contenu)?.donnees }.filterNotNull()
            .first { it.dessert !is Place.EnCours }
        assertEquals(Place.EnCours, enCours.verre)
    }

    @Test
    fun `reessayer relance le dessert qui avait echoue`() = runTest {
        var reponse: ResultatApi<Recette?> = ResultatApi.Echec(AppError.HorsLigne)
        desserts = object : DessertRepository {
            override suspend fun dessertPour(recette: Recette, profil: Profil) = reponse
        }
        val viewModel = viewModel()
        garderOuvert(viewModel)
        assertEquals(Place.Indisponible(AppError.HorsLigne), viewModel.servie().dessert)

        reponse = ResultatApi.Succes(FauxDessertRepository.Exemple)
        viewModel.reessayer()

        assertEquals(Place.Servie(FauxDessertRepository.Exemple), viewModel.servie { it.dessert is Place.Servie }.dessert)
    }

    @Test
    fun `un plat lu dans le cache garde son erreur de rafraichissement`() = runTest {
        recettes.etat.value = UiState.Contenu(plat, AppError.HorsLigne)

        val etat = viewModel().etat.first { it is UiState.Contenu }

        assertEquals(AppError.HorsLigne, (etat as UiState.Contenu).erreur)
    }

    private fun sansAlcool(vararg mocktails: String) = FauxAccordsRepository(
        Accords(PrioriteAccord.Mixte, listOf(sauvignon.id), listOf("cocktaildb:11000"), mocktails.toList()),
    )

    private fun TestScope.garderOuvert(viewModel: AccordsViewModel) {
        backgroundScope.launch { viewModel.etat.collect {} }
    }

    // La première table dont chaque place a fini de charger
    private suspend fun AccordsViewModel.servie(condition: (TableDressee) -> Boolean = { true }): TableDressee =
        etat.map { (it as? UiState.Contenu)?.donnees }.filterNotNull().first { table ->
            listOf(table.verre, table.cocktail, table.dessert).none { it is Place.EnCours } && condition(table)
        }
}
