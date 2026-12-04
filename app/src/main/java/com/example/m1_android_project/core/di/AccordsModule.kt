package com.example.m1_android_project.core.di

import android.content.Context
import com.example.m1_android_project.core.data.AccordsRepository
import com.example.m1_android_project.core.data.AccordsRepositoryAsset
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
object AccordsModule {
    @Provides
    @Singleton
    fun accords(@ApplicationContext contexte: Context, @IoDispatcher io: CoroutineDispatcher): AccordsRepository =
        AccordsRepositoryAsset(
            { contexte.assets.open("accords.json").bufferedReader(Charsets.UTF_8).use { it.readText() } },
            io,
        )
}
