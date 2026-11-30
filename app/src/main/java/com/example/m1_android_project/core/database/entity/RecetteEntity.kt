package com.example.m1_android_project.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recette")
data class RecetteEntity(
    @PrimaryKey val id: String,
    val nom: String,
    val photoUrl: String?,
    val pays: String?,
    val origineCulinaire: String?,
    val categorie: String?,
    val portionsBase: Int,
    @ColumnInfo(name = "ingredients") val ingredientsJson: String,
    @ColumnInfo(name = "etapes") val etapesJson: String,
    val materielJson: String?,
    val dureeMinutes: Int?,
    @ColumnInfo(name = "dateMiseEnCacheEpochMillis") val dateMiseEnCacheEpochMillis: Long,
)
