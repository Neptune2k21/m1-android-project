package com.example.m1_android_project.core.di

import com.example.m1_android_project.core.data.FavorisRepository
import com.example.m1_android_project.core.data.FavorisRepositoryRoom
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class FavorisModule {
    @Binds
    abstract fun favorisRepository(impl: FavorisRepositoryRoom): FavorisRepository
}
