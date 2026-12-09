package com.example.m1_android_project.reglages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.preferences.PreferencesUtilisateur
import com.example.m1_android_project.core.data.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

/** Le thème, l'haptique et le statut du profil suivent les mêmes préférences locales. */
@HiltViewModel
class PreferencesAppViewModel @Inject constructor(stockage: PreferencesRepository) : ViewModel() {
    val preferences = stockage.preferences.catch { erreur ->
        if (erreur !is java.io.IOException) throw erreur
        // La dernière valeur affichée est conservée en cas d'erreur de lecture.
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, PreferencesUtilisateur())
}
