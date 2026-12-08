package com.example.m1_android_project.core.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RegionPays(
    val region: String,
    val countryCode: String,
    val countryName: String,
    val mealDbCountry: String,
    val mealDbArea: String,
    val signatureMealId: String,
    val signatureMealName: String,
)

data class PaysCarte(
    val region: String,
    val code: String,
    val nom: String,
    val paysApi: String,
    val origine: String,
    val platId: String,
    val platNom: String,
)

private val regions = setOf("Europe", "Asie", "Afrique", "Amérique", "Océanie")

internal fun decoderCatalogueRegions(texte: String): List<PaysCarte> {
    val pays = Json.decodeFromString<List<RegionPays>>(texte.trimStart('\uFEFF')).map { entree ->
        require(entree.region in regions)
        require(Regex("[A-Z]{2}").matches(entree.countryCode))
        require(listOf(entree.countryName, entree.mealDbCountry, entree.mealDbArea, entree.signatureMealName).all(String::isNotBlank))
        require(entree.signatureMealId.matches(Regex("[0-9]+")))
        PaysCarte(entree.region, entree.countryCode, entree.countryName, entree.mealDbCountry,
            entree.mealDbArea, "mealdb:${entree.signatureMealId}", entree.signatureMealName)
    }
    require(pays.isNotEmpty())
    require(pays.distinctBy(PaysCarte::code).size == pays.size)
    require(pays.distinctBy(PaysCarte::paysApi).size == pays.size)
    return pays
}
