package com.example.m1_android_project.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.DeleteColumn
import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec
import com.example.m1_android_project.core.database.dao.BoissonDao
import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.database.entity.RecetteEntity

@Database(
    entities = [RecetteEntity::class, BoissonEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2, spec = TableDatabase.SansMaterielNiDuree::class)],
)
abstract class TableDatabase : RoomDatabase() {
    abstract fun recetteDao(): RecetteDao

    abstract fun boissonDao(): BoissonDao

    /** Le matériel et les durées se lisent dans les étapes à l'affichage */
    @DeleteColumn.Entries(
        DeleteColumn(tableName = "recette", columnName = "materiel"),
        DeleteColumn(tableName = "recette", columnName = "dureeMinutes"),
    )
    class SansMaterielNiDuree : AutoMigrationSpec
}
