package com.example.m1_android_project.recette

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.model.Compatibilite
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Profil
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
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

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
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FicheRecetteViewModel @Inject constructor(
    etatNavigation: SavedStateHandle,
    recettes: RecetteRepository,
    profils: ProfilRepository,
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

    private fun compatibilite(recette: Recette, profil: Profil): Compatibilite? =
        if (profil.regimes.all { it == Regime.DeTout }) null else regles.evaluer(recette, profil)
}
