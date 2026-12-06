package com.example.m1_android_project.accords

import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.state.Place

/** Le plat au centre, puis 2 un vin ou une boisson sans alcool, 3 un cocktail ou une seconde, 4 le dessert */
data class TableDressee(
    val plat: Recette,
    /** Le sélecteur n'existe que si le profil peut voir l'alcool */
    val selecteur: Boolean,
    val avecAlcool: Boolean,
    val verre: Place<Boisson> = Place.EnCours,
    val cocktail: Place<Cocktail> = Place.EnCours,
    val dessert: Place<Recette> = Place.EnCours,
) {
    val alcoolServi: Boolean = listOf(verre, cocktail).any { it is Place.Servie && it.contenu.contientAlcool }
}
