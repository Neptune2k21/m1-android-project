package com.example.m1_android_project

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.ProfilRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

/** Lu une seule fois au démarrage ->finir l'onboarding ne change pas l'écran de départ */
@HiltViewModel
class OuvertureViewModel @Inject constructor(profils: ProfilRepository) : ViewModel() {

    /** null tant que le profil n'est pas lu, le splash système reste affiché */
    val premierLancement: StateFlow<Boolean?> = flow { emit(!profils.premierLancementTermine.first()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
