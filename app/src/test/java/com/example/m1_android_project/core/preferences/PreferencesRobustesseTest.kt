package com.example.m1_android_project.core.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.example.m1_android_project.core.model.Regime
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class PreferencesRobustesseTest {
    @Test fun valeursInconnuesEtChampsIndependants() = runTest {
        val etat = MutableStateFlow<Preferences>(preferencesOf(
            stringPreferencesKey("majorite") to "inconnue",
            stringPreferencesKey("theme") to "inconnu",
            stringSetPreferencesKey("regimes") to setOf("Vegetarien", "inconnu"),
        ))
        val store = object : DataStore<Preferences> {
            override val data = etat
            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
                transform(etat.value).also { etat.value = it }
        }
        val stockage = StockagePreferences(store)
        assertEquals(setOf(Regime.Vegetarien), stockage.preferences.first().profil.regimes)
        assertEquals(Theme.Systeme, stockage.preferences.first().theme)
        stockage.modifierTheme(Theme.Clair)
        stockage.modifierHaptique(false)
        val resultat = stockage.preferences.first()
        assertEquals(Theme.Clair, resultat.theme)
        assertFalse(resultat.haptiqueActive)
        assertEquals(setOf(Regime.Vegetarien), resultat.profil.regimes)
    }

    @Test fun erreursPropageesSansEcrasement() = runTest {
        val erreur = IOException("stockage indisponible")
        val store = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow { throw erreur }
            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
                throw erreur
        }
        val stockage = StockagePreferences(store)
        try {
            stockage.preferences.first()
            fail("Erreur de lecture attendue")
        } catch (recu: IOException) { assertSame(erreur, recu) }
        try {
            stockage.modifierTheme(Theme.Sombre)
            fail("Erreur d'écriture attendue")
        } catch (recu: IOException) { assertSame(erreur, recu) }
    }
}
