package com.example.m1_android_project.core.model

/** L'absence de déclaration de majorité ne permet jamais d'afficher l'alcool. */
fun Profil.peutVoirAlcool(): Boolean =
    majorite == Majorite.Majeur && preferenceBoissons == PreferenceBoissons.VinsEtCocktails
