package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.database.dao.BoissonDao
import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.database.entity.RecetteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Table recette en mémoire qui réémet à chaque écriture, comme Room */
class FauxRecetteDao : RecetteDao {
    val lignes = MutableStateFlow<Map<String, RecetteEntity>>(emptyMap())

    override fun observerParId(id: String): Flow<RecetteEntity?> = lignes.map { it[id] }

    override suspend fun parCategorie(categorie: String) = lignes.value.values.filter { it.categorie == categorie }

    override suspend fun enregistrer(recette: RecetteEntity) = lignes.update { it + (recette.id to recette) }
}

/** Table boisson en mémoire qui réémet à chaque écriture, comme Room */
class FauxBoissonDao : BoissonDao {
    val lignes = MutableStateFlow<Map<String, BoissonEntity>>(emptyMap())

    override fun observerParId(id: String): Flow<BoissonEntity?> = lignes.map { it[id] }

    override suspend fun enregistrer(boisson: BoissonEntity) = lignes.update { it + (boisson.id to boisson) }
}
