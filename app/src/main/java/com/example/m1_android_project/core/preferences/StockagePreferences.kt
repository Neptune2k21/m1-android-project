package com.example.m1_android_project.core.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.example.m1_android_project.core.model.*
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class Theme { Systeme, Clair, Sombre }

data class PreferencesUtilisateur(
    val profil: Profil = Profil(),
    val theme: Theme = Theme.Systeme,
    val haptiqueActive: Boolean = true,
)

/**
 * Stockage local observable. Les erreurs de lecture, corruption et écriture sont
 * propagées au consommateur : aucune préférence existante n'est écrasée en repli.
 * Les noms persistés sont des clés de schéma à conserver lors des renommages.
 */
class StockagePreferences @Inject constructor(private val dataStore: DataStore<Preferences>) {
    val preferences: Flow<PreferencesUtilisateur> = dataStore.data.map { valeurs ->
        PreferencesUtilisateur(
            Profil(
                majorite = enumOuDefaut(valeurs[majorite], Majorite.NonRenseignee),
                preferenceBoissons = enumOuDefaut(valeurs[boissons], PreferenceBoissons.SansAlcool),
                regimes = Regime.entries.filter { it.name in valeurs[regimes].orEmpty() }.toSet(),
                equipements = Equipement.entries.filter { it.name in valeurs[equipements].orEmpty() }.toSet(),
                prenom = valeurs[prenom],
                avatar = valeurs[avatar],
            ),
            enumOuDefaut(valeurs[theme], Theme.Systeme),
            valeurs[haptique] ?: true,
        )
    }

    suspend fun modifierProfil(profil: Profil) {
        dataStore.edit {
            it[majorite] = profil.majorite.name
            it[boissons] = profil.preferenceBoissons.name
            it[regimes] = profil.regimes.map { valeur -> valeur.name }.toSet()
            it[equipements] = profil.equipements.map { valeur -> valeur.name }.toSet()
            profil.prenom?.let { valeur -> it[prenom] = valeur } ?: it.remove(prenom)
            profil.avatar?.let { valeur -> it[avatar] = valeur } ?: it.remove(avatar)
        }
    }

    suspend fun modifierTheme(choix: Theme) { dataStore.edit { it[theme] = choix.name } }
    suspend fun modifierHaptique(active: Boolean) { dataStore.edit { it[haptique] = active } }

    private inline fun <reified T : Enum<T>> enumOuDefaut(cle: String?, defaut: T): T =
        enumValues<T>().firstOrNull { it.name == cle } ?: defaut

    private companion object {
        val majorite = stringPreferencesKey("majorite")
        val boissons = stringPreferencesKey("preference_boissons")
        val regimes = stringSetPreferencesKey("regimes")
        val equipements = stringSetPreferencesKey("equipements")
        val prenom = stringPreferencesKey("prenom")
        val avatar = stringPreferencesKey("avatar")
        val theme = stringPreferencesKey("theme")
        val haptique = booleanPreferencesKey("haptique_active")
    }
}
