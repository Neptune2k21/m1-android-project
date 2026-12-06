package com.example.m1_android_project.core.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock

/** L'heure du téléphone, remplacée dans les tests pour passer au lendemain */
@Module
@InstallIn(SingletonComponent::class)
object HorlogeModule {
    @Provides
    fun horloge(): Clock = Clock.systemDefaultZone()
}
