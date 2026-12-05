package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Accords
import com.example.m1_android_project.core.model.PrioriteAccord
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Region
import com.example.m1_android_project.core.model.regionDe
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class CatalogueAsset(
    val boissons: List<BoissonAccordAsset>,
    val defaut: AccordAsset,
    val regles: List<RegleAccordAsset>,
    val regions: List<RegionAccordAsset> = emptyList(),
)

/** Boissons sans alcool typiques d'une région, servies avant celles de la catégorie */
@Serializable
private data class RegionAccordAsset(val region: Region, val mocktails: List<String>)

@Serializable
private data class BoissonAccordAsset(val id: String, val nom: String, val statut: String)

@Serializable
private data class RegleAccordAsset(
    val categorie: String,
    val origineCulinaire: String? = null,
    val accord: AccordAsset,
)

@Serializable
private data class AccordAsset(
    val priorite: PrioriteAccord,
    val vins: List<String>,
    val cocktails: List<String>,
    val mocktails: List<String>,
) {
    fun domaine(statuts: Map<String, String>): Accords {
        require(priorite != PrioriteAccord.SansAlcool) { "La règle doit décrire les deux modes." }
        require(vins.all { it.matches(identifiantVin) }) { "Identifiant de vin invalide." }
        require(cocktails.all { statuts[it] == "Alcoholic" }) { "Cocktail absent ou non alcoolisé." }
        require(mocktails.all { statuts[it] == "Non alcoholic" }) { "Mocktail absent ou statut incertain." }
        return Accords(
            priorite,
            vins.toList(),
            cocktails.map { "cocktaildb:$it" },
            mocktails.map { "cocktaildb:$it" },
        )
    }
}

private val identifiantVin = Regex("vin:[a-z0-9]+(?:-[a-z0-9]+)*")
private val identifiantCocktail = Regex("[0-9]+")
private val statutsReconnus = setOf("Alcoholic", "Non alcoholic", "Optional alcohol")

/** Index des règles validées, indépendant d'Android et du réseau. */
internal class CatalogueAccords(
    private val defaut: Accords,
    private val regles: Map<Pair<String, String?>, Accords>,
    val statutsCocktails: Map<String, String>,
    private val regions: Map<Region, List<String>> = emptyMap(),
) {
    val categories: Set<String> get() = regles.keys.filter { it.second == null }.map { it.first }.toSet()
    val tousLesAccords: List<Accords> get() = listOf(defaut) + regles.values

    fun accords(recette: Recette): Accords {
        val regle = regle(recette)
        val locales = regionDe(recette.pays)?.let { regions[it] }.orEmpty()
        return if (locales.isEmpty()) regle else regle.copy(mocktails = (locales + regle.mocktails).distinct())
    }

    private fun regle(recette: Recette): Accords {
        val categorie = recette.categorie ?: return defaut
        return regles[categorie to recette.origineCulinaire]
            ?: regles[categorie to null]
            ?: defaut
    }
}

/** Refuse un fichier partiel ou ambigu plutôt que masquer les erreurs éditoriales. */
internal fun decoderCatalogueAccords(texte: String): CatalogueAccords {
    val asset = Json.decodeFromString<CatalogueAsset>(texte)
    require(asset.boissons.isNotEmpty() && asset.regles.isNotEmpty()) { "Catalogue d’accords vide." }
    require(asset.boissons.map { it.id }.distinct().size == asset.boissons.size) { "IDs de boissons dupliqués." }
    require(asset.boissons.all {
        it.id.matches(identifiantCocktail) && it.nom.isNotBlank() && it.statut in statutsReconnus
    }) { "Métadonnées de boissons invalides." }
    val statuts = asset.boissons.associate { it.id to it.statut }
    val cles = asset.regles.map { it.categorie to it.origineCulinaire }
    require(cles.distinct().size == cles.size) { "Règles dupliquées." }
    require(cles.all { (categorie, origine) -> categorie.isNotBlank() && (origine == null || origine.isNotBlank()) })
    require(cles.all { (categorie, origine) -> origine == null || (categorie to null) in cles }) {
        "Une exception pays doit avoir une règle de catégorie."
    }
    require(asset.regions.map { it.region }.distinct().size == asset.regions.size) { "Région dupliquée." }
    require(asset.regions.all { region -> region.mocktails.isNotEmpty() && region.mocktails.all { statuts[it] == "Non alcoholic" } }) {
        "Mocktail régional absent ou statut incertain."
    }
    return CatalogueAccords(
        asset.defaut.domaine(statuts),
        asset.regles.associate { (it.categorie to it.origineCulinaire) to it.accord.domaine(statuts) },
        statuts.mapKeys { (id, _) -> "cocktaildb:$id" },
        asset.regions.associate { region -> region.region to region.mocktails.map { "cocktaildb:$it" } },
    )
}
