package com.example.m1_android_project.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.m1_android_project.core.database.entity.FavoriEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavorisDao {
    @Query("SELECT * FROM favori WHERE type = :type ORDER BY dateAjoutEpochMillis, id")
    fun observer(type: String): Flow<List<FavoriEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favori WHERE type = :type AND id = :id)")
    suspend fun contient(type: String, id: String): Boolean

    @Upsert
    suspend fun enregistrer(favori: FavoriEntity)

    @Query("DELETE FROM favori WHERE type = :type AND id = :id")
    suspend fun retirer(type: String, id: String)

    @Query("SELECT id FROM favori WHERE type = :type")
    suspend fun ids(type: String): List<String>

    @Transaction
    suspend fun basculer(type: String, id: String, dateAjoutEpochMillis: Long) {
        if (contient(type, id)) {
            retirer(type, id)
        } else {
            enregistrer(FavoriEntity(type, id, dateAjoutEpochMillis))
        }
    }
}
