package com.example.m1_android_project.core.di

import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.ProfilRepositoryEnMemoire
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfilModule {

    // À remplacer par l'implémentation DataStore stp
    @Binds
    abstract fun profilRepository(impl: ProfilRepositoryEnMemoire): ProfilRepository
}
