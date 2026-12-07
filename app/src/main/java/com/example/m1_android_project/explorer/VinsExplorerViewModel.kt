package com.example.m1_android_project.explorer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.VinRepository
import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EtatVinsExplorer(
    val texte: String = "",
    val peutVoirAlcool: Boolean = false,
    val resultat: UiState<List<Vin>> = UiState.Chargement,
) {
    val vins: List<Vin> get() = (resultat as? UiState.Contenu)?.donnees.orEmpty()
    val groupes: List<Pair<CouleurVin, List<Vin>>> get() = CouleurVin.entries.mapNotNull { couleur ->
        vins.filter { it.couleur == couleur }.takeIf(List<Vin>::isNotEmpty)?.let { couleur to it }
    }
}

@HiltViewModel
class VinsExplorerViewModel @Inject constructor(
    private val navigation: SavedStateHandle,
    private val catalogue: VinRepository,
    profils: ProfilRepository,
) : ViewModel() {
    private val _etat = MutableStateFlow(EtatVinsExplorer(texte = navigation["rechercheVins"] ?: ""))
    val etat: StateFlow<EtatVinsExplorer> = _etat.asStateFlow()
    private var tousLesVins = emptyList<Vin>()

    init {
        viewModelScope.launch {
            profils.profil.collect { nouveau ->
                val autorise = nouveau.peutVoirAlcool()
                _etat.update { courant -> courant.copy(
                    peutVoirAlcool = autorise,
                    resultat = if (autorise) UiState.Contenu(filtrer(courant.texte)) else UiState.Contenu(emptyList()),
                ) }
                if (autorise && tousLesVins.isEmpty()) charger()
            }
        }
    }

    fun chercher(texte: String) {
        navigation["rechercheVins"] = texte
        _etat.update { courant ->
            val resultat: UiState<List<Vin>> = when (courant.resultat) {
                UiState.Chargement -> UiState.Chargement
                is UiState.Erreur -> courant.resultat
                is UiState.Contenu -> UiState.Contenu(
                    if (courant.peutVoirAlcool) filtrer(texte) else emptyList(),
                )
            }
            courant.copy(texte = texte, resultat = resultat)
        }
    }

    fun reessayer() {
        if (etat.value.peutVoirAlcool) viewModelScope.launch { charger() }
    }

    private suspend fun charger() {
        _etat.update { it.copy(resultat = UiState.Chargement) }
        try {
            tousLesVins = catalogue.catalogue()
            _etat.update { courant -> courant.copy(
                resultat = if (courant.peutVoirAlcool) UiState.Contenu(filtrer(courant.texte)) else UiState.Contenu(emptyList()),
            ) }
        } catch (annulation: CancellationException) {
            throw annulation
        } catch (_: Exception) {
            _etat.update { courant -> courant.copy(
                resultat = if (courant.peutVoirAlcool) UiState.Erreur(com.example.m1_android_project.core.state.AppError.Serveur)
                else UiState.Contenu(emptyList()),
            ) }
        }
    }

    private fun filtrer(texte: String): List<Vin> = tousLesVins.filter { vin ->
        texte.isBlank() || vin.nom.contains(texte.trim(), ignoreCase = true) || vin.cepage.contains(texte.trim(), ignoreCase = true)
    }
}
