package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.data.FavorisRepository
import com.example.m1_android_project.core.data.FauxFavorisRepository
import com.example.m1_android_project.core.data.PhotosHorsLigne
import com.example.m1_android_project.core.di.FavorisModule
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [FavorisModule::class])
object FauxFavorisModule {
    @Provides
    @Singleton
    fun favorisRepository(): FavorisRepository = FauxFavorisRepository()

    @Provides
    @Singleton
    fun photosHorsLigne(): PhotosHorsLigne = PhotosHorsLigne { }
}
