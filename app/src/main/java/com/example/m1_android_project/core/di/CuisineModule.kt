package com.example.m1_android_project.core.di

import com.example.m1_android_project.cuisine.HorlogeCuisine
import com.example.m1_android_project.cuisine.HorlogeCuisineSysteme
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CuisineModule {
    @Binds abstract fun horloge(implementation: HorlogeCuisineSysteme): HorlogeCuisine
}
