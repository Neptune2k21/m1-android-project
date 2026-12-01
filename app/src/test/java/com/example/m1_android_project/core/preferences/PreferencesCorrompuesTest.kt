package com.example.m1_android_project.core.preferences

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PreferencesCorrompuesTest {

    @get:Rule
    val dossier = TemporaryFolder()

    @Test
    fun `sans remplacement un fichier corrompu fait planter la lecture`() = runTest {
        avecStockage(fichierCorrompu(), corruption = null) { stockage ->
            val erreur = runCatching { stockage.preferences.first() }.exceptionOrNull()
            assertTrue(erreur is CorruptionException)
        }
    }

    @Test
    fun `un fichier corrompu repart des valeurs par defaut`() = runTest {
        val corrompu = fichierCorrompu()

        avecStockage(corrompu, remplacerSiCorrompu) { stockage ->
            assertEquals(PreferencesUtilisateur(), stockage.preferences.first())
            stockage.modifierTheme(Theme.Sombre)
        }

        avecStockage(corrompu, remplacerSiCorrompu) { stockage ->
            assertEquals(Theme.Sombre, stockage.preferences.first().theme)
        }
    }

    // Champ 1 annoncé sur 127 octets mais tronqué
    private fun fichierCorrompu() =
        File(dossier.root, "preferences_utilisateur.preferences_pb").apply { writeBytes(byteArrayOf(0x0A, 0x7F, 0x01)) }

    /** Ouvre le fichier comme au lancement de l'app puis le referme */
    private suspend fun avecStockage(
        fichier: File,
        corruption: ReplaceFileCorruptionHandler<Preferences>?,
        bloc: suspend (StockagePreferences) -> Unit,
    ) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(corruptionHandler = corruption, scope = scope) { fichier }
            bloc(StockagePreferences(store))
        } finally {
            scope.cancel()
            scope.coroutineContext[Job]!!.join()
        }
    }
}
