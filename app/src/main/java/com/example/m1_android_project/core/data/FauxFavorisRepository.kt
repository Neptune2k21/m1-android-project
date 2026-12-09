package com.example.m1_android_project.core.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FauxFavorisRepository : FavorisRepository {
    private val verrou = Mutex()
    private val elements = MutableStateFlow<Map<TypeFavori, List<Favori>>>(emptyMap())

    override fun observer(type: TypeFavori): Flow<List<Favori>> =
        elements.map { it[type].orEmpty() }

    override suspend fun basculer(type: TypeFavori, id: String) = verrou.withLock {
        require(id.contains(':')) { "L'identifiant doit inclure sa source." }
        val existants = elements.value[type].orEmpty()
        val nouveaux = if (existants.any { it.id == id }) {
            existants.filterNot { it.id == id }
        } else {
            existants + Favori(id, System.currentTimeMillis())
        }
        elements.value = elements.value + (type to nouveaux)
    }
}
