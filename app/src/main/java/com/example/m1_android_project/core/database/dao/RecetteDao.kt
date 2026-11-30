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

    @Upsert
    suspend fun enregistrer(recette: RecetteEntity)
}
