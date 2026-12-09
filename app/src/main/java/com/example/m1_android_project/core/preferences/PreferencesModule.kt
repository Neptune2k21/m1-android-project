package com.example.m1_android_project.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Un fichier illisible repart de zéro ->sinon l'app plante à chaque lancement */
internal val remplacerSiCorrompu = ReplaceFileCorruptionHandler { emptyPreferences() }

private val Context.preferencesUtilisateur by preferencesDataStore(
    name = "preferences_utilisateur",
    corruptionHandler = remplacerSiCorrompu,
)

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {
    @Provides
    fun fournirPreferences(stockage: StockagePreferences): com.example.m1_android_project.core.data.PreferencesRepository = stockage

    @Provides
    @Singleton
    fun fournirDataStore(@ApplicationContext contexte: Context): DataStore<Preferences> =
        contexte.preferencesUtilisateur
}
