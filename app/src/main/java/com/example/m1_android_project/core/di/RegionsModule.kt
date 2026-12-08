package com.example.m1_android_project.core.di

import android.content.Context
import com.example.m1_android_project.core.data.RegionsRepository
import com.example.m1_android_project.core.data.RegionsRepositoryAsset
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
object RegionsModule {
    @Provides
    @Singleton
    fun regions(@ApplicationContext contexte: Context, @IoDispatcher io: CoroutineDispatcher): RegionsRepository =
        RegionsRepositoryAsset(
            { contexte.assets.open("regions.json").bufferedReader(Charsets.UTF_8).use { it.readText() } },
            io,
        )
}
