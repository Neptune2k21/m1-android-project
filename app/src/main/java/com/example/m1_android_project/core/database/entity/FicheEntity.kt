package com.example.m1_android_project.core.database.entity

/**
 * Serialized lists keep their order and are mapped to the domain model by
 * pure Kotlin code outside the Room entity.
 */
data class FicheEntity(
    val id: String,
    val nom: String,
    val photoUrl: String?,
    val pays: String?,
    val origineCulinaire: String?,
    val categorie: String?,
    val portionsBase: Int,
    val ingredientsJson: String,
    val etapesJson: String,
    val materielJson: String?,
    val dureeMinutes: Int?,
    val dateMiseEnCacheEpochMillis: Long,
)
