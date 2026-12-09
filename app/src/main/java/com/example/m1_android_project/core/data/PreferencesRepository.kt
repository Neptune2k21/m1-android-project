package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.preferences.PreferencesUtilisateur
import com.example.m1_android_project.core.preferences.Theme
import kotlinx.coroutines.flow.Flow

/** Préférences locales observables et modifications atomiques du profil. */
interface PreferencesRepository {
    val preferences: Flow<PreferencesUtilisateur>
    suspend fun transformerProfil(transformer: (Profil) -> Profil)
    suspend fun modifierTheme(choix: Theme)
    suspend fun modifierHaptique(active: Boolean)
}
