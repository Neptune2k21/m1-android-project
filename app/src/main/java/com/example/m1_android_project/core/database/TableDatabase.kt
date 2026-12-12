package com.example.m1_android_project.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.DeleteColumn
import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec
import com.example.m1_android_project.core.database.dao.BoissonDao
import com.example.m1_android_project.core.database.dao.CacheDao
import com.example.m1_android_project.core.database.dao.CarteDuJourDao
import com.example.m1_android_project.core.database.dao.CoursesDao
import com.example.m1_android_project.core.database.dao.FavorisDao
import com.example.m1_android_project.core.database.dao.MenuDao
import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.entity.ArticleCoursesEntity
import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.database.entity.CarteDuJourEntity
import com.example.m1_android_project.core.database.entity.FavoriEntity
import com.example.m1_android_project.core.database.entity.MenuElementEntity
import com.example.m1_android_project.core.database.entity.MenuEntity
import com.example.m1_android_project.core.database.entity.PlatCoursesEntity
import com.example.m1_android_project.core.database.entity.RecetteEntity

@Database(
    entities = [
        RecetteEntity::class, BoissonEntity::class, CarteDuJourEntity::class, PlatCoursesEntity::class, ArticleCoursesEntity::class,
        FavoriEntity::class, MenuEntity::class, MenuElementEntity::class,
    ],
    version = 6,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2, spec = TableDatabase.SansMaterielNiDuree::class),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
    ],
)
abstract class TableDatabase : RoomDatabase() {
    abstract fun recetteDao(): RecetteDao

    abstract fun boissonDao(): BoissonDao

    abstract fun carteDuJourDao(): CarteDuJourDao

    abstract fun coursesDao(): CoursesDao

    abstract fun favorisDao(): FavorisDao

    abstract fun menuDao(): MenuDao

    abstract fun cacheDao(): CacheDao

    /** Le matériel et les durées se lisent dans les étapes à l'affichage */
    @DeleteColumn.Entries(
        DeleteColumn(tableName = "recette", columnName = "materiel"),
        DeleteColumn(tableName = "recette", columnName = "dureeMinutes"),
    )
    class SansMaterielNiDuree : AutoMigrationSpec
}
