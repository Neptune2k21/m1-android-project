package com.example.m1_android_project.core.di

import android.content.Context
import androidx.room.Room
import com.example.m1_android_project.core.database.TableDatabase
import com.example.m1_android_project.core.database.dao.BoissonDao
import com.example.m1_android_project.core.database.dao.CacheDao
import com.example.m1_android_project.core.database.dao.CarteDuJourDao
import com.example.m1_android_project.core.database.dao.CoursesDao
import com.example.m1_android_project.core.database.dao.FavorisDao
import com.example.m1_android_project.core.database.dao.MenuDao
import com.example.m1_android_project.core.database.dao.RecetteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideTableDatabase(@ApplicationContext context: Context): TableDatabase =
        Room.databaseBuilder(context, TableDatabase::class.java, DATABASE_NAME)
            .build()

    @Provides
    fun provideRecetteDao(database: TableDatabase): RecetteDao = database.recetteDao()

    @Provides
    fun provideBoissonDao(database: TableDatabase): BoissonDao = database.boissonDao()

    @Provides
    fun provideCarteDuJourDao(database: TableDatabase): CarteDuJourDao = database.carteDuJourDao()

    @Provides
    fun provideCoursesDao(database: TableDatabase): CoursesDao = database.coursesDao()

    @Provides
    fun provideFavorisDao(database: TableDatabase): FavorisDao = database.favorisDao()

    @Provides
    fun provideMenuDao(database: TableDatabase): MenuDao = database.menuDao()

    @Provides
    fun provideCacheDao(database: TableDatabase): CacheDao = database.cacheDao()

    private const val DATABASE_NAME = "table.db"
}
