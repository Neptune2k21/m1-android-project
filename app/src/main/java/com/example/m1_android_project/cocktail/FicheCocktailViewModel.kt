package com.example.m1_android_project.cocktail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.model.mettreAEchelle
import com.example.m1_android_project.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

/** Le contenu masqué ne transporte ni nom, ni photo, ni ingrédients alcoolisés vers l'UI. */
sealed interface FicheCocktail {
    data class Visible(val cocktail: Cocktail, val verres: Int = 1) : FicheCocktail {
        val ingredients get() = cocktail.ingredients.map {
            it.copy(quantite = it.quantite.mettreAEchelle(1, verres))
        }
    }
    data object Masque : FicheCocktail
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FicheCocktailViewModel @Inject constructor(
    private val navigation: SavedStateHandle,
    boissons: BoissonRepository,
    profils: ProfilRepository,
) : ViewModel() {
    val id: String = checkNotNull(navigation["id"])
    private val essais = MutableStateFlow(0)
    private val verres = navigation.getStateFlow("verres", 1)

    val etat: StateFlow<UiState<FicheCocktail>> = combine(
        essais.flatMapLatest { boissons.observerCocktail(id) },
        profils.profil,
        verres,
    ) { resultat, profil, nombre ->
        when (resultat) {
            UiState.Chargement -> UiState.Chargement
            is UiState.Erreur -> resultat
            is UiState.Contenu -> {
                val cocktail = resultat.donnees
                if (cocktail.contientAlcool && !profil.peutVoirAlcool()) {
                    UiState.Contenu(FicheCocktail.Masque)
                } else {
                    UiState.Contenu(FicheCocktail.Visible(cocktail, nombre), resultat.erreur)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Chargement)

    fun changerVerres(nombre: Int) { navigation["verres"] = nombre.coerceIn(1, 12) }
    fun reessayer() = essais.update { it + 1 }
}
