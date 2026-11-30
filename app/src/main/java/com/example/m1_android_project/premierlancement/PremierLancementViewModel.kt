package com.example.m1_android_project.premierlancement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Regime
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PremierLancementViewModel @Inject constructor(
    private val profils: ProfilRepository,
) : ViewModel() {

    private val _etat = MutableStateFlow(EtatPremierLancement())
    val etat: StateFlow<EtatPremierLancement> = _etat.asStateFlow()

    /** Un mineur passe en sans alcool, un majeur part des accords avec vin et cocktails */
    fun repondreAge(majeur: Boolean) = _etat.update {
        if (it.etape != Etape.Age) return@update it
        it.copy(
            etape = Etape.Regime,
            majorite = if (majeur) Majorite.Majeur else Majorite.Mineur,
            boissons = if (majeur) PreferenceBoissons.VinsEtCocktails else PreferenceBoissons.SansAlcool,
        )
    }

    fun choisirRegime(regime: Regime) = _etat.update { it.copy(regimes = it.regimes.avecRegimeDeBase(regime)) }

    fun basculerEviction(regime: Regime) = _etat.update { it.copy(regimes = it.regimes.basculerEviction(regime)) }

    fun basculerEquipement(equipement: Equipement) = _etat.update {
        it.copy(equipements = if (equipement in it.equipements) it.equipements - equipement else it.equipements + equipement)
    }

    fun choisirBoissons(boissons: PreferenceBoissons) = _etat.update {
        if (it.mineur) it else it.copy(boissons = boissons)
    }

    fun continuer() {
        when (_etat.value.etape) {
            Etape.Age -> Unit
            Etape.Boissons -> enregistrer()
            else -> _etat.update { it.copy(etape = Etape.entries[it.etape.ordinal + 1]) }
        }
    }

    /** Oublie les choix de l'étape et passe à la suivante */
    fun passer() {
        _etat.update {
            when (it.etape) {
                Etape.Regime -> it.copy(regimes = it.regimes - RegimesDeBase.toSet())
                Etape.Evictions -> it.copy(regimes = it.regimes - Evictions.toSet())
                Etape.Materiel -> it.copy(equipements = emptySet())
                else -> it
            }
        }
        continuer()
    }

    fun revenir() = _etat.update {
        if (!it.peutRevenir || it.enregistrement) it else it.copy(etape = Etape.entries[it.etape.ordinal - 1])
    }

    private fun enregistrer() {
        if (_etat.value.enregistrement) return
        _etat.update { it.copy(enregistrement = true) }
        viewModelScope.launch {
            profils.terminerPremierLancement(_etat.value.versProfil())
            _etat.update { it.copy(termine = true) }
        }
    }
}
