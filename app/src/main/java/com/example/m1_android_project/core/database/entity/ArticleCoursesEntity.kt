package com.example.m1_android_project.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Quantité pour les portions de base de la recette ; le rayon se déduit du nom à l'affichage */
@Entity(
    tableName = "article_courses",
    foreignKeys = [
        ForeignKey(
            entity = PlatCoursesEntity::class,
            parentColumns = ["recetteId"],
            childColumns = ["recetteId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recetteId")],
)
data class ArticleCoursesEntity(
    /** Croissant : l'ordre des id est l'ordre d'ajout */
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recetteId: String,
    val nom: String,
    /** Nombre décimal en texte, null sans quantité chiffrée */
    val valeur: String?,
    val unite: String?,
    /** Quantité en toutes lettres, « to taste » */
    val texte: String?,
    val coche: Boolean,
)
