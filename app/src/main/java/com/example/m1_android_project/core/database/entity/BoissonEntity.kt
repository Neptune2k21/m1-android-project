package com.example.m1_android_project.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "boisson")
data class BoissonEntity(
    @PrimaryKey val id: String,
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
