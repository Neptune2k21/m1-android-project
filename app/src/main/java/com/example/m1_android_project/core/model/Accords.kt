package com.example.m1_android_project.core.model

enum class PrioriteAccord { Vin, Cocktail, Mixte, SansAlcool }

/** Références de fiches : le premier ID de chaque liste est le principal, les suivants les alternatives.
 * Les fiches sont chargées par VinRepository et BoissonRepository.
 */
data class Accords(
    val priorite: PrioriteAccord,
    val vins: List<String>,
    val cocktails: List<String>,
    val mocktails: List<String>,
) {
    init {
        require(mocktails.isNotEmpty()) { "Un accord doit proposer une boisson sans alcool." }
        require(listOf(vins, cocktails, mocktails).all { liste ->
            liste.all(String::isNotBlank) && liste.distinct().size == liste.size
        }) { "Les références doivent être renseignées et uniques." }
        require(priorite != PrioriteAccord.SansAlcool || (vins.isEmpty() && cocktails.isEmpty()))
        require(priorite == PrioriteAccord.SansAlcool || (vins.isNotEmpty() && cocktails.isNotEmpty()))
        require(cocktails.intersect(mocktails.toSet()).isEmpty())
    }

    fun pourProfil(profil: Profil): Accords =
        if (profil.peutVoirAlcool()) this
        else copy(priorite = PrioriteAccord.SansAlcool, vins = emptyList(), cocktails = emptyList())
}
