package com.example.m1_android_project.explorer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.CocktailsExplorerRepository
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TypeCocktailExplorer { AvecAlcool, SansAlcool }

data class EtatCocktailsExplorer(
    val texte: String = "",
    val peutVoirAlcool: Boolean = false,
    val types: Set<TypeCocktailExplorer> = setOf(TypeCocktailExplorer.SansAlcool),
    val resultat: UiState<List<Cocktail>> = UiState.Chargement,
) {
    val cocktails: List<Cocktail> get() = (resultat as? UiState.Contenu)?.donnees.orEmpty()
}

@HiltViewModel
class CocktailsExplorerViewModel @Inject constructor(
    private val navigation: SavedStateHandle,
    private val depot: CocktailsExplorerRepository,
    profils: ProfilRepository,
) : ViewModel() {
    private val _etat = MutableStateFlow(EtatCocktailsExplorer(texte = navigation["rechercheCocktails"] ?: ""))
    val etat: StateFlow<EtatCocktailsExplorer> = _etat.asStateFlow()
    private var reponse = emptyList<Cocktail>()
    private var recherche: Job? = null
    private var choixManuel = false

    init {
        viewModelScope.launch {
            profils.profil.collect { nouveau ->
                val autorise = nouveau.peutVoirAlcool()
                if (!autorise) choixManuel = false
                _etat.update { courant ->
                    val types = when {
                        !autorise -> setOf(TypeCocktailExplorer.SansAlcool)
                        !choixManuel -> TypeCocktailExplorer.entries.toSet()
                        else -> courant.types
                    }
                    courant.copy(
                        peutVoirAlcool = autorise,
                        types = types,
                        resultat = courant.resultat.filtrer(types),
                    )
                }
                if (recherche == null) lancerRecherche(0) else filtrer()
            }
        }
    }

    fun chercher(texte: String) {
        if (texte == etat.value.texte) return
        navigation["rechercheCocktails"] = texte
        _etat.update { it.copy(texte = texte, resultat = UiState.Chargement) }
        lancerRecherche(500)
    }

    fun type(type: TypeCocktailExplorer, actif: Boolean) {
        val courant = etat.value
        if (!courant.peutVoirAlcool || type == TypeCocktailExplorer.SansAlcool && courant.types.size == 1 && type in courant.types) return
        val types = if (actif) courant.types + type else courant.types - type
        if (types.isEmpty()) return
        choixManuel = true
        _etat.update { it.copy(types = types, resultat = courant.resultat.filtrer(types)) }
        filtrer()
    }

    fun reessayer() = lancerRecherche(0)

    private fun filtrer() {
        _etat.update { courant ->
            val contenu = courant.resultat as? UiState.Contenu ?: return@update courant
            courant.copy(resultat = UiState.Contenu(reponse.filtrer(courant.types), contenu.erreur))
        }
    }

    private fun lancerRecherche(attente: Long) {
        recherche?.cancel()
        recherche = viewModelScope.launch {
            delay(attente)
            when (val resultat = depot.rechercher(etat.value.texte.trim())) {
                is ResultatApi.Echec -> _etat.update { it.copy(resultat = UiState.Erreur(resultat.erreur)) }
                is ResultatApi.Succes -> {
                    reponse = resultat.valeur
                    _etat.update { courant -> courant.copy(resultat = UiState.Contenu(reponse.filtrer(courant.types))) }
                }
            }
        }
    }
}

private fun List<Cocktail>.filtrer(types: Set<TypeCocktailExplorer>) = filter { cocktail ->
    if (cocktail.contientAlcool) TypeCocktailExplorer.AvecAlcool in types
    else TypeCocktailExplorer.SansAlcool in types
}

private fun UiState<List<Cocktail>>.filtrer(types: Set<TypeCocktailExplorer>): UiState<List<Cocktail>> = when (this) {
    UiState.Chargement -> this
    is UiState.Erreur -> this
    is UiState.Contenu -> UiState.Contenu(donnees.filtrer(types), erreur)
}
