package com.example.m1_android_project.core.di

import com.example.m1_android_project.core.data.BoissonRepositoryImpl
import com.example.m1_android_project.core.data.CocktailsExplorerRepository
import com.example.m1_android_project.core.data.ExplorerRepository
import com.example.m1_android_project.core.data.ExplorerRepositoryMealDb
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ExplorerModule {
    @Binds abstract fun explorer(impl: ExplorerRepositoryMealDb): ExplorerRepository
    @Binds abstract fun cocktails(impl: BoissonRepositoryImpl): CocktailsExplorerRepository
}
