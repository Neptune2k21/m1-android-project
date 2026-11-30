package com.example.m1_android_project.core.database.mapper

import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.database.entity.FicheEntity
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.CouleurVin

fun Recette.toEntity(dateMiseEnCacheEpochMillis: Long): FicheEntity =
    FicheEntity(
        id = id,
        nom = nom,
        photoUrl = photoUrl,
        pays = pays,
        origineCulinaire = origineCulinaire,
        categorie = categorie,
        portionsBase = portionsBase,
        ingredientsJson = encoderIngredients(ingredients),
        etapesJson = encoderTextes(etapes),
        materielJson = encoderEquipements(materiel),
        dureeMinutes = dureeMinutes,
        dateMiseEnCacheEpochMillis = dateMiseEnCacheEpochMillis,
    )

fun FicheEntity.toDomain(): Recette =
    Recette(
        id = id,
        nom = nom,
        ingredients = decoderIngredients(ingredientsJson),
        etapes = decoderTextes(etapesJson),
        photoUrl = photoUrl,
        pays = pays,
        origineCulinaire = origineCulinaire,
        categorie = categorie,
        portionsBase = portionsBase,
        materiel = decoderEquipements(materielJson),
        dureeMinutes = dureeMinutes,
    )

fun Cocktail.toEntity(dateMiseEnCacheEpochMillis: Long): BoissonEntity =
    BoissonEntity(
        id = id,
        nom = nom,
        photoUrl = photoUrl,
        type = TYPE_COCKTAIL,
        contientAlcool = contientAlcool,
        ingredientsJson = encoderIngredients(ingredients),
        etapesJson = encoderTextes(etapes),
        verre = verre,
        cepage = null,
        couleur = null,
        profilGustatif = null,
        accordsJson = null,
        temperatureServiceCelsius = null,
        dateMiseEnCacheEpochMillis = dateMiseEnCacheEpochMillis,
    )

fun Vin.toEntity(dateMiseEnCacheEpochMillis: Long): BoissonEntity =
    BoissonEntity(
        id = id,
        nom = nom,
        photoUrl = photoUrl,
        type = TYPE_VIN,
        contientAlcool = true,
        ingredientsJson = null,
        etapesJson = null,
        verre = null,
        cepage = cepage,
        couleur = couleur.name,
        profilGustatif = profilGustatif,
        accordsJson = encoderAccords(accords),
        temperatureServiceCelsius = temperatureServiceCelsius,
        dateMiseEnCacheEpochMillis = dateMiseEnCacheEpochMillis,
    )

fun BoissonEntity.toDomain(): com.example.m1_android_project.core.model.Boisson =
    when (type) {
        TYPE_COCKTAIL -> Cocktail(
            id = id,
            nom = nom,
            contientAlcool = contientAlcool,
            ingredients = decoderIngredients(requireNotNull(ingredientsJson)),
            etapes = decoderTextes(requireNotNull(etapesJson)),
            photoUrl = photoUrl,
            verre = verre,
        )
        TYPE_VIN -> Vin(
            id = id,
            nom = nom,
            cepage = requireNotNull(cepage),
            couleur = decoderCouleurVin(requireNotNull(couleur)),
            profilGustatif = requireNotNull(profilGustatif),
            accords = decoderAccords(requireNotNull(accordsJson)),
            photoUrl = photoUrl,
            temperatureServiceCelsius = temperatureServiceCelsius,
        )
        else -> error("Type de boisson de stockage inconnu: $type")
    }

private const val TYPE_COCKTAIL = "COCKTAIL"
private const val TYPE_VIN = "VIN"
