package com.example.m1_android_project.core.database.dao

import androidx.room.Dao
import androidx.room.Query

/** Oublie les fiches trop anciennes, sauf celles qu'un favori, un menu, la carte du jour ou les courses citent */
@Dao
interface CacheDao {
    // NOT IN rejette tout si la sous-requête rend un NULL
    @Query(
        """
        DELETE FROM recette WHERE dateMiseEnCacheEpochMillis < :avant
        AND id NOT IN (SELECT id FROM favori)
        AND id NOT IN (SELECT elementId FROM menu_element)
        AND id NOT IN (SELECT platId FROM carte_du_jour)
        AND id NOT IN (SELECT dessertId FROM carte_du_jour WHERE dessertId IS NOT NULL)
        AND id NOT IN (SELECT recetteId FROM plat_courses)
        """,
    )
    suspend fun oublierRecettesAvant(avant: Long): Int

    @Query(
        """
        DELETE FROM boisson WHERE dateMiseEnCacheEpochMillis < :avant
        AND id NOT IN (SELECT id FROM favori)
        AND id NOT IN (SELECT elementId FROM menu_element)
        AND id NOT IN (SELECT verreId FROM carte_du_jour WHERE verreId IS NOT NULL)
        """,
    )
    suspend fun oublierBoissonsAvant(avant: Long): Int
}
