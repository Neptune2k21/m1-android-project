package com.example.m1_android_project.recette

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Recette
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
) {
    val ingredients: List<Ingredient> = recette.ingredients.map {
        it.copy(quantite = it.quantite.mettreAEchelle(recette.portionsBase, portions))
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FicheRecetteViewModel @Inject constructor(
    etatNavigation: SavedStateHandle,
    recettes: RecetteRepository,
) : ViewModel() {

    /** Argument de Routes.Fiche */
    val id: String = checkNotNull(etatNavigation["id"])

    private val essais = MutableStateFlow(0)
    private val portions = MutableStateFlow<Int?>(null)
    private val coches = MutableStateFlow(emptySet<Int>())

    val etat: StateFlow<UiState<FicheRecette>> =
        combine(essais.flatMapLatest { recettes.observerRecette(id) }, portions, coches) { recette, choix, cochees ->
            recette.map { FicheRecette(it, choix ?: it.portionsBase, cochees) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Chargement)

    // Relance le cache puis le réseau
    fun reessayer() = essais.update { it + 1 }

    fun changerPortions(nombre: Int) {
        portions.value = nombre.coerceAtLeast(1)
    }

    fun cocherIngredient(index: Int, coche: Boolean) = coches.update { if (coche) it + index else it - index }
}
