package com.example.m1_android_project.core.data

import kotlinx.coroutines.flow.Flow

enum class TypeFavori { Plat, Boisson, Menu }

data class Favori(val id: String, val dateAjoutMillis: Long)

interface FavorisRepository {
    fun observer(type: TypeFavori): Flow<List<Favori>>
    suspend fun basculer(type: TypeFavori, id: String)
}
