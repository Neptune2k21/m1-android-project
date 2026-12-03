package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Vin
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Une seule lecture réussie par instance ; un échec ne bloque pas une nouvelle tentative. */
class VinRepositoryAsset(
    private val lireAsset: () -> String,
    private val io: CoroutineDispatcher,
) : VinRepository {
    private val verrou = Mutex()
    private var cache: List<Vin>? = null

    override suspend fun catalogue(): List<Vin> = withContext(io) {
        verrou.withLock {
            cache ?: decoderCatalogueVins(lireAsset()).also { cache = it }
        }
    }
}
