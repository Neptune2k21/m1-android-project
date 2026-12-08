package com.example.m1_android_project.core.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class RegionsRepositoryAsset(
    private val lireAsset: () -> String,
    private val io: CoroutineDispatcher,
) : RegionsRepository {
    private val verrou = Mutex()
    private var cache: List<PaysCarte>? = null

    override suspend fun pays(): List<PaysCarte> = withContext(io) {
        verrou.withLock {
            cache ?: decoderCatalogueRegions(lireAsset()).also { cache = it }
        }
    }
}
