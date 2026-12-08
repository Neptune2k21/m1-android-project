package com.example.m1_android_project.recette

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.CoursesRepository
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.model.Compatibilite
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Quantite
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.ReglesRegimes
import com.example.m1_android_project.core.model.Temps
import com.example.m1_android_project.core.model.evaluer
import com.example.m1_android_project.core.model.lireMateriel
import com.example.m1_android_project.core.model.lireTemps
import com.example.m1_android_project.core.model.mettreAEchelle
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.state.map
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Ce que montre la fiche ->les quantités suivent le nombre de personnes */
data class FicheRecette(
    val recette: Recette,
    val portions: Int = recette.portionsBase,
    /** Index des ingrédients qu'on a déjà */
    val coches: Set<Int> = emptySet(),
    val profil: Profil = Profil(),
    /** null tant que le profil n'a pas de régime */
    val compatibilite: Compatibilite? = null,
) {
    val ingredients: List<Ingredient> = recette.ingredients.map {
        it.copy(quantite = it.quantite.mettreAEchelle(recette.portionsBase, portions))
    }
    val temps: Temps = lireTemps(recette.etapes)
    val materiel: Set<Equipement> = lireMateriel(recette.etapes)

    /** Rien de coché au premier lancement : rien ne manque */
    val manquant: Set<Equipement> = if (profil.equipements.isEmpty()) emptySet() else materiel - profil.equipements

    /** Ce qui part dans les courses : quantités de la recette, sans les cochés, « au goût » sans quantité */
    val aAcheter: List<Ingredient> = recette.ingredients
        .filterIndexed { index, _ -> index !in coches }
        .map { if (it.quantite.estAuGout()) it.copy(quantite = Quantite.NonRenseignee) else it }
}

/** Ce que le bandeau confirme après l'ajout */
data class AjoutCourses(val ingredients: Int, val portions: Int, val misAJour: Boolean)

private fun Quantite.estAuGout() = this is Quantite.Libre && texte.trim().lowercase(Locale.ROOT) == "to taste"

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FicheRecetteViewModel @Inject constructor(
    etatNavigation: SavedStateHandle,
    recettes: RecetteRepository,
    profils: ProfilRepository,
    private val courses: CoursesRepository,
    private val regles: ReglesRegimes,
) : ViewModel() {

    /** Argument de Routes.Fiche */
    val id: String = checkNotNull(etatNavigation["id"])

    private val essais = MutableStateFlow(0)
    private val portions = MutableStateFlow<Int?>(null)
    private val coches = MutableStateFlow(emptySet<Int>())

    val etat: StateFlow<UiState<FicheRecette>> =
        combine(essais.flatMapLatest { recettes.observerRecette(id) }, profils.profil, portions, coches) { recette, profil, choix, cochees ->
            recette.map { FicheRecette(it, choix ?: it.portionsBase, cochees, profil, compatibilite(it, profil)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Chargement)

    // Relance le cache puis le réseau
    fun reessayer() = essais.update { it + 1 }

    fun changerPortions(nombre: Int) {
        portions.value = nombre.coerceAtLeast(1)
    }

    fun cocherIngredient(index: Int, coche: Boolean) = coches.update { if (coche) it + index else it - index }

    private val _ajout = MutableStateFlow<AjoutCourses?>(null)

    /** Null une fois le délai passé */
    val ajout: StateFlow<AjoutCourses?> = _ajout.asStateFlow()
    private var oubli: Job? = null

    /** Rajouté, le plat remplace celui déjà dans les courses */
    fun ajouterAuxCourses() {
        val fiche = (etat.value as? UiState.Contenu)?.donnees ?: return
        if (fiche.aAcheter.isEmpty()) return
        viewModelScope.launch {
            val dejaLa = courses.plats.first().any { it.recetteId == fiche.recette.id }
            courses.ajouterPlat(fiche.recette, fiche.portions, fiche.aAcheter)
            confirmer(AjoutCourses(fiche.aAcheter.size, fiche.portions, dejaLa))
        }
    }

    // Un nouvel ajout relance le délai du bandeau
    private fun confirmer(ajout: AjoutCourses) {
        _ajout.value = ajout
        oubli?.cancel()
        oubli = viewModelScope.launch {
            delay(DELAI_BANDEAU)
            _ajout.value = null
        }
    }

    private fun compatibilite(recette: Recette, profil: Profil): Compatibilite? =
        if (profil.regimes.all { it == Regime.DeTout }) null else regles.evaluer(recette, profil)

    companion object {
        const val DELAI_BANDEAU = 6_000L
    }
}
