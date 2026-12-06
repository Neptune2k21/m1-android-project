package com.example.m1_android_project.core.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Dans l'ordre d'un parcours en magasin, Autres à la fin */
enum class Rayon { FruitsLegumes, Boucherie, Poissonnerie, Cremerie, Boulangerie, Epicerie, Surgeles, Boissons, Autres }

/** Contenu de assets/rayons.json, lu dans l'ordre du fichier */
@Serializable
data class ReglesRayons(val rayons: List<RegleRayon>)

/** Un même rayon peut revenir : l'épicerie passe avant les produits frais pour « garlic powder », après pour « pepper » */
@Serializable
data class RegleRayon(
    val rayon: Rayon,
    override val mots: List<String>,
    override val exceptions: List<String> = emptyList(),
) : Motif

fun lireReglesRayons(json: String): ReglesRayons = Json.decodeFromString(json)

/** La première règle du fichier qui reconnaît le nom l'emporte */
fun ReglesRayons.rayonDe(nom: String): Rayon {
    val mots = motsDe(nom)
    return rayons.firstOrNull { it.reconnait(mots) }?.rayon ?: Rayon.Autres
}
