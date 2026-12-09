package com.example.m1_android_project.core.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Regime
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
 * Stockage local observable. Les erreurs de lecture et d'écriture sont propagées
 * au consommateur : aucune préférence existante n'est écrasée en repli.
 * Seul un fichier corrompu est remplacé, par PreferencesModule.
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

    val premierLancementTermine: Flow<Boolean> = dataStore.data.map { it[premierLancement] ?: false }

    suspend fun modifierProfil(profil: Profil) { dataStore.edit { it.ecrireProfil(profil) } }

    /** Transformation atomique : deux gestes rapides ne s'écrasent pas. */
    suspend fun transformerProfil(transformer: (Profil) -> Profil) {
        dataStore.edit { valeurs ->
            val actuel = Profil(
                majorite = enumOuDefaut(valeurs[majorite], Majorite.NonRenseignee),
                preferenceBoissons = enumOuDefaut(valeurs[boissons], PreferenceBoissons.SansAlcool),
                regimes = Regime.entries.filter { it.name in valeurs[regimes].orEmpty() }.toSet(),
                equipements = Equipement.entries.filter { it.name in valeurs[equipements].orEmpty() }.toSet(),
                prenom = valeurs[prenom],
                avatar = valeurs[avatar],
            )
            valeurs.ecrireProfil(transformer(actuel).copy(majorite = actuel.majorite))
        }
    }

    /** Profil et fin du premier lancement dans la même transaction */
    suspend fun terminerPremierLancement(profil: Profil) {
        dataStore.edit {
            it.ecrireProfil(profil)
            it[premierLancement] = true
        }
    }

    suspend fun modifierTheme(choix: Theme) { dataStore.edit { it[theme] = choix.name } }
    suspend fun modifierHaptique(active: Boolean) { dataStore.edit { it[haptique] = active } }

    private fun MutablePreferences.ecrireProfil(profil: Profil) {
        this[majorite] = profil.majorite.name
        this[boissons] = profil.preferenceBoissons.name
        this[regimes] = profil.regimes.map { it.name }.toSet()
        this[equipements] = profil.equipements.map { it.name }.toSet()
        profil.prenom?.let { this[prenom] = it } ?: remove(prenom)
        profil.avatar?.let { this[avatar] = it } ?: remove(avatar)
    }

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
        val premierLancement = booleanPreferencesKey("premier_lancement_termine")
    }
}
