package com.example.m1_android_project.core.data

import app.cash.turbine.test
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CachedResourceTest {

    private val cache = MutableStateFlow<String?>(null)
    private var reseau = CompletableDeferred<ResultatApi<String?>>()
    private var telechargements = 0

    private val ressource = cachedResource(
        cache = cache,
        telecharger = {
            telechargements++
            reseau.await()
        },
        enregistrer = { cache.value = it },
    )

    @Test
    fun `sans cache on attend le reseau`() = runTest {
        ressource.test {
            assertEquals(UiState.Chargement, awaitItem())
            reseau.complete(ResultatApi.Succes("fraiche"))
            assertEquals(UiState.Contenu("fraiche"), awaitItem())
        }
    }

    @Test
    fun `le cache s'affiche tout de suite puis le reseau le remplace`() = runTest {
        cache.value = "ancienne"

        ressource.test {
            assertEquals(UiState.Contenu("ancienne"), awaitItem())
            reseau.complete(ResultatApi.Succes("fraiche"))
            assertEquals(UiState.Contenu("fraiche"), awaitItem())
        }
    }

    @Test
    fun `un echec garde le cache avec son erreur`() = runTest {
        cache.value = "ancienne"

        ressource.test {
            assertEquals(UiState.Contenu("ancienne"), awaitItem())
            reseau.complete(ResultatApi.Echec(AppError.HorsLigne))
            assertEquals(UiState.Contenu("ancienne", AppError.HorsLigne), awaitItem())
        }
    }

    @Test
    fun `un echec sans cache devient une erreur`() = runTest {
        ressource.test {
            assertEquals(UiState.Chargement, awaitItem())
            reseau.complete(ResultatApi.Echec(AppError.DelaiDepasse))
            assertEquals(UiState.Erreur(AppError.DelaiDepasse), awaitItem())
        }
    }

    @Test
    fun `une fiche inconnue de la source est introuvable sans cache`() = runTest {
        ressource.test {
            assertEquals(UiState.Chargement, awaitItem())
            reseau.complete(ResultatApi.Succes(null))
            assertEquals(UiState.Erreur(AppError.Introuvable), awaitItem())
        }
    }

    @Test
    fun `une fiche retiree de la source reste lisible depuis le cache`() = runTest {
        cache.value = "ancienne"

        ressource.test {
            assertEquals(UiState.Contenu("ancienne"), awaitItem())
            reseau.complete(ResultatApi.Succes(null))
            expectNoEvents()
        }
    }

    @Test
    fun `reessayer relance le telechargement`() = runTest {
        ressource.test {
            assertEquals(UiState.Chargement, awaitItem())
            reseau.complete(ResultatApi.Echec(AppError.HorsLigne))
            assertEquals(UiState.Erreur(AppError.HorsLigne), awaitItem())
        }
        reseau = CompletableDeferred()

        ressource.test {
            assertEquals(UiState.Chargement, awaitItem())
            reseau.complete(ResultatApi.Succes("fraiche"))
            assertEquals(UiState.Contenu("fraiche"), awaitItem())
        }
        assertEquals(2, telechargements)
    }
}
