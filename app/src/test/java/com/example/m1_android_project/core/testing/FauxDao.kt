package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.database.dao.BoissonDao
import com.example.m1_android_project.core.database.dao.CarteDuJourDao
import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.database.entity.CarteDuJourEntity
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

    override suspend fun parCategories(categories: List<String>) = lignes.value.values.filter { it.categorie in categories }

    override suspend fun enregistrer(recette: RecetteEntity) = lignes.update { it + (recette.id to recette) }
}

/** Table boisson en mémoire qui réémet à chaque écriture, comme Room */
class FauxBoissonDao : BoissonDao {
    val lignes = MutableStateFlow<Map<String, BoissonEntity>>(emptyMap())

    override fun observerParId(id: String): Flow<BoissonEntity?> = lignes.map { it[id] }

    override suspend fun enregistrer(boisson: BoissonEntity) = lignes.update { it + (boisson.id to boisson) }
}

/** Table carte_du_jour en mémoire, les dates ISO comparées comme du texte */
class FauxCarteDuJourDao : CarteDuJourDao {
    val lignes = MutableStateFlow<Map<String, CarteDuJourEntity>>(emptyMap())

    override suspend fun duJour(date: String): CarteDuJourEntity? = lignes.value[date]

    override suspend fun platsDepuis(depuis: String): List<String> = lignes.value.values.filter { it.date >= depuis }.map { it.platId }

    override suspend fun enregistrer(carte: CarteDuJourEntity) = lignes.update { it + (carte.date to carte) }

    override suspend fun oublierAvant(avant: String) = lignes.update { cartes -> cartes.filterKeys { it >= avant } }
}
