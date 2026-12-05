package com.example.m1_android_project.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.m1_android_project.R
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.Remplacement

// Partagés entre le premier lancement et les fiches

@DrawableRes
fun Equipement.illustration(): Int = when (this) {
    Equipement.Plaques -> R.drawable.illustration_materiel_plaques
    Equipement.Four -> R.drawable.illustration_materiel_four
    Equipement.MicroOndes -> R.drawable.illustration_materiel_micro_ondes
    Equipement.AirFryer -> R.drawable.illustration_materiel_air_fryer
    Equipement.Mixeur -> R.drawable.illustration_materiel_mixeur
    Equipement.Grill -> R.drawable.illustration_materiel_grill
}

@StringRes
fun Equipement.libelle(): Int = when (this) {
    Equipement.Plaques -> R.string.materiel_plaques
    Equipement.Four -> R.string.materiel_four
    Equipement.MicroOndes -> R.string.materiel_micro_ondes
    Equipement.AirFryer -> R.string.materiel_air_fryer
    Equipement.Mixeur -> R.string.materiel_mixeur
    Equipement.Grill -> R.string.materiel_grill
}

@StringRes
fun Regime.libelle(): Int = when (this) {
    Regime.DeTout -> R.string.regime_de_tout
    Regime.Vegetarien -> R.string.regime_vegetarien
    Regime.Vegetalien -> R.string.regime_vegetalien
    Regime.Pescetarien -> R.string.regime_pescetarien
    Regime.SansGluten -> R.string.regime_sans_gluten
    Regime.SansLactose -> R.string.regime_sans_lactose
    Regime.SansPorc -> R.string.regime_sans_porc
    Regime.SansOeufs -> R.string.regime_sans_oeufs
    Regime.SansPoisson -> R.string.regime_sans_poisson
    Regime.SansFruitsDeMer -> R.string.regime_sans_fruits_de_mer
    Regime.SansFruitsACoque -> R.string.regime_sans_fruits_a_coque
    Regime.SansArachides -> R.string.regime_sans_arachides
}

/** Avec son article : « Remplacez farfalle par des pâtes sans gluten » */
@StringRes
fun Remplacement.libelle(): Int = when (this) {
    Remplacement.PatesSansGluten -> R.string.remplacement_pates_sans_gluten
    Remplacement.FarineSansGluten -> R.string.remplacement_farine_sans_gluten
    Remplacement.LaitVegetal -> R.string.remplacement_lait_vegetal
    Remplacement.BeurreVegetal -> R.string.remplacement_beurre_vegetal
}
