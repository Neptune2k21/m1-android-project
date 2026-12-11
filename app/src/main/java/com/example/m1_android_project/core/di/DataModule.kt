package com.example.m1_android_project.core.di

import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.BoissonRepositoryRoom
import com.example.m1_android_project.core.data.CarteDuJourRepository
import com.example.m1_android_project.core.data.CarteDuJourRepositoryRoom
import com.example.m1_android_project.core.data.CoursesRepository
import com.example.m1_android_project.core.data.CoursesRepositoryRoom
import com.example.m1_android_project.core.data.DessertRepository
import com.example.m1_android_project.core.data.DessertRepositoryMealDb
import com.example.m1_android_project.core.data.MenuRepository
import com.example.m1_android_project.core.data.MenuRepositoryRoom
import com.example.m1_android_project.core.data.PhotosHorsLigne
import com.example.m1_android_project.core.data.PhotosHorsLigneCoil
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.ProfilRepositoryDataStore
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.data.RecetteRepositoryRoom
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun profilRepository(impl: ProfilRepositoryDataStore): ProfilRepository

    @Binds
    abstract fun recetteRepository(impl: RecetteRepositoryRoom): RecetteRepository

    @Binds
    abstract fun boissonRepository(impl: BoissonRepositoryRoom): BoissonRepository

    @Binds
    abstract fun dessertRepository(impl: DessertRepositoryMealDb): DessertRepository

    @Binds
    abstract fun carteDuJourRepository(impl: CarteDuJourRepositoryRoom): CarteDuJourRepository

    @Binds
    abstract fun coursesRepository(impl: CoursesRepositoryRoom): CoursesRepository

    @Binds
    abstract fun menuRepository(impl: MenuRepositoryRoom): MenuRepository

    @Binds
    abstract fun photosHorsLigne(impl: PhotosHorsLigneCoil): PhotosHorsLigne
}
