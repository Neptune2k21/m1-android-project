package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.dao.CacheDao
import com.example.m1_android_project.core.di.IoDispatcher
import java.time.Clock
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Une fiche consultée reste 30 jours, sans limite tant qu'un favori, un menu, la carte du jour ou les courses la citent */
@Singleton
class NettoyageCache @Inject constructor(
    private val dao: CacheDao,
    private val horloge: Clock,
    @IoDispatcher private val io: CoroutineDispatcher,
) {
    /** Rend le nombre de fiches oubliées */
    suspend fun nettoyer(): Int = withContext(io) {
        val avant = horloge.millis() - DUREE.toMillis()
        dao.oublierRecettesAvant(avant) + dao.oublierBoissonsAvant(avant)
    }

    private companion object {
        val DUREE: Duration = Duration.ofDays(30)
    }
}
