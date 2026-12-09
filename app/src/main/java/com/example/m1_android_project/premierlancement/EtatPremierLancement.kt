package com.example.m1_android_project.premierlancement

import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.normaliser

/** Le régime tient sur deux pages ->Regime puis Evictions */
enum class Etape { Age, Regime, Evictions, Materiel, Boissons }

/** Choix en cours ->rien n'est enregistré avant Dresser ma table */
data class EtatPremierLancement(
    val etape: Etape = Etape.Age,
    val majorite: Majorite = Majorite.NonRenseignee,
    val regimes: Set<Regime> = emptySet(),
    val equipements: Set<Equipement> = emptySet(),
    val boissons: PreferenceBoissons = PreferenceBoissons.SansAlcool,
    val enregistrement: Boolean = false,
    val termine: Boolean = false,
) {
    val mineur: Boolean get() = majorite == Majorite.Mineur

    /** Retour d'une étape à l'autre mais jamais jusqu'à l'âge */
    val peutRevenir: Boolean get() = etape > Etape.Regime

    fun versProfil() = Profil(
        majorite = majorite,
        preferenceBoissons = if (mineur) PreferenceBoissons.SansAlcool else boissons,
        regimes = regimes.normaliser(),
        equipements = equipements,
    )
}
