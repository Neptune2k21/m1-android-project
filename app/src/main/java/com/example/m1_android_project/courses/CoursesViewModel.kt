package com.example.m1_android_project.courses

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.CoursesRepository
import com.example.m1_android_project.core.data.MenuRepository
import com.example.m1_android_project.core.model.LigneCourses
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Rayon
import com.example.m1_android_project.core.model.ReglesRayons
import com.example.m1_android_project.core.model.lignes
import com.example.m1_android_project.core.model.rayonDe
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Un rayon et ses lignes dans l'ordre d'ajout */
data class RayonCourses(val rayon: Rayon, val lignes: List<LigneCourses>) {
    val pris: Int get() = lignes.count { it.coche }
}

/** Une puce ->un plat seul ou les plats d'un menu */
sealed interface GroupeCourses {
    /** recetteId d'un plat, menu:12 pour un menu */
    val cle: String
    val plats: List<PlatCourses>

    /** Le compteur part des personnes du premier plat */
    val portions: Int get() = plats.first().portions

    data class Plat(val plat: PlatCourses) : GroupeCourses {
        override val cle: String get() = plat.recetteId
        override val plats: List<PlatCourses> get() = listOf(plat)
    }

    /** menu null ->la puce dit seulement Menu */
    data class DuMenu(val menuId: Long, val menu: Menu?, override val plats: List<PlatCourses>) : GroupeCourses {
        override val cle: String get() = "${Menu.SOURCE}:$menuId"
    }
}

/** Un menu prend la place de son premier plat dans l'ordre d'ajout */
fun grouper(plats: List<PlatCourses>, menus: Map<Long, Menu>): List<GroupeCourses> {
    val groupes = mutableListOf<GroupeCourses>()
    plats.forEach { plat ->
        val menuId = plat.menuId
        val index = groupes.indexOfFirst { it is GroupeCourses.DuMenu && it.menuId == menuId }
        when {
            menuId == null -> groupes += GroupeCourses.Plat(plat)
            index < 0 -> groupes += GroupeCourses.DuMenu(menuId, menus[menuId], listOf(plat))
            else -> groupes[index] = (groupes[index] as GroupeCourses.DuMenu).let { it.copy(plats = it.plats + plat) }
        }
    }
    return groupes
}

/** La liste telle qu'on la parcourt en magasin, tous les plats ou une seule puce */
data class ListeCourses(
    val plats: List<PlatCourses>,
    /** Null : tous les plats additionnés */
    val selection: GroupeCourses?,
    val rayons: List<RayonCourses>,
    val groupes: List<GroupeCourses> = plats.map { GroupeCourses.Plat(it) },
) {
    val lignes: List<LigneCourses> get() = rayons.flatMap { it.lignes }
    val aAcheter: Int get() = lignes.count { !it.coche }
    val coches: Int get() = lignes.size - aAcheter
}

/** Ce qu'« Annuler » peut remettre */
sealed interface Retrait {
    val plats: List<PlatCourses>

    data class Articles(val nombre: Int, override val plats: List<PlatCourses>) : Retrait
    data class Plat(val nom: String, override val plats: List<PlatCourses>) : Retrait
    data class DuMenu(val menu: Menu?, override val plats: List<PlatCourses>) : Retrait
}

fun List<LigneCourses>.parRayon(regles: ReglesRayons): List<RayonCourses> =
    groupBy { regles.rayonDe(it.nom) }.entries
        .sortedBy { it.key.ordinal }
        .map { (rayon, lignes) -> RayonCourses(rayon, lignes) }

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CoursesViewModel @Inject constructor(
    private val courses: CoursesRepository,
    regles: ReglesRayons,
    private val navigation: SavedStateHandle,
    menus: MenuRepository,
) : ViewModel() {

    private val choix = navigation.getStateFlow<String?>(CLE_PLAT, null)

    // Plats et menus arrivent ensemble ->pas de puce sans nom
    private val platsEtMenus: Flow<Pair<List<PlatCourses>, Map<Long, Menu>>> = courses.plats.flatMapLatest { plats ->
        val ids = plats.mapNotNull { it.menuId }.distinct()
        if (ids.isEmpty()) flowOf(plats to emptyMap()) else menus.observerParIds(ids).map { lus -> plats to lus.associateBy { it.id } }
    }

    val etat: StateFlow<UiState<ListeCourses>> = combine(platsEtMenus, choix) { (plats, menus), cle ->
        val groupes = grouper(plats, menus)
        // Un plat ou un menu retiré rend la main à « Tout »
        val selection = groupes.firstOrNull { it.cle == cle }
        val lignes = (selection?.plats ?: plats).lignes()
        UiState.Contenu(ListeCourses(plats, selection, lignes.parRayon(regles), groupes))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Chargement)

    private val _retrait = MutableStateFlow<Retrait?>(null)

    /** Null une fois le délai passé */
    val retrait: StateFlow<Retrait?> = _retrait.asStateFlow()
    private var oubli: Job? = null

    /** cle d'un GroupeCourses, null pour tous les plats */
    fun choisir(cle: String?) {
        navigation[CLE_PLAT] = cle
    }

    fun cocher(ligne: LigneCourses, coche: Boolean) {
        viewModelScope.launch { courses.cocher(ligne.ids, coche) }
    }

    /** Un menu change tous ses plats d'un coup */
    fun changerPortions(portions: Int) {
        val groupe = selection() ?: return
        val nombre = portions.coerceIn(PORTIONS_MIN, PORTIONS_MAX)
        viewModelScope.launch { groupe.plats.forEach { courses.changerPortions(it.recetteId, nombre) } }
    }

    /** Les lignes cochées de ce qui est affiché */
    fun retirerCoches() {
        val cochees = (etat.value as? UiState.Contenu)?.donnees?.lignes?.filter { it.coche }.orEmpty()
        if (cochees.isEmpty()) return
        viewModelScope.launch {
            val retires = courses.retirerArticles(cochees.flatMap { it.ids })
            proposerAnnulation(Retrait.Articles(cochees.size, retires))
        }
    }

    /** Le plat choisi, ou tous ceux du menu choisi */
    fun retirerPlat() {
        val groupe = selection() ?: return
        viewModelScope.launch {
            val retires = groupe.plats.flatMap { courses.retirerPlat(it.recetteId) }
            proposerAnnulation(
                when (groupe) {
                    is GroupeCourses.Plat -> Retrait.Plat(groupe.plat.nom, retires)
                    is GroupeCourses.DuMenu -> Retrait.DuMenu(groupe.menu, retires)
                },
            )
        }
    }

    fun annulerRetrait() {
        oubli?.cancel()
        val retrait = _retrait.getAndUpdate { null } ?: return
        viewModelScope.launch { courses.remettre(retrait.plats) }
    }

    private fun selection(): GroupeCourses? = (etat.value as? UiState.Contenu)?.donnees?.selection

    // Un nouveau retrait remplace le précédent, qui devient définitif
    private fun proposerAnnulation(retrait: Retrait) {
        if (retrait.plats.isEmpty()) return
        _retrait.value = retrait
        oubli?.cancel()
        oubli = viewModelScope.launch {
            delay(DELAI_ANNULATION)
            _retrait.value = null
        }
    }

    companion object {
        const val DELAI_ANNULATION = 6_000L
        private const val CLE_PLAT = "plat"
        private const val PORTIONS_MIN = 1
        private const val PORTIONS_MAX = 12
    }
}
