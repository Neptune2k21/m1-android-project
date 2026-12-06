package com.example.m1_android_project.cuisine

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.*
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.state.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class DepartMinuteur(val etape: Int, val secondes: Int)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CuisineViewModel @Inject constructor(
    private val navigation: SavedStateHandle,
    recettes: RecetteRepository,
    boissons: BoissonRepository,
    profils: ProfilRepository,
    horloge: HorlogeCuisine,
) : ViewModel() {
    private val id: String = navigation["id"] ?: ""
    private val portions: Int = navigation.get<Int>("portions")?.coerceAtLeast(1) ?: 1
    private val essais = MutableStateFlow(0)
    private var session: Preparation? = null
    private val moteur = Minuteur(horloge::maintenant)
    private var ticker: Job? = null
    private val _etat = MutableStateFlow<UiState<Preparation>>(UiState.Chargement)
    val etat = _etat.asStateFlow()
    val index: StateFlow<Int> = navigation.getStateFlow("etape", 0)
    private val _masque = MutableStateFlow(false)
    val masque = _masque.asStateFlow()
    private val _minuteur = MutableStateFlow<EtatMinuteur?>(null)
    val minuteur = _minuteur.asStateFlow()
    private val _remplacement = MutableStateFlow<DepartMinuteur?>(null)
    val remplacement = _remplacement.asStateFlow()

    init {
        viewModelScope.launch {
            val source: Flow<UiState<Preparation>> = essais.flatMapLatest {
                when {
                    id.matches(Regex("mealdb:[0-9]+")) -> recettes.observerRecette(id).map { etat ->
                        etat.map { it.preparer(navigation.get<Int>("portions")?.coerceAtLeast(1) ?: it.portionsBase) }
                    }
                    id.matches(Regex("cocktaildb:[0-9]+")) -> boissons.observerCocktail(id).map { etat ->
                        etat.map { it.preparer(portions) }
                    }
                    else -> flowOf(UiState.Erreur(AppError.Introuvable))
                }
            }
            combine(source, profils.profil) { resultat, profil -> resultat to profil }.collect { (resultat, profil) ->
                val preparation = (resultat as? UiState.Contenu)?.donnees
                val interdit = (preparation ?: session)?.contientAlcool == true && !profil.peutVoirAlcool()
                _masque.value = interdit
                if (interdit) {
                    quitter()
                    session = null
                    _etat.value = UiState.Erreur(AppError.Introuvable)
                } else if (resultat is UiState.Contenu) {
                    val stable = session ?: resultat.donnees.also { session = it }
                    navigation["etape"] = index.value.coerceIn(0, (stable.etapes.size - 1).coerceAtLeast(0))
                    _etat.value = UiState.Contenu(stable, resultat.erreur)
                } else if (session == null) _etat.value = resultat
            }
        }
    }

    fun reessayer() { essais.update { it + 1 } }
    fun suivant() {
        val dernier = (session?.etapes?.size ?: 0) - 1
        if (!masque.value && index.value < dernier) navigation["etape"] = index.value + 1
    }
    fun precedent() { if (index.value > 0) navigation["etape"] = index.value - 1 }

    fun demarrer(duree: Int) {
        if (masque.value) return
        val choix = session?.etapes?.getOrNull(index.value)?.durees?.getOrNull(duree) ?: return
        // Une nuit n'est pas une durée exacte fournie par la source.
        if (choix.nuit || choix.secondes.last <= 0) return
        val depart = DepartMinuteur(index.value, choix.secondes.last)
        if ((_minuteur.value?.restantes ?: 0) > 0) _remplacement.value = depart
        else lancer(depart)
    }
    fun confirmerRemplacement() { _remplacement.value?.let(::lancer); _remplacement.value = null }
    fun annulerRemplacement() { _remplacement.value = null }
    fun pauseOuReprise() {
        moteur.pauseOuReprise()
        actualiser()
        suivreMinuteur()
    }
    fun actualiser() { _minuteur.value = moteur.etat() }
    fun quitter() = arreterMinuteur()

    /** Annule uniquement le compteur, en conservant l'étape et les quantités. */
    fun arreterMinuteur() {
        ticker?.cancel()
        ticker = null
        moteur.annuler()
        _minuteur.value = null
        _remplacement.value = null
    }

    private fun lancer(depart: DepartMinuteur) {
        ticker?.cancel()
        moteur.demarrer(depart.etape, depart.secondes)
        actualiser()
        suivreMinuteur()
    }

    private fun suivreMinuteur() {
        ticker?.cancel()
        if (_minuteur.value?.enCours != true) return
        ticker = viewModelScope.launch {
            while (isActive && _minuteur.value?.enCours == true) {
                delay(250)
                actualiser()
            }
        }
    }
}
