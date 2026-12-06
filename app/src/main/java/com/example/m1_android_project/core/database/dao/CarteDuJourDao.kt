package com.example.m1_android_project.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.m1_android_project.core.database.entity.CarteDuJourEntity

@Dao
interface CarteDuJourDao {
    @Query("SELECT * FROM carte_du_jour WHERE date = :date")
    suspend fun duJour(date: String): CarteDuJourEntity?

    /** Les plats servis depuis cette date, pour ne pas les reproposer */
    @Query("SELECT platId FROM carte_du_jour WHERE date >= :depuis")
    suspend fun platsDepuis(depuis: String): List<String>

    @Upsert
    suspend fun enregistrer(carte: CarteDuJourEntity)

    @Query("DELETE FROM carte_du_jour WHERE date < :avant")
    suspend fun oublierAvant(avant: String)
}
