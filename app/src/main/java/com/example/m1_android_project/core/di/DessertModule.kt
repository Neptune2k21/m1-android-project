package com.example.m1_android_project.core.di

import com.example.m1_android_project.core.data.DessertRepository
import com.example.m1_android_project.core.data.FauxDessertRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object DessertModule {
    // Le faux en attendant l'implémentation de #45
    @Provides
    fun dessert(): DessertRepository = FauxDessertRepository()
}
