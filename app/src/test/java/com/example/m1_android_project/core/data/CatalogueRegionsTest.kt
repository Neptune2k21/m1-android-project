package com.example.m1_android_project.core.data

import java.io.File
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.*
import org.junit.Test

class CatalogueRegionsTest {
    private val asset = File("src/main/assets/regions.json").readText()

    @Test fun catalogueCompletEtSansDoublons() {
        val pays = decoderCatalogueRegions(asset)
        assertEquals(63, pays.size)
        assertEquals(63, pays.map { it.code }.toSet().size)
        assertEquals(63, pays.map { it.paysApi }.toSet().size)
        assertEquals(setOf("Europe", "Asie", "Afrique", "Amérique", "Océanie"), pays.map { it.region }.toSet())
        assertEquals("France", pays.first { it.code == "FR" }.nom)
    }

    @Test fun chaquePlatEmblematiqueVientDuPaysCorrespondant() {
        val collecte = File("../countries-with-meals.tmp.json").readText().trimStart('\uFEFF')
        val candidats = kotlinx.serialization.json.Json.parseToJsonElement(collecte).jsonObject["valid"]!!.jsonArray
        val idsParPays = candidats.associate { entree ->
            val objet = entree.jsonObject
            objet["mealDbCountry"]!!.jsonPrimitive.content to objet["meals"]!!.jsonArray
                .map { it.jsonObject["id"]!!.jsonPrimitive.content }.toSet()
        }
        decoderCatalogueRegions(asset).forEach { pays ->
            assertTrue(pays.paysApi, pays.platId.removePrefix("mealdb:") in idsParPays[pays.paysApi].orEmpty())
        }
    }

    @Test fun tousLesPaysApiOntUnCodePourLeFiltreLocal() {
        decoderCatalogueRegions(asset).forEach { pays ->
            assertEquals(pays.paysApi, pays.code,
                com.example.m1_android_project.core.network.mealdb.CodesPays.code(pays.paysApi))
        }
    }

    @Test fun refuseDoublonEtChampVide() {
        val un = asset.substringAfter("[").substringBefore("},") + "}"
        assertThrows(IllegalArgumentException::class.java) {
            decoderCatalogueRegions(asset.replaceFirst("[", "[$un,"))
        }
        assertThrows(IllegalArgumentException::class.java) { decoderCatalogueRegions("[]") }
    }
}
