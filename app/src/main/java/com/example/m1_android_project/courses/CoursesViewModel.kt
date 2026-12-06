package com.example.m1_android_project.courses

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.CoursesRepository
import com.example.m1_android_project.core.model.LigneCourses
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Rayon
import com.example.m1_android_project.core.model.ReglesRayons
import com.example.m1_android_project.core.model.lignes
import com.example.m1_android_project.core.model.rayonDe
import com.example.m1_android_project.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Un rayon et ses lignes dans l'ordre d'ajout */
data class RayonCourses(val rayon: Rayon, val lignes: List<LigneCourses>) {
    val pris: Int get() = lignes.count { it.coche }
}

/** La liste telle qu'on la parcourt en magasin, tous les plats ou un seul */
data class ListeCourses(
    val plats: List<PlatCourses>,
    /** Null : tous les plats additionnés */
    val selection: PlatCourses?,
    val rayons: List<RayonCourses>,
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
}

fun List<LigneCourses>.parRayon(regles: ReglesRayons): List<RayonCourses> =
    groupBy { regles.rayonDe(it.nom) }.entries
        .sortedBy { it.key.ordinal }
        .map { (rayon, lignes) -> RayonCourses(rayon, lignes) }

@HiltViewModel
class CoursesViewModel @Inject constructor(
    private val courses: CoursesRepository,
    regles: ReglesRayons,
    private val navigation: SavedStateHandle,
) : ViewModel() {

    private val choix = navigation.getStateFlow<String?>(CLE_PLAT, null)

    val etat: StateFlow<UiState<ListeCourses>> = combine(courses.plats, choix) { plats, id ->
        // Un plat retiré rend la main à « Tout »
        val selection = plats.firstOrNull { it.recetteId == id }
        val lignes = (if (selection != null) listOf(selection) else plats).lignes()
        UiState.Contenu(ListeCourses(plats, selection, lignes.parRayon(regles)))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Chargement)

    private val _retrait = MutableStateFlow<Retrait?>(null)

    /** Null une fois le délai passé */
    val retrait: StateFlow<Retrait?> = _retrait.asStateFlow()
    private var oubli: Job? = null

    /** Null pour tous les plats */
    fun choisir(recetteId: String?) {
        navigation[CLE_PLAT] = recetteId
    }

    fun cocher(ligne: LigneCourses, coche: Boolean) {
        viewModelScope.launch { courses.cocher(ligne.ids, coche) }
    }

    fun changerPortions(portions: Int) {
        val plat = selection() ?: return
        viewModelScope.launch { courses.changerPortions(plat.recetteId, portions.coerceIn(PORTIONS_MIN, PORTIONS_MAX)) }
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

    fun retirerPlat() {
        val plat = selection() ?: return
        viewModelScope.launch { proposerAnnulation(Retrait.Plat(plat.nom, courses.retirerPlat(plat.recetteId))) }
    }

    fun annulerRetrait() {
        oubli?.cancel()
        val retrait = _retrait.getAndUpdate { null } ?: return
        viewModelScope.launch { courses.remettre(retrait.plats) }
    }

    private fun selection(): PlatCourses? = (etat.value as? UiState.Contenu)?.donnees?.selection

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
