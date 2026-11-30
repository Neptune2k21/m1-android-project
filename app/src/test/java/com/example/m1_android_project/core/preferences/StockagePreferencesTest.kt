package com.example.m1_android_project.core.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.m1_android_project.core.model.*
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class StockagePreferencesTest {
    @get:Rule val dossier = TemporaryFolder()

    @Test fun ecritureObservableEtPersistante() = runTest {
        val fichier = File(dossier.root, "profil.preferences_pb")
        var scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        fun stockage() = StockagePreferences(PreferenceDataStoreFactory.create(scope = scope) { fichier })
        var stockage = stockage()
        assertEquals(PreferencesUtilisateur(), stockage.preferences.first())
        val profil = Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails,
            setOf(Regime.Vegetarien), setOf(Equipement.Four), "Alex", "avatar")
        val emission = async(start = CoroutineStart.UNDISPATCHED) {
            stockage.preferences.first { it.profil == profil }
        }
        stockage.modifierProfil(profil)
        assertEquals(profil, emission.await().profil)
        stockage.modifierTheme(Theme.Sombre)
        stockage.modifierHaptique(false)
        scope.cancel()
        scope.coroutineContext[Job]!!.join()
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            stockage = stockage()
            assertEquals(PreferencesUtilisateur(profil, Theme.Sombre, false), stockage.preferences.first())
            stockage.modifierProfil(Profil())
            assertEquals(PreferencesUtilisateur(theme = Theme.Sombre, haptiqueActive = false), stockage.preferences.first())
        } finally {
            scope.cancel()
            scope.coroutineContext[Job]!!.join()
        }
    }
}
