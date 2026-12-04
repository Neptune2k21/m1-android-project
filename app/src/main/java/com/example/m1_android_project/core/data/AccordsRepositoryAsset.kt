package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Accords
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Une seule lecture réussie par instance, hors du thread principal. */
class AccordsRepositoryAsset(
    private val lireAsset: () -> String,
    private val io: CoroutineDispatcher,
) : AccordsRepository {
    private val verrou = Mutex()
    private var cache: CatalogueAccords? = null

    override suspend fun accords(recette: Recette, profil: Profil): Accords = withContext(io) {
        val catalogue = verrou.withLock {
            cache ?: decoderCatalogueAccords(lireAsset()).also { cache = it }
        }
        catalogue.accords(recette).pourProfil(profil)
    }
}
