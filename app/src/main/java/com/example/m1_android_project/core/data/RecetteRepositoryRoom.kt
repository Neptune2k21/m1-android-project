package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.mapper.toDomainOuNull
import com.example.m1_android_project.core.database.mapper.toEntity
import com.example.m1_android_project.core.di.IoDispatcher
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.mealdb.MealDbDataSource
import com.example.m1_android_project.core.state.UiState
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Room fait foi ->TheMealDB ne fait que le mettre à jour */
@Singleton
class RecetteRepositoryRoom @Inject constructor(
    private val dao: RecetteDao,
    private val source: MealDbDataSource,
    @IoDispatcher private val io: CoroutineDispatcher,
) : RecetteRepository {

    override fun observerRecette(id: String): Flow<UiState<Recette>> =
        cachedResource(
            cache = dao.observerParId(id).map { it?.toDomainOuNull() },
            telecharger = { source.fiche(id) },
            enregistrer = { dao.enregistrer(it.toEntity(System.currentTimeMillis())) },
        ).flowOn(io)

    override fun observerEnCache(ids: List<String>): Flow<List<Recette>> =
        dao.observerParIds(ids).map { lignes ->
            lignes.mapNotNull { it.toDomainOuNull() }
        }.flowOn(io)

    override suspend fun rechercher(nom: String): ResultatApi<List<Recette>> =
        withContext(io) { source.chercher(nom) }
}
