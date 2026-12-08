package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.dao.BoissonDao
import com.example.m1_android_project.core.database.mapper.toDomainOuNull
import com.example.m1_android_project.core.database.mapper.toEntity
import com.example.m1_android_project.core.di.IoDispatcher
import com.example.m1_android_project.core.model.Apercu
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.cocktaildb.CocktailDbDataSource
import com.example.m1_android_project.core.state.UiState
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Room fait foi ->TheCocktailDB ne fait que le mettre à jour */
@Singleton
class BoissonRepositoryRoom @Inject constructor(
    private val dao: BoissonDao,
    private val source: CocktailDbDataSource,
    @IoDispatcher private val io: CoroutineDispatcher,
) : BoissonRepository {

    override fun observerCocktail(id: String): Flow<UiState<Cocktail>> =
        cachedResource(
            cache = dao.observerParId(id).map { it?.toDomainOuNull() as? Cocktail },
            telecharger = { source.fiche(id) },
            enregistrer = { dao.enregistrer(it.toEntity(System.currentTimeMillis())) },
        ).flowOn(io)

    override fun observerEnCache(ids: List<String>): Flow<List<Cocktail>> =
        dao.observerParIds(ids).map { lignes ->
            lignes.mapNotNull { it.toDomainOuNull() as? Cocktail }
        }.flowOn(io)

    override suspend fun rechercherCocktails(nom: String): ResultatApi<List<Cocktail>> =
        withContext(io) { source.chercher(nom) }

    override suspend fun listerCocktails(avecAlcool: Boolean): ResultatApi<List<Apercu>> =
        withContext(io) { source.parAlcool(avecAlcool) }
}
