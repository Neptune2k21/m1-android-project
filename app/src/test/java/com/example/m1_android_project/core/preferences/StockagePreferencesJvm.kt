package com.example.m1_android_project.core.preferences

import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import java.io.File
import kotlinx.coroutines.CoroutineScope
import okio.FileSystem
import okio.Path.Companion.toOkioPath

/** Stockage réel pour les tests JVM : le renommage Android échoue sous Windows si la cible existe. */
internal fun creerPreferencesJvm(
    fichier: File,
    scope: CoroutineScope,
    corruption: ReplaceFileCorruptionHandler<Preferences>? = null,
) = PreferenceDataStoreFactory.create(
    storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) { fichier.toOkioPath() },
    corruptionHandler = corruption,
    scope = scope,
)
