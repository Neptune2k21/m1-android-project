package com.example.m1_android_project.explorer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.model.Apercu
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.network.ResultatApi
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

data class CocktailCarteExplorer(
    val apercu: Apercu,
    val contientAlcool: Boolean,
)

data class EtatCocktailsExplorer(
    val texte: String = "",
    val peutVoirAlcool: Boolean = false,
    val types: Set<TypeCocktailExplorer> = setOf(TypeCocktailExplorer.SansAlcool),
    val resultat: UiState<List<CocktailCarteExplorer>> = UiState.Chargement,
) {
    val cocktails: List<CocktailCarteExplorer> get() = (resultat as? UiState.Contenu)?.donnees.orEmpty()
}

@HiltViewModel
class CocktailsExplorerViewModel @Inject constructor(
    private val navigation: SavedStateHandle,
    private val depot: BoissonRepository,
    profils: ProfilRepository,
) : ViewModel() {
    private val _etat = MutableStateFlow(EtatCocktailsExplorer(texte = navigation["rechercheCocktails"] ?: ""))
    val etat: StateFlow<EtatCocktailsExplorer> = _etat.asStateFlow()
    private var reponse = emptyList<CocktailCarteExplorer>()
    private var recherche: Job? = null
    private var choixManuel = false
    private var profilInitialise = false
    private var anciennementAutorise: Boolean? = null

    init {
        viewModelScope.launch {
            profils.profil.collect { nouveau ->
                val autorise = nouveau.peutVoirAlcool()
                if (!autorise) choixManuel = false
                _etat.update { courant ->
                    val types = when {
                        !autorise -> setOf(TypeCocktailExplorer.SansAlcool)
                        !choixManuel -> setOf(TypeCocktailExplorer.AvecAlcool)
                        else -> courant.types
                    }
                    courant.copy(
                        peutVoirAlcool = autorise,
                        types = types,
                        resultat = courant.resultat.filtrer(types),
                    )
                }
                val changementAcces = anciennementAutorise != null && anciennementAutorise != autorise
                if (!profilInitialise || changementAcces && etat.value.texte.isBlank()) lancerRecherche(0) else filtrer()
                profilInitialise = true
                anciennementAutorise = autorise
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
        val types = if (actif) setOf(TypeCocktailExplorer.AvecAlcool) else setOf(TypeCocktailExplorer.SansAlcool)
        choixManuel = true
        _etat.update { it.copy(types = types, resultat = UiState.Chargement) }
        lancerRecherche(0)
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
            if (etat.value.texte.isBlank()) chargerCatalogue() else rechercherParNom()
        }
    }

    private suspend fun rechercherParNom() {
        when (val resultat = depot.rechercherCocktails(etat.value.texte.trim())) {
            is ResultatApi.Echec -> _etat.update { it.copy(resultat = UiState.Erreur(resultat.erreur)) }
            is ResultatApi.Succes -> {
                reponse = resultat.valeur.map { cocktail ->
                    CocktailCarteExplorer(Apercu(cocktail.id, cocktail.nom, cocktail.photoUrl), cocktail.contientAlcool)
                }
                publierResultats()
            }
        }
    }

    private suspend fun chargerCatalogue() {
        val types = etat.value.types
        val reponses = types.map { type ->
            val avecAlcool = type == TypeCocktailExplorer.AvecAlcool
            type to depot.listerCocktails(avecAlcool)
        }
        val erreurs = reponses.mapNotNull { (_, resultat) -> (resultat as? ResultatApi.Echec)?.erreur }
        reponse = reponses.flatMap { (type, resultat) ->
            val avecAlcool = type == TypeCocktailExplorer.AvecAlcool
            (resultat as? ResultatApi.Succes)?.valeur.orEmpty().map {
                CocktailCarteExplorer(it, contientAlcool = avecAlcool)
            }
        }.distinctBy { it.apercu.id }

        val erreur = erreurs.firstOrNull()
        _etat.update { courant ->
            val resultats = reponse.filtrer(courant.types)
            val resultat = when {
                erreur == null -> UiState.Contenu(resultats)
                resultats.isNotEmpty() -> UiState.Contenu(resultats, erreur)
                else -> UiState.Erreur(erreur)
            }
            courant.copy(resultat = resultat)
        }
    }

    private fun publierResultats() {
        _etat.update { courant -> courant.copy(resultat = UiState.Contenu(reponse.filtrer(courant.types))) }
    }
}

private fun List<CocktailCarteExplorer>.filtrer(types: Set<TypeCocktailExplorer>) = filter { cocktail ->
    if (cocktail.contientAlcool) TypeCocktailExplorer.AvecAlcool in types
    else TypeCocktailExplorer.SansAlcool in types
}

private fun UiState<List<CocktailCarteExplorer>>.filtrer(types: Set<TypeCocktailExplorer>): UiState<List<CocktailCarteExplorer>> = when (this) {
    UiState.Chargement -> this
    is UiState.Erreur -> this
    is UiState.Contenu -> UiState.Contenu(donnees.filtrer(types), erreur)
}
