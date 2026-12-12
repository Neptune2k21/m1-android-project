package com.example.m1_android_project.reglages

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.preferences.*
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class ReglagesViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val store = object : DataStore<Preferences> {
        override val data = MutableStateFlow(emptyPreferences())
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            transform(data.value).also { data.value = it }
    }
    private val stockage = StockagePreferences(store)

    @Test fun changementsSuccessifsConserventLesAutresChoixEtLAge() = runTest {
        stockage.modifierProfil(Profil(majorite = Majorite.Majeur, prenom = "Alex"))
        val vm = ReglagesViewModel(stockage)
        runCurrent()
        vm.choisirRegime(Regime.Vegetarien)
        vm.basculerEviction(Regime.SansGluten)
        vm.basculerEquipement(Equipement.Four)
        vm.choisirAlcool(true)
        vm.choisirTheme(Theme.Sombre)
        vm.choisirHaptique(false)
        runCurrent()
        val preferences = stockage.preferences.first()
        assertEquals(setOf(Regime.Vegetarien, Regime.SansGluten), preferences.profil.regimes)
        assertEquals(setOf(Equipement.Four), preferences.profil.equipements)
        assertEquals(Majorite.Majeur, preferences.profil.majorite)
        assertEquals("Alex", preferences.profil.prenom)
        assertEquals(PreferenceBoissons.VinsEtCocktails, preferences.profil.preferenceBoissons)
        assertEquals(Theme.Sombre, preferences.theme)
        assertFalse(preferences.haptiqueActive)
        assertEquals(preferences, vm.etat.value.preferences)
        vm.basculerEviction(Regime.SansGluten)
        vm.basculerEquipement(Equipement.Four)
        vm.choisirAlcool(false)
        runCurrent()
        assertEquals(setOf(Regime.Vegetarien), stockage.preferences.first().profil.regimes)
        assertTrue(stockage.preferences.first().profil.equipements.isEmpty())
        assertEquals(PreferenceBoissons.SansAlcool, stockage.preferences.first().profil.preferenceBoissons)
    }

    @Test fun alcoolReserveAuxProfilsExplicitementMajeurs() = runTest {
        for (majorite in listOf(Majorite.Mineur, Majorite.NonRenseignee)) {
            stockage.modifierProfil(Profil(majorite = majorite))
            val vm = ReglagesViewModel(stockage)
            runCurrent()
            vm.choisirAlcool(true)
            runCurrent()
            assertEquals(PreferenceBoissons.SansAlcool, stockage.preferences.first().profil.preferenceBoissons)
            assertEquals(majorite, stockage.preferences.first().profil.majorite)
        }
    }

    @Test fun uneLectureEnErreurPeutEtreRelancee() = runTest {
        var echec = true
        val attendu = PreferencesUtilisateur(theme = Theme.Clair)
        val repository = object : com.example.m1_android_project.core.data.PreferencesRepository {
            override val preferences = kotlinx.coroutines.flow.flow {
                if (echec) throw java.io.IOException()
                emit(attendu)
            }
            override suspend fun transformerProfil(transformer: (Profil) -> Profil) = Unit
            override suspend fun modifierTheme(choix: Theme) = Unit
            override suspend fun modifierHaptique(active: Boolean) = Unit
        }
        val vm = ReglagesViewModel(repository)
        runCurrent()
        assertTrue(vm.etat.value.erreur)
        assertNull(vm.etat.value.preferences)
        echec = false
        vm.relire()
        runCurrent()
        assertFalse(vm.etat.value.erreur)
        assertEquals(attendu, vm.etat.value.preferences)
    }

    @Test fun erreurEcritureConserveLesValeursEtPermetUnNouvelEssai() = runTest {
        var echec = true
        val fragile = StockagePreferences(object : DataStore<Preferences> {
            override val data = MutableStateFlow(emptyPreferences())
            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
                if (echec) throw java.io.IOException()
                return transform(data.value).also { data.value = it }
            }
        })
        val vm = ReglagesViewModel(fragile)
        runCurrent()
        vm.choisirTheme(Theme.Sombre)
        runCurrent()
        assertTrue(vm.etat.value.erreur)
        assertEquals(Theme.Systeme, vm.etat.value.preferences?.theme)
        echec = false
        vm.choisirTheme(Theme.Sombre)
        runCurrent()
        assertFalse(vm.etat.value.erreur)
        assertEquals(Theme.Sombre, vm.etat.value.preferences?.theme)
    }

    @Test fun unRegimeOuUneEvictionHorsDeSaListeEstIgnore() = runTest {
        val vm = ReglagesViewModel(stockage)
        runCurrent()
        vm.choisirRegime(Regime.SansGluten)
        vm.basculerEviction(Regime.Vegetarien)
        runCurrent()
        assertEquals(Profil().regimes, stockage.preferences.first().profil.regimes)
        assertFalse(vm.etat.value.erreur)
    }
}
