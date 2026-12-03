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
    val vins = Json.decodeFromString<List<VinAsset>>(texte).map {
        require(it.id.matches(Regex("vin:[a-z0-9]+(?:-[a-z0-9]+)*")))
        require(it.profilGustatif.isNotBlank())
        require(it.accords.isNotEmpty() && it.accords.all(String::isNotBlank))
        require(it.temperatureServiceCelsius in 1..25)
        Vin(it.id, it.nom, it.cepage, CouleurVin.valueOf(it.couleur),
            it.profilGustatif, it.accords, it.photoUrl, it.temperatureServiceCelsius)
    }
    require(vins.isNotEmpty())
    require(vins.map { it.id }.distinct().size == vins.size)
    return vins
}
