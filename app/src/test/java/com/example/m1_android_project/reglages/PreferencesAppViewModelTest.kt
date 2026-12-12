package com.example.m1_android_project.reglages

import com.example.m1_android_project.core.data.PreferencesRepository
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.preferences.PreferencesUtilisateur
import com.example.m1_android_project.core.preferences.Theme
import com.example.m1_android_project.core.testing.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test

class PreferencesAppViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val sombre = PreferencesUtilisateur(theme = Theme.Sombre, haptiqueActive = false)

    @Test fun suitLesPreferencesEnregistrees() = runTest {
        val vm = PreferencesAppViewModel(stockage(flowOf(sombre)))
        runCurrent()
        assertEquals(sombre, vm.preferences.value)
    }

    @Test fun uneLectureRateeGardeLaDerniereValeur() = runTest {
        val vm = PreferencesAppViewModel(stockage(flow {
            emit(sombre)
            throw IOException("disque")
        }))
        runCurrent()
        assertEquals(sombre, vm.preferences.value)
    }

    @Test fun uneAutreErreurNEstPasAvalee() {
        // runTest relance l'erreur restée sans capture dans viewModelScope
        assertThrows(IllegalStateException::class.java) {
            runTest {
                PreferencesAppViewModel(stockage(flow { throw IllegalStateException("bogue") }))
                runCurrent()
            }
        }
    }

    private fun stockage(source: Flow<PreferencesUtilisateur>) = object : PreferencesRepository {
        override val preferences = source
        override suspend fun transformerProfil(transformer: (Profil) -> Profil) = Unit
        override suspend fun modifierTheme(choix: Theme) = Unit
        override suspend fun modifierHaptique(active: Boolean) = Unit
    }
}
