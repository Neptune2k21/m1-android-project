package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.dao.FavorisDao
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class FavorisRepositoryRoom @Inject constructor(
    private val dao: FavorisDao,
) : FavorisRepository {
    override fun observer(type: TypeFavori): Flow<List<Favori>> =
        dao.observer(type.stockage).map { favoris ->
            favoris.map { Favori(it.id, it.dateAjoutEpochMillis) }
        }

    override suspend fun basculer(type: TypeFavori, id: String) {
        require(id.contains(':')) { "L'identifiant doit inclure sa source." }
        dao.basculer(type.stockage, id, System.currentTimeMillis())
    }

    private val TypeFavori.stockage: String
        get() = when (this) {
            TypeFavori.Plat -> TYPE_PLAT
            TypeFavori.Boisson -> TYPE_BOISSON
            TypeFavori.Menu -> TYPE_MENU
        }

    private companion object {
        const val TYPE_PLAT = "plat"
        const val TYPE_BOISSON = "boisson"
        const val TYPE_MENU = "menu"
    }
}
