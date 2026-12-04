package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Accords
import com.example.m1_android_project.core.model.PrioriteAccord
import com.example.m1_android_project.core.model.Recette
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class CatalogueAsset(
    val boissons: List<BoissonAccordAsset>,
    val defaut: AccordAsset,
    val regles: List<RegleAccordAsset>,
)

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
    fun domaine() = Accords(priorite, vins.toList(), cocktails.map { "cocktaildb:$it" }, mocktails.map { "cocktaildb:$it" })
}

/** Index des règles validées, indépendant d'Android et du réseau. */
internal class CatalogueAccords(
    private val defaut: Accords,
    private val regles: Map<Pair<String, String?>, Accords>,
    val statutsCocktails: Map<String, String>,
) {
    val categories: Set<String> get() = regles.keys.filter { it.second == null }.map { it.first }.toSet()
    val tousLesAccords: List<Accords> get() = listOf(defaut) + regles.values

    fun accords(recette: Recette): Accords {
        val categorie = recette.categorie ?: return defaut
        return regles[categorie to recette.origineCulinaire]
            ?: regles[categorie to null]
            ?: defaut
    }
}

/** Refuse un fichier partiel ou ambigu plutôt que masquer les erreurs éditoriales. */
internal fun decoderCatalogueAccords(texte: String): CatalogueAccords {
    val asset = Json.decodeFromString<CatalogueAsset>(texte)
    require(asset.boissons.isNotEmpty() && asset.regles.isNotEmpty())
    require(asset.boissons.map { it.id }.distinct().size == asset.boissons.size) { "IDs de boissons dupliqués." }
    require(asset.boissons.all {
        it.id.matches(Regex("[0-9]+")) && it.nom.isNotBlank() &&
            it.statut in setOf("Alcoholic", "Non alcoholic", "Optional alcohol")
    }) { "Métadonnées de boissons invalides." }
    val statuts = asset.boissons.associate { it.id to it.statut }
    val cles = asset.regles.map { it.categorie to it.origineCulinaire }
    require(cles.distinct().size == cles.size) { "Règles dupliquées." }
    require(cles.all { (categorie, origine) -> categorie.isNotBlank() && (origine == null || origine.isNotBlank()) })
    require(cles.all { (categorie, origine) -> origine == null || (categorie to null) in cles }) {
        "Une exception pays doit avoir une règle de catégorie."
    }
    fun convertir(accord: AccordAsset): Accords {
        require(accord.priorite != PrioriteAccord.SansAlcool)
        require(accord.vins.all { it.matches(Regex("vin:[a-z0-9]+(?:-[a-z0-9]+)*")) })
        require(accord.cocktails.all { statuts[it] == "Alcoholic" }) { "Cocktail absent ou non alcoolisé." }
        require(accord.mocktails.all { statuts[it] == "Non alcoholic" }) { "Mocktail absent ou statut incertain." }
        return accord.domaine()
    }
    return CatalogueAccords(
        convertir(asset.defaut),
        asset.regles.associate { (it.categorie to it.origineCulinaire) to convertir(it.accord) },
        statuts.mapKeys { (id, _) -> "cocktaildb:$id" },
    )
}
