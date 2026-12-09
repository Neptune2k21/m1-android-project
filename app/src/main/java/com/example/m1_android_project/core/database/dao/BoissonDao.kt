package com.example.m1_android_project.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.m1_android_project.core.database.entity.BoissonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BoissonDao {
    @Query("SELECT * FROM boisson WHERE id = :id")
    fun observerParId(id: String): Flow<BoissonEntity?>

    @Query("SELECT * FROM boisson WHERE id IN (:ids)")
    fun observerParIds(ids: List<String>): Flow<List<BoissonEntity>>

    @Upsert
    suspend fun enregistrer(boisson: BoissonEntity)
}
