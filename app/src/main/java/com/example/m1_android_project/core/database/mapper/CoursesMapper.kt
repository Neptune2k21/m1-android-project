package com.example.m1_android_project.core.database.mapper

import com.example.m1_android_project.core.database.entity.ArticleCoursesEntity
import com.example.m1_android_project.core.database.entity.PlatAvecArticles
import com.example.m1_android_project.core.database.entity.PlatCoursesEntity
import com.example.m1_android_project.core.model.ArticleCourses
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Quantite
import java.math.BigDecimal

fun PlatCourses.toEntity(): PlatCoursesEntity =
    PlatCoursesEntity(recetteId, nom, photoUrl, portionsBase, portions, ajouteLe, menuId)

fun PlatCourses.articlesEntity(): List<ArticleCoursesEntity> = articles.map { it.toEntity(recetteId) }

fun ArticleCourses.toEntity(recetteId: String): ArticleCoursesEntity = ArticleCoursesEntity(
    id = id,
    recetteId = recetteId,
    nom = nom,
    valeur = (quantite as? Quantite.Numerique)?.valeur?.toPlainString(),
    unite = (quantite as? Quantite.Numerique)?.unite,
    texte = (quantite as? Quantite.Libre)?.texte,
    coche = coche,
)

fun PlatAvecArticles.toDomain(): PlatCourses = PlatCourses(
    recetteId = plat.recetteId,
    nom = plat.nom,
    portionsBase = plat.portionsBase,
    portions = plat.portions,
    // Room ne trie pas une relation
    articles = articles.sortedBy { it.id }.map { it.toDomain() },
    photoUrl = plat.photoUrl,
    ajouteLe = plat.ajouteLe,
    menuId = plat.menuId,
)

fun ArticleCoursesEntity.toDomain(): ArticleCourses = ArticleCourses(
    nom = nom,
    quantite = when {
        valeur != null -> Quantite.Numerique(BigDecimal(valeur), unite)
        texte != null -> Quantite.Libre(texte)
        else -> Quantite.NonRenseignee
    },
    coche = coche,
    id = id,
)
