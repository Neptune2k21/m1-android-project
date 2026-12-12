package com.example.m1_android_project.favoris

import app.cash.turbine.test
import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.FauxFavorisRepository
import com.example.m1_android_project.core.data.FauxMenuRepository
import com.example.m1_android_project.core.data.PhotosHorsLigne
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.data.TypeFavori
import com.example.m1_android_project.core.data.VinRepository
import com.example.m1_android_project.core.model.Apercu
import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavorisViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val recette = Recette("mealdb:52777", "Salade", emptyList(), listOf("Mélanger."), photoUrl = "https://exemple.test/salade.jpg")
    private val mojito = Cocktail("cocktaildb:11007", "Mojito", true, emptyList(), listOf("Mélanger."))
    private val mocktail = Cocktail("cocktaildb:178332", "Virgin Mojito", false, emptyList(), listOf("Mélanger."))
    private val vin = Vin("vin:merlot", "Merlot", "Merlot", CouleurVin.Rouge,
        "Souple", listOf("Volaille"), temperatureServiceCelsius = 16)
    private val depot = FauxFavorisRepository()
    private val recettes = FauxRecettes(recette)
    private val boissons = FauxBoissons(listOf(mojito, mocktail))
    private val vins = FauxVins(listOf(vin))
    private val profils = FauxProfil()
    private val photos = FauxPhotos()
    private val menus = FauxMenuRepository()

    private fun creerViewModel(profil: Profil = Profil()): FavorisViewModel {
        profils.etat.value = profil
        return FavorisViewModel(depot, recettes, boissons, vins, profils, photos, menus)
    }

    @Test
    fun ajouterDepuisExplorerChargeLeDetailEtPublieLeFavori() = runTest {
        val viewModel = creerViewModel()
        abonner(viewModel)

        viewModel.basculer(TypeFavori.Plat, recette.id)
        advanceUntilIdle()

        assertEquals(setOf(recette.id), viewModel.idsPlats.value)
        assertEquals(listOf(recette), viewModel.favorisPlats.value)
        assertEquals(listOf(recette.id), recettes.charges)
        assertEquals(recette.photoUrl, photos.photosSauvees[recette.id])
    }

    @Test
    fun cocktailsEtVinsSontDansLaMemeListeDeBoissonsEtSeRetirent() = runTest {
        val viewModel = creerViewModel(Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails))
        abonner(viewModel)
        viewModel.basculer(TypeFavori.Boisson, mojito.id)
        advanceUntilIdle()
        viewModel.basculer(TypeFavori.Boisson, vin.id)
        advanceUntilIdle()

        assertEquals(listOf(mojito, vin), viewModel.favorisBoissons.value)

        viewModel.basculer(TypeFavori.Boisson, mojito.id)
        advanceUntilIdle()
        assertEquals(listOf(vin), viewModel.favorisBoissons.value)
    }

    @Test
    fun profilSansAlcoolMasqueLesVinsEtCocktailsAlcoolisesMaisGardeLesMocktails() = runTest {
        val viewModel = creerViewModel(Profil(Majorite.Mineur, PreferenceBoissons.SansAlcool))

        viewModel.favorisBoissons.test {
            assertEquals(emptyList<Boisson>(), awaitItem())
            depot.basculer(TypeFavori.Boisson, mojito.id)
            depot.basculer(TypeFavori.Boisson, mocktail.id)
            depot.basculer(TypeFavori.Boisson, vin.id)
            advanceUntilIdle()

            assertEquals(listOf(mocktail), awaitItem())
        }
        assertTrue(viewModel.favorisBoissons.value.none { it is Vin })
    }

    @Test
    fun lesMenusAuCoeurArriventDansLOrdreEtSeRetirent() = runTest {
        val viewModel = creerViewModel()
        backgroundScope.launch { viewModel.favorisMenus.collect {} }
        val premier = menus.brouillon().also { menus.changer(it, "Samedi soir", 6); menus.garder(it) }
        val second = menus.brouillon()
        depot.basculer(TypeFavori.Menu, "menu:$second")
        depot.basculer(TypeFavori.Menu, "menu:$premier")
        advanceUntilIdle()

        assertEquals(listOf(second, premier), viewModel.favorisMenus.value.map { it.id })

        viewModel.basculer(TypeFavori.Menu, "menu:$second")
        advanceUntilIdle()
        assertEquals(listOf("Samedi soir"), viewModel.favorisMenus.value.map { it.occasion })
    }

    @Test
    fun unMenuSeMetAuCoeurSansRienTelecharger() = runTest {
        val viewModel = creerViewModel()
        backgroundScope.launch { viewModel.favorisMenus.collect {} }
        val id = menus.brouillon()

        viewModel.basculer(TypeFavori.Menu, "menu:$id")
        advanceUntilIdle()

        assertEquals(listOf(id), viewModel.favorisMenus.value.map { it.id })
        assertTrue(photos.photosSauvees.isEmpty())
    }

    @Test
    fun uneFicheIntrouvableOuSansPhotoGardeeNEntrePasEnFavori() = runTest {
        val viewModel = creerViewModel(Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails))
        abonner(viewModel)

        recettes.reponse = UiState.Erreur(AppError.HorsLigne)
        viewModel.basculer(TypeFavori.Plat, recette.id)
        viewModel.basculer(TypeFavori.Boisson, "vin:inconnu")
        viewModel.basculer(TypeFavori.Boisson, "autre:1")
        advanceUntilIdle()
        recettes.reponse = UiState.Contenu(recette)
        photos.copieImpossible = true
        viewModel.basculer(TypeFavori.Plat, recette.id)
        advanceUntilIdle()

        assertTrue(viewModel.idsPlats.value.isEmpty())
        assertTrue(viewModel.idsBoissons.value.isEmpty())
    }

    @Test
    fun retirerUnFavoriOublieSaPhotoLocale() = runTest {
        val viewModel = creerViewModel()
        abonner(viewModel)
        viewModel.basculer(TypeFavori.Plat, recette.id)
        advanceUntilIdle()
        assertEquals(recette.photoUrl, viewModel.photoLocale(recette.id))

        viewModel.basculer(TypeFavori.Plat, recette.id)
        advanceUntilIdle()

        assertTrue(viewModel.idsPlats.value.isEmpty())
        assertTrue(recette.id !in photos.photosSauvees)
    }

    private fun kotlinx.coroutines.test.TestScope.abonner(viewModel: FavorisViewModel) {
        backgroundScope.launch { viewModel.idsPlats.collect {} }
        backgroundScope.launch { viewModel.idsBoissons.collect {} }
        backgroundScope.launch { viewModel.favorisPlats.collect {} }
        backgroundScope.launch { viewModel.favorisBoissons.collect {} }
    }

    private class FauxRecettes(private val fiche: Recette) : RecetteRepository {
        val charges = mutableListOf<String>()
        var reponse: UiState<Recette> = UiState.Contenu(fiche)
        override fun observerRecette(id: String): Flow<UiState<Recette>> {
            charges += id
            return flowOf(reponse)
        }
        override fun observerEnCache(ids: List<String>) = flowOf(listOf(fiche).filter { it.id in ids })
        override suspend fun rechercher(nom: String): ResultatApi<List<Recette>> = ResultatApi.Succes(emptyList())
    }

    private class FauxBoissons(private val catalogue: List<Cocktail>) : BoissonRepository {
        override fun observerCocktail(id: String): Flow<UiState<Cocktail>> =
            flowOf(UiState.Contenu(catalogue.first { it.id == id }))
        override fun observerEnCache(ids: List<String>): Flow<List<Cocktail>> =
            flowOf(catalogue.filter { it.id in ids })
        override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> =
            ResultatApi.Succes(emptyList())
        override suspend fun listerCocktails(avecAlcool: Boolean): ResultatApi<List<Apercu>> =
            ResultatApi.Succes(emptyList())
    }

    private class FauxVins(private val catalogue: List<Vin>) : VinRepository {
        override suspend fun catalogue(): List<Vin> = catalogue
    }

    private class FauxProfil : ProfilRepository {
        val etat = MutableStateFlow(Profil())
        override val profil: Flow<Profil> = etat
        override val premierLancementTermine: Flow<Boolean> = flowOf(true)
        override suspend fun terminerPremierLancement(profil: Profil) {
            etat.value = profil
        }
    }

    private class FauxPhotos : PhotosHorsLigne {
        val photosSauvees = mutableMapOf<String, String?>()
        var copieImpossible = false
        override fun garder(urls: List<String>) = Unit
        override suspend fun garderFavori(id: String, url: String?): Boolean {
            if (copieImpossible) return false
            photosSauvees[id] = url
            return true
        }
        override fun oublierFavori(id: String) {
            photosSauvees -= id
        }
        override fun photoFavori(id: String): String? = photosSauvees[id]
    }
}
