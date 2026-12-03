package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.Vin
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class VinAsset(
    val id: String,
    val nom: String,
    val cepage: String,
    val couleur: String,
    val profilGustatif: String,
    val temperatureServiceCelsius: Int,
    val accords: List<String>,
    val photoUrl: String? = null,
)

/** Décodage strict : un asset incomplet ne doit pas produire un catalogue partiel. */
internal fun decoderCatalogueVins(texte: String): List<Vin> {
    val vins = Json.decodeFromString<List<VinAsset>>(texte).map(VinAsset::toDomain)
    require(vins.isNotEmpty()) { "Le catalogue des vins est vide." }
    require(vins.map { it.id }.distinct().size == vins.size) { "Identifiants de vins dupliqués." }
    return vins
}

private val IdentifiantVin = Regex("vin:[a-z0-9]+(?:-[a-z0-9]+)*")

private fun VinAsset.toDomain(): Vin {
    require(id.matches(IdentifiantVin)) { "Identifiant de vin invalide : $id" }
    require(profilGustatif.isNotBlank()) { "Profil gustatif absent : $id" }
    require(accords.isNotEmpty() && accords.all(String::isNotBlank)) { "Accords absents : $id" }
    require(temperatureServiceCelsius in 1..25) { "Température de service invalide : $id" }
    return Vin(
        id = id,
        nom = nom,
        cepage = cepage,
        couleur = CouleurVin.valueOf(couleur),
        profilGustatif = profilGustatif,
        accords = accords,
        photoUrl = photoUrl,
        temperatureServiceCelsius = temperatureServiceCelsius,
    )
}
