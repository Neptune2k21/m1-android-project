package com.example.m1_android_project.core.database.entity

import androidx.room.Entity

@Entity(tableName = "favori", primaryKeys = ["type", "id"])
data class FavoriEntity(
    val type: String,
    val id: String,
    val dateAjoutEpochMillis: Long,
)
