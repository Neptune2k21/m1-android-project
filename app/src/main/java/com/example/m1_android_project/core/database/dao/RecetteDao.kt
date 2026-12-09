package com.example.m1_android_project.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.m1_android_project.core.database.entity.RecetteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetteDao {
    @Query("SELECT * FROM recette WHERE id = :id")
    fun observerParId(id: String): Flow<RecetteEntity?>

    @Query("SELECT * FROM recette WHERE id IN (:ids)")
    fun observerParIds(ids: List<String>): Flow<List<RecetteEntity>>

    @Query("SELECT * FROM recette WHERE categorie = :categorie")
    suspend fun parCategorie(categorie: String): List<RecetteEntity>

    @Query("SELECT * FROM recette WHERE categorie IN (:categories)")
    suspend fun parCategories(categories: List<String>): List<RecetteEntity>

    @Upsert
    suspend fun enregistrer(recette: RecetteEntity)
}
