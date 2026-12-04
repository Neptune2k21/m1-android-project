package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.*

/** Faux déterministe disponible pour développer les consommateurs indépendamment du catalogue. */
class FauxAccordsRepository(
    private val proposition: Accords = Accords(
        PrioriteAccord.Mixte,
        listOf("vin:sauvignon-blanc", "vin:chardonnay"),
        listOf("cocktaildb:11000", "cocktaildb:11007"),
        listOf("cocktaildb:13036", "cocktaildb:12862"),
    ),
) : AccordsRepository {
    override suspend fun accords(recette: Recette, profil: Profil): Accords = proposition.pourProfil(profil)
}
