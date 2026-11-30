package com.example.m1_android_project.core.database.mapper

import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Quantite as QuantiteMetier
import java.math.BigDecimal
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

private val stockageJson = Json

@Serializable
private data class IngredientStocke(
    val nom: String,
    val typeQuantite: String,
    val valeur: String? = null,
    val unite: String? = null,
    val texteLibre: String? = null,
)

internal fun encoderIngredients(ingredients: List<Ingredient>): String =
    stockageJson.encodeToString(
        ListSerializer(IngredientStocke.serializer()),
        ingredients.map { ingredient ->
            when (val quantite = ingredient.quantite) {
                is QuantiteMetier.Numerique -> IngredientStocke(
                    nom = ingredient.nom,
                    typeQuantite = "NUMERIQUE",
                    valeur = quantite.valeur.toPlainString(),
                    unite = quantite.unite,
                )
                is QuantiteMetier.Libre -> IngredientStocke(
                    nom = ingredient.nom,
                    typeQuantite = "LIBRE",
                    texteLibre = quantite.texte,
                )
                QuantiteMetier.NonRenseignee -> IngredientStocke(
                    nom = ingredient.nom,
                    typeQuantite = "NON_RENSEIGNEE",
                )
            }
        },
    )

internal fun decoderIngredients(json: String): List<Ingredient> =
    stockageJson.decodeFromString(ListSerializer(IngredientStocke.serializer()), json)
        .map { ingredient ->
            Ingredient(
                nom = ingredient.nom,
                quantite = when (ingredient.typeQuantite) {
                    "NUMERIQUE" -> QuantiteMetier.Numerique(
                        BigDecimal(requireNotNull(ingredient.valeur)),
                        ingredient.unite,
                    )
                    "LIBRE" -> QuantiteMetier.Libre(requireNotNull(ingredient.texteLibre))
                    "NON_RENSEIGNEE" -> QuantiteMetier.NonRenseignee
                    else -> error("Type de quantité de stockage inconnu: ${ingredient.typeQuantite}")
                },
            )
        }

internal fun encoderTextes(valeurs: List<String>): String =
    stockageJson.encodeToString(ListSerializer(String.serializer()), valeurs)

internal fun decoderTextes(json: String): List<String> =
    stockageJson.decodeFromString(ListSerializer(String.serializer()), json)

internal fun encoderEquipements(equipements: Set<Equipement>?): String? =
    equipements?.let { valeurs ->
        encoderTextes(valeurs.map(Equipement::name).sorted())
    }

internal fun decoderEquipements(json: String?): Set<Equipement>? =
    json?.let { source ->
        decoderTextes(source).map(Equipement::valueOf).toSet()
    }

internal fun encoderAccords(accords: List<String>): String = encoderTextes(accords)

internal fun decoderAccords(json: String): List<String> = decoderTextes(json)

internal fun decoderCouleurVin(valeur: String): CouleurVin =
    CouleurVin.valueOf(valeur)
