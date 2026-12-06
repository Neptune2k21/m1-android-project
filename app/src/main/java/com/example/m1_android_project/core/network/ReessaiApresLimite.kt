package com.example.m1_android_project.core.network

import okhttp3.Interceptor
import okhttp3.Response

/** Les API limitent les rafales : un 429 attend le délai demandé, deux fois au plus */
class ReessaiApresLimite(private val attendre: (millis: Long) -> Unit = Thread::sleep) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        var reponse = chain.proceed(chain.request())
        var essais = 0
        while (reponse.code == TROP_DE_REQUETES && essais < ESSAIS_MAX && !chain.call().isCanceled()) {
            val secondes = reponse.header("Retry-After")?.toLongOrNull()?.coerceIn(1, ATTENTE_MAX_SECONDES) ?: 1
            reponse.close()
            attendre(secondes * 1_000)
            essais++
            reponse = chain.proceed(chain.request())
        }
        return reponse
    }

    private companion object {
        const val TROP_DE_REQUETES = 429
        const val ESSAIS_MAX = 2
        const val ATTENTE_MAX_SECONDES = 3L
    }
}
