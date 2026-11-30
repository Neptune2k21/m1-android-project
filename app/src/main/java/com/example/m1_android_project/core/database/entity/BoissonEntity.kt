package com.example.m1_android_project.core.database.entity

/**
 * A typed Room view over the common boisson table.
 * Only columns used by one beverage variant are populated.
 */
data class BoissonEntity(
    val id: String,
    val nom: String,
    val photoUrl: String?,
    val type: String,
    val contientAlcool: Boolean,
    val ingredientsJson: String?,
    val etapesJson: String?,
    val verre: String?,
    val cepage: String?,
    val couleur: String?,
    val profilGustatif: String?,
    val accordsJson: String?,
    val temperatureServiceCelsius: Int?,
    val dateMiseEnCacheEpochMillis: Long,
)
