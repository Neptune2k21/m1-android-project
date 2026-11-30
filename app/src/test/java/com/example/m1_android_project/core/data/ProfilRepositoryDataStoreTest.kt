package com.example.m1_android_project.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.cash.turbine.test
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.preferences.StockagePreferences
import com.example.m1_android_project.core.preferences.Theme
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ProfilRepositoryDataStoreTest {

    @get:Rule
    val dossier = TemporaryFolder()

    private val profil = Profil(
        majorite = Majorite.Majeur,
        preferenceBoissons = PreferenceBoissons.VinsEtCocktails,
        regimes = setOf(Regime.Vegetarien, Regime.SansGluten),
        equipements = setOf(Equipement.Four),
    )

    @Test
    fun `le profil et la fin du premier lancement survivent a un redemarrage`() = runTest {
        val fichier = File(dossier.root, "profil.preferences_pb")

        avecRepository(fichier) { profils ->
            assertFalse(profils.premierLancementTermine.first())
            profils.terminerPremierLancement(profil)
        }

        avecRepository(fichier) { profils ->
            assertTrue(profils.premierLancementTermine.first())
            assertEquals(profil, profils.profil.first())
        }
    }

    @Test
    fun `le premier lancement s'enregistre en une seule transaction`() = runTest {
        val store = StoreEnMemoire()
        val profils = ProfilRepositoryDataStore(StockagePreferences(store))

        profils.terminerPremierLancement(profil)

        assertEquals(1, store.ecritures)
        assertTrue(profils.premierLancementTermine.first())
        assertEquals(profil, profils.profil.first())
    }

    @Test
    fun `changer le theme ne reemet pas le profil`() = runTest {
        val stockage = StockagePreferences(StoreEnMemoire())
        val profils = ProfilRepositoryDataStore(stockage)

        profils.profil.test {
            assertEquals(Profil(), awaitItem())
            stockage.modifierTheme(Theme.Sombre)
            expectNoEvents()
        }
    }

    /** Ouvre le fichier comme au lancement de l'app puis le referme */
    private suspend fun avecRepository(fichier: File, bloc: suspend (ProfilRepository) -> Unit) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(scope = scope) { fichier }
            bloc(ProfilRepositoryDataStore(StockagePreferences(store)))
        } finally {
            scope.cancel()
            scope.coroutineContext[Job]!!.join()
        }
    }

    /** Compte les transactions pour vérifier qu'il n'y en a qu'une */
    private class StoreEnMemoire : DataStore<Preferences> {
        var ecritures = 0
        override val data = MutableStateFlow(emptyPreferences())

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            ecritures++
            return transform(data.value).also { data.value = it }
        }
    }
}
