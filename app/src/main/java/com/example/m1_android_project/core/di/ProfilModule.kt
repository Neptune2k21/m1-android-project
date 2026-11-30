package com.example.m1_android_project.core.di

import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.ProfilRepositoryDataStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfilModule {

    @Binds
    abstract fun profilRepository(impl: ProfilRepositoryDataStore): ProfilRepository
}
