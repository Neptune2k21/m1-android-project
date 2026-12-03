package com.example.m1_android_project.core.di

import android.content.Context
import com.example.m1_android_project.core.model.ReglesRegimes
import com.example.m1_android_project.core.model.lireReglesRegimes
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RegimesModule {

    @Provides
    @Singleton
    fun provideReglesRegimes(@ApplicationContext context: Context): ReglesRegimes =
        context.assets.open("regimes.json").bufferedReader().use { lireReglesRegimes(it.readText()) }
}
