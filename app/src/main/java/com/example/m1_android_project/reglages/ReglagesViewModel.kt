package com.example.m1_android_project.reglages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.preferences.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class EtatReglages(val preferences: PreferencesUtilisateur? = null, val erreur: Boolean = false)

@HiltViewModel
class ReglagesViewModel @Inject constructor(private val stockage: com.example.m1_android_project.core.data.PreferencesRepository) : ViewModel() {
    private val _etat = MutableStateFlow(EtatReglages())
    val etat = _etat.asStateFlow()

    private var lecture: kotlinx.coroutines.Job? = null

    init { relire() }

    fun relire() {
        lecture?.cancel()
        lecture = viewModelScope.launch {
            stockage.preferences.catch { erreur ->
                if (erreur !is java.io.IOException) throw erreur
                _etat.update { it.copy(erreur = true) }
            }.collect { preferences -> _etat.update { it.copy(preferences = preferences, erreur = false) } }
        }
    }

    fun choisirRegime(regime: Regime) = enregistrer {
        if (regime in RegimesDeBase) stockage.transformerProfil { it.copy(regimes = it.regimes.avecRegimeDeBase(regime)) }
    }

    fun basculerEviction(regime: Regime) = enregistrer {
        if (regime in Evictions) stockage.transformerProfil { it.copy(regimes = it.regimes.basculerEviction(regime).normaliser()) }
    }

    fun basculerEquipement(equipement: Equipement) = enregistrer {
        stockage.transformerProfil { profil ->
            val choix = profil.equipements
            profil.copy(equipements = if (equipement in choix) choix - equipement else choix + equipement)
        }
    }

    fun choisirAlcool(avec: Boolean) = enregistrer {
        stockage.transformerProfil {
            it.copy(preferenceBoissons = if (avec && it.majorite == Majorite.Majeur)
                PreferenceBoissons.VinsEtCocktails else PreferenceBoissons.SansAlcool)
        }
    }

    fun choisirTheme(theme: Theme) = enregistrer { stockage.modifierTheme(theme) }
    fun choisirHaptique(active: Boolean) = enregistrer { stockage.modifierHaptique(active) }

    private fun enregistrer(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
                _etat.update { it.copy(erreur = false) }
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (_: java.io.IOException) {
                _etat.update { it.copy(erreur = true) }
            }
        }
    }
}
