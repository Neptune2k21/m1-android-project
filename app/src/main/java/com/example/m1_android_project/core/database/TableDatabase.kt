package com.example.m1_android_project.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.m1_android_project.core.database.dao.BoissonDao
import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.database.entity.RecetteEntity

@Database(
    entities = [RecetteEntity::class, BoissonEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class TableDatabase : RoomDatabase() {
    abstract fun recetteDao(): RecetteDao

    abstract fun boissonDao(): BoissonDao
}
