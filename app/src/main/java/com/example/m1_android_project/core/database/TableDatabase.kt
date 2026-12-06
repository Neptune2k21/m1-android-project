package com.example.m1_android_project.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.DeleteColumn
import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec
import com.example.m1_android_project.core.database.dao.BoissonDao
import com.example.m1_android_project.core.database.dao.CarteDuJourDao
import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.database.entity.CarteDuJourEntity
import com.example.m1_android_project.core.database.entity.RecetteEntity

@Database(
    entities = [RecetteEntity::class, BoissonEntity::class, CarteDuJourEntity::class],
    version = 3,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2, spec = TableDatabase.SansMaterielNiDuree::class),
        AutoMigration(from = 2, to = 3),
    ],
)
abstract class TableDatabase : RoomDatabase() {
    abstract fun recetteDao(): RecetteDao

    abstract fun boissonDao(): BoissonDao

    abstract fun carteDuJourDao(): CarteDuJourDao

    /** Le matériel et les durées se lisent dans les étapes à l'affichage */
    @DeleteColumn.Entries(
        DeleteColumn(tableName = "recette", columnName = "materiel"),
        DeleteColumn(tableName = "recette", columnName = "dureeMinutes"),
    )
    class SansMaterielNiDuree : AutoMigrationSpec
}
