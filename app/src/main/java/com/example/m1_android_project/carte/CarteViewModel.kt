package com.example.m1_android_project.carte

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.CarteDuJour
import com.example.m1_android_project.core.data.CarteDuJourRepository
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** La carte suit le profil ; au retour dans l'app, un autre jour en apporte une nouvelle */
@HiltViewModel
class CarteViewModel @Inject constructor(
    profils: ProfilRepository,
    private val cartes: CarteDuJourRepository,
    private val horloge: Clock,
) : ViewModel() {

    private val _etat = MutableStateFlow<UiState<CarteDuJour>>(UiState.Chargement)
    val etat: StateFlow<UiState<CarteDuJour>> = _etat.asStateFlow()

    private val relances = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(profils.profil.distinctUntilChanged(), relances) { profil, _ -> profil }
                .collectLatest { profil -> _etat.value = cartes.carteDuJour(profil) }
        }
    }

    // L'ardoise laisse place à la table qui se dresse ; une carte servie reste affichée
    fun reessayer() {
        if (_etat.value is UiState.Erreur) _etat.value = UiState.Chargement
        relances.update { it + 1 }
    }

    /** Un autre jour, une erreur ou une place qui attendait le réseau relancent la carte */
    fun actualiser() {
        val aRevoir = when (val actuel = _etat.value) {
            UiState.Chargement -> false
            is UiState.Erreur -> true
            is UiState.Contenu -> with(actuel.donnees) {
                date != LocalDate.now(horloge) || verre is Place.Indisponible || dessert is Place.Indisponible
            }
        }
        if (aRevoir) relances.update { it + 1 }
    }
}
