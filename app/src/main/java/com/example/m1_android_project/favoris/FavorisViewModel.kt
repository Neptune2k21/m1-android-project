package com.example.m1_android_project.favoris

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.FavorisRepository
import com.example.m1_android_project.core.data.MenuRepository
import com.example.m1_android_project.core.data.PhotosHorsLigne
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.data.TypeFavori
import com.example.m1_android_project.core.data.VinRepository
import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.menuIdDe
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@HiltViewModel
class FavorisViewModel @Inject constructor(
    private val favoris: FavorisRepository,
    private val recettes: RecetteRepository,
    private val boissons: BoissonRepository,
    private val vins: VinRepository,
    private val profils: ProfilRepository,
    private val photos: PhotosHorsLigne,
    private val menus: MenuRepository,
) : ViewModel() {
    private val verrou = Mutex()

    val idsPlats: StateFlow<Set<String>> = favoris.observer(TypeFavori.Plat)
        .map { elements -> elements.mapTo(mutableSetOf()) { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val idsBoissons: StateFlow<Set<String>> = favoris.observer(TypeFavori.Boisson)
        .map { elements -> elements.mapTo(mutableSetOf()) { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    @OptIn(ExperimentalCoroutinesApi::class)
    val favorisPlats: StateFlow<List<Recette>> = favoris.observer(TypeFavori.Plat)
        .flatMapLatest { elements ->
            if (elements.isEmpty()) flowOf(emptyList())
            else recettes.observerEnCache(elements.map { it.id }).map { plats ->
                plats.ordonnerSelon(elements.map { it.id }, Recette::id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val favorisBoissons: StateFlow<List<Boisson>> = favoris.observer(TypeFavori.Boisson)
        .flatMapLatest { elements ->
            val idsCocktails = elements.map { it.id }.filter { it.startsWith(PREFIXE_COCKTAIL) }
            val idsVins = elements.map { it.id }.filter { it.startsWith(PREFIXE_VIN) }
            combine(
                boissons.observerEnCache(idsCocktails),
                flow { emit(vins.catalogue().filter { it.id in idsVins }) },
                profils.profil,
            ) { cocktails, catalogueVins, profil ->
                buildList {
                    addAll(cocktails.filter { it.contientAlcool.not() || profil.peutVoirAlcool() })
                    if (profil.peutVoirAlcool()) addAll(catalogueVins)
                }.ordonnerSelon(elements.map { it.id }, Boisson::id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Dans l'ordre où ils ont reçu leur cœur */
    @OptIn(ExperimentalCoroutinesApi::class)
    val favorisMenus: StateFlow<List<Menu>> = favoris.observer(TypeFavori.Menu)
        .flatMapLatest { elements ->
            val ids = elements.mapNotNull { menuIdDe(it.id) }
            if (ids.isEmpty()) flowOf(emptyList()) else menus.observerParIds(ids)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun basculer(type: TypeFavori, id: String) {
        viewModelScope.launch {
            verrou.withLock {
                val existant = favoris.observer(type).first().any { it.id == id }
                if (!existant && !chargerFicheComplete(type, id)) return@withLock
                favoris.basculer(type, id)
                if (existant) photos.oublierFavori(id)
            }
        }
    }

    private suspend fun chargerFicheComplete(type: TypeFavori, id: String): Boolean {
        val photoUrl = when {
            type == TypeFavori.Plat -> {
                val etat = recettes.observerRecette(id).first { it !is UiState.Chargement }
                (etat as? UiState.Contenu)?.donnees?.photoUrl ?: if (etat is UiState.Contenu) null else return false
            }
            type == TypeFavori.Boisson && id.startsWith(PREFIXE_COCKTAIL) -> {
                val etat = boissons.observerCocktail(id).first { it !is UiState.Chargement }
                (etat as? UiState.Contenu)?.donnees?.photoUrl ?: if (etat is UiState.Contenu) null else return false
            }
            type == TypeFavori.Boisson && id.startsWith(PREFIXE_VIN) -> {
                val vin = vins.vin(id) ?: return false
                vin.photoUrl
            }
            // Un menu est déjà en base, rien à télécharger
            type == TypeFavori.Menu -> return true
            else -> return false
        }
        return photos.garderFavori(id, photoUrl)
    }

    fun photoLocale(id: String): String? = photos.photoFavori(id)

    private companion object {
        const val PREFIXE_COCKTAIL = "cocktaildb:"
        const val PREFIXE_VIN = "vin:"
    }
}

private fun <T> List<T>.ordonnerSelon(ids: List<String>, id: (T) -> String): List<T> {
    val indexParId = ids.withIndex().associate { it.value to it.index }
    return sortedBy { indexParId[id(it)] ?: Int.MAX_VALUE }
}
