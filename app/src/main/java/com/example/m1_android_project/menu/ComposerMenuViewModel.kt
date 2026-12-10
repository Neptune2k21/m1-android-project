package com.example.m1_android_project.menu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.CoursesRepository
import com.example.m1_android_project.core.data.FavorisRepository
import com.example.m1_android_project.core.data.MenuRepository
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.TypeFavori
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MenuCompose(
    val menu: Menu,
    val favori: Boolean = false,
    val details: DetailsMenu = DetailsMenu(),
    /** Places dont la fiche se charge */
    val enCours: Set<PlaceMenu> = emptySet(),
) {
    val vide: Boolean get() = menu.elements.isEmpty()
}

sealed interface AvisMenu {
    data class Envoye(val elements: Int, val convives: Int, val misAJour: Boolean) : AvisMenu

    /** Fiche illisible ->hors ligne le plus souvent */
    data class Indisponible(val cause: AppError) : AvisMenu
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ComposerMenuViewModel @Inject constructor(
    private val navigation: SavedStateHandle,
    private val menus: MenuRepository,
    private val favoris: FavorisRepository,
    private val courses: CoursesRepository,
    private val fiches: FichesMenu,
    profils: ProfilRepository,
) : ViewModel() {

    /** Argument de Routes.ComposerMenu, puis l'id du brouillon ouvert */
    private val id = MutableStateFlow<Long?>(navigation[CLE_ID])
    private val profil = profils.profil.distinctUntilChanged()
    private val enCours = MutableStateFlow(emptySet<PlaceMenu>())

    val etat: StateFlow<UiState<MenuCompose>> = id.filterNotNull().flatMapLatest { id ->
        val menu = menus.observer(id)
        combine(menu, favoris.observer(TypeFavori.Menu), details(menu), enCours) { lu, favoris, details, enCours ->
            if (lu == null) {
                UiState.Erreur(AppError.Introuvable)
            } else {
                UiState.Contenu(MenuCompose(lu, favoris.any { it.id == lu.idFavori }, details, enCours))
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Chargement)

    private val _avis = MutableStateFlow<AvisMenu?>(null)

    /** Null une fois le délai passé */
    val avis: StateFlow<AvisMenu?> = _avis.asStateFlow()
    private var oubli: Job? = null

    init {
        viewModelScope.launch {
            val ouvert = id.value ?: menus.brouillon().also { navigation[CLE_ID] = it }
            id.value = ouvert
            // Une seule fois, pas à chaque retour sur l'écran
            if (navigation.get<Boolean>(CLE_REMPLI) != true) {
                navigation[CLE_REMPLI] = true
                remplir(ouvert)
            }
        }
    }

    fun changer(occasion: String?, convives: Int) = avecMenu { menus.changer(it, occasion, convives) }

    /** idFiche ->mealdb, cocktaildb ou vin */
    fun choisir(place: PlaceMenu, idFiche: String) = avecMenu { poser(it, place, idFiche) }

    fun retirer(place: PlaceMenu) = avecMenu { menus.placer(it, place, null) }

    /** En favori, le menu n'est plus le brouillon */
    fun basculerFavori() {
        val compose = contenu() ?: return
        viewModelScope.launch {
            favoris.basculer(TypeFavori.Menu, compose.menu.idFavori)
            if (!compose.favori) menus.garder(compose.menu.id)
        }
    }

    /** Tout ou rien si une fiche manque */
    fun envoyerAuxCourses() {
        val menu = contenu()?.menu ?: return
        if (menu.elements.isEmpty()) return
        viewModelScope.launch {
            val plats = PlaceMenu.entries.mapNotNull { menu.elements[it] }.map { fiches.pourCourses(it) }
            if (plats.any { it == null }) return@launch prevenir(AvisMenu.Indisponible(AppError.HorsLigne))
            val dejaLa = courses.plats.first().any { it.menuId == menu.id }
            courses.envoyerMenu(menu.id, plats.filterNotNull(), menu.convives)
            menus.garder(menu.id)
            prevenir(AvisMenu.Envoye(plats.size, menu.convives, dejaLa))
        }
    }

    // Sans boisson de la table, on en propose une
    private suspend fun remplir(id: Long) {
        val boisson = navigation.get<String>(CLE_BOISSON)
        navigation.get<String>(CLE_PLAT)?.let { poser(id, PlaceMenu.Plat, it, proposer = boisson == null) }
        navigation.get<String>(CLE_DESSERT)?.let { poser(id, PlaceMenu.Dessert, it) }
        boisson?.let { poser(id, PlaceMenu.Boisson, it, parAccord = true) }
    }

    private suspend fun poser(id: Long, place: PlaceMenu, idFiche: String, parAccord: Boolean = false, proposer: Boolean = true) {
        enCours.update { it + place }
        try {
            when (val element = fiches.element(idFiche, parAccord)) {
                is UiState.Contenu -> {
                    menus.placer(id, place, element.donnees)
                    if (proposer && place == PlaceMenu.Plat) proposerBoisson(id, idFiche)
                }
                is UiState.Erreur -> prevenir(AvisMenu.Indisponible(element.cause))
                UiState.Chargement -> Unit
            }
        } finally {
            enCours.update { it - place }
        }
    }

    // Une boisson choisie à la main ne bouge pas quand le plat change
    private suspend fun proposerBoisson(id: Long, idPlat: String) {
        val actuelle = menus.observer(id).first()?.elements?.get(PlaceMenu.Boisson)
        if (actuelle != null && !actuelle.parAccord) return
        val plat = (fiches.recette(idPlat) as? UiState.Contenu)?.donnees ?: return
        enCours.update { it + PlaceMenu.Boisson }
        try {
            menus.placer(id, PlaceMenu.Boisson, fiches.boissonPour(plat, profil.first()))
        } finally {
            enCours.update { it - PlaceMenu.Boisson }
        }
    }

    private fun details(menu: Flow<Menu?>): Flow<DetailsMenu> =
        combine(menu.map { it?.elements.orEmpty() }.distinctUntilChanged(), profil) { elements, profil -> elements to profil }
            .mapLatest { (elements, profil) -> fiches.details(elements, profil) }
            .onStart { emit(DetailsMenu()) }

    // Le choix d'Explorer peut arriver avant le brouillon
    private fun avecMenu(action: suspend (Long) -> Unit) {
        viewModelScope.launch { action(id.filterNotNull().first()) }
    }

    private fun contenu(): MenuCompose? = (etat.value as? UiState.Contenu)?.donnees

    // Un nouvel avis relance le délai du bandeau
    private fun prevenir(avis: AvisMenu) {
        _avis.value = avis
        oubli?.cancel()
        oubli = viewModelScope.launch {
            delay(DELAI_BANDEAU)
            _avis.value = null
        }
    }

    companion object {
        const val DELAI_BANDEAU = 6_000L
        private const val CLE_ID = "id"
        private const val CLE_PLAT = "plat"
        private const val CLE_DESSERT = "dessert"
        private const val CLE_BOISSON = "boisson"
        private const val CLE_REMPLI = "rempli"
    }
}
