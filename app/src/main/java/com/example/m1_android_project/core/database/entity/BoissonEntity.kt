package com.example.m1_android_project.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "boisson")
data class BoissonEntity(
    @PrimaryKey val id: String,
    val nom: String,
    val photoUrl: String?,
    val type: String,
    val contientAlcool: Boolean,
    @ColumnInfo(name = "ingredients") val ingredientsJson: String?,
    @ColumnInfo(name = "etapes") val etapesJson: String?,
    val verre: String?,
    val cepage: String?,
    val couleur: String?,
    val profilGustatif: String?,
    @ColumnInfo(name = "accords") val accordsJson: String?,
    val temperatureServiceCelsius: Int?,
    val dateMiseEnCacheEpochMillis: Long,
)
