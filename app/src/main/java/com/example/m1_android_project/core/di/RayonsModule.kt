package com.example.m1_android_project.core.di

import android.content.Context
import com.example.m1_android_project.core.model.ReglesRayons
import com.example.m1_android_project.core.model.lireReglesRayons
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RayonsModule {

    @Provides
    @Singleton
    fun provideReglesRayons(@ApplicationContext context: Context): ReglesRayons =
        context.assets.open("rayons.json").bufferedReader().use { lireReglesRayons(it.readText()) }
}
