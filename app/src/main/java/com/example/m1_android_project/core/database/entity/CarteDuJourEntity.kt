package com.example.m1_android_project.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un tirage par jour ; verre et dessert restent null tant qu'ils n'ont pas pu être choisis */
@Entity(tableName = "carte_du_jour")
data class CarteDuJourEntity(
    /** Date ISO, 2026-12-06 : l'ordre du texte est celui des jours */
    @PrimaryKey val date: String,
    val platId: String,
    val verreId: String?,
    val dessertId: String?,
)
