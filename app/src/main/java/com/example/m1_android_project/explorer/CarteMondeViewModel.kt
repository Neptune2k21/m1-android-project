package com.example.m1_android_project.explorer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.PaysCarte
import com.example.m1_android_project.core.data.RegionsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EtatCarteMonde {
    data object Chargement : EtatCarteMonde
    data class Contenu(val pays: List<PaysCarte>) : EtatCarteMonde
    data object Erreur : EtatCarteMonde
}

@HiltViewModel
class CarteMondeViewModel @Inject constructor(
    private val regions: RegionsRepository,
) : ViewModel() {
    private val _etat = MutableStateFlow<EtatCarteMonde>(EtatCarteMonde.Chargement)
    val etat = _etat.asStateFlow()

    init { charger() }

    fun charger() {
        viewModelScope.launch {
            _etat.value = EtatCarteMonde.Chargement
            _etat.value = runCatching { EtatCarteMonde.Contenu(regions.pays()) }
                .getOrElse { EtatCarteMonde.Erreur }
        }
    }
}
