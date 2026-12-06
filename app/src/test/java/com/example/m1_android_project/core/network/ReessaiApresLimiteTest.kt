package com.example.m1_android_project.core.network

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test

class ReessaiApresLimiteTest {

    private val attentes = mutableListOf<Long>()
    private val reponses = ArrayDeque<Pair<Int, String?>>()
    private var appels = 0

    // Répond dans l'ordre : un code et son Retry-After
    private val serveur = Interceptor { chaine ->
        appels++
        val (code, delai) = reponses.removeFirst()
        Response.Builder()
            .request(chaine.request())
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("enregistré")
            .apply { if (delai != null) header("Retry-After", delai) }
            .body("{}".toResponseBody("application/json".toMediaType()))
            .build()
    }
    private val client = OkHttpClient.Builder().addInterceptor(ReessaiApresLimite { attentes += it }).addInterceptor(serveur).build()

    @Test
    fun `attend le delai demande puis reessaie`() {
        reponses += listOf(429 to "1", 200 to null)

        assertEquals(200, appeler())
        assertEquals(listOf(1_000L), attentes)
    }

    @Test
    fun `abandonne apres deux reessais`() {
        reponses += listOf(429 to "2", 429 to "2", 429 to "2")

        assertEquals(429, appeler())
        assertEquals(3, appels)
        assertEquals(listOf(2_000L, 2_000L), attentes)
    }

    @Test
    fun `plafonne un delai trop long et suppose une seconde sans delai`() {
        reponses += listOf(429 to "120", 429 to null, 200 to null)

        assertEquals(200, appeler())
        assertEquals(listOf(3_000L, 1_000L), attentes)
    }

    @Test
    fun `une autre erreur ne se reessaie pas`() {
        reponses += listOf(500 to "1")

        assertEquals(500, appeler())
        assertEquals(emptyList<Long>(), attentes)
    }

    private fun appeler(): Int = client.newCall(Request.Builder().url("https://exemple.test/").build()).execute().use { it.code }
}
