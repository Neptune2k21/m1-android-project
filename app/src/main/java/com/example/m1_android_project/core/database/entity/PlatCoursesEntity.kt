package com.example.m1_android_project.core.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

/** Un plat ajouté aux courses, une seule fois : le rajouter le remplace */
@Entity(tableName = "plat_courses")
data class PlatCoursesEntity(
    @PrimaryKey val recetteId: String,
    val nom: String,
    val photoUrl: String?,
    val portionsBase: Int,
    val portions: Int,
    val ajouteLe: Long,
    /** Null pour un plat ajouté seul */
    val menuId: Long? = null,
)

data class PlatAvecArticles(
    @Embedded val plat: PlatCoursesEntity,
    @Relation(parentColumn = "recetteId", entityColumn = "recetteId")
    val articles: List<ArticleCoursesEntity>,
)
