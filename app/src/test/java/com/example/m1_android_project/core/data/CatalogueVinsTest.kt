package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.CouleurVin
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class CatalogueVinsTest {
    private fun asset() = File("src/main/assets/vins.json").readText()

    @Test fun assetCompletAvecIdentifiantsUniques() {
        val vins = decoderCatalogueVins(asset())
        assertEquals(20, vins.size)
        assertEquals(vins.size, vins.map { it.id }.toSet().size)
        assertEquals(CouleurVin.entries.toSet(), vins.map { it.couleur }.toSet())
        assertTrue(vins.all { it.temperatureServiceCelsius in 6..18 })
        assertEquals("Merlot", vins.first { it.id == "vin:merlot" }.cepage)
    }

    @Test fun chaqueVinPossedeUnePhotoLocaleDecodable() {
        val photos = decoderCatalogueVins(asset()).map { requireNotNull(it.photoUrl) }.toSet()
        assertEquals(4, photos.size)
        photos.forEach { uri ->
            assertTrue(uri.startsWith("file:///android_asset/"))
            val fichier = File("src/main/assets", uri.removePrefix("file:///android_asset/"))
            assertTrue("Photo absente : $uri", fichier.isFile)
            val image = javax.imageio.ImageIO.read(fichier)
            assertNotNull("Photo illisible : $uri", image)
            assertTrue(image.width >= 600 && image.height >= 600)
            assertTrue("Photo trop volumineuse : $uri", fichier.length() < 500_000)
        }
    }

    @Test fun refuseDoublonsEtCatalogueVide() {
        val entree = asset().substringAfter("[").substringBeforeLast("]").trim()
        val premiere = entree.substringBefore("},") + "}"
        assertThrows(IllegalArgumentException::class.java) { decoderCatalogueVins("[$premiere,$premiere]") }
        assertThrows(IllegalArgumentException::class.java) { decoderCatalogueVins("[]") }
    }

    @Test fun refuseTemperatureAbsenteCouleurInconnueEtChampVide() {
        listOf(
            asset().replace(Regex("\"temperatureServiceCelsius\":\\s*16,?"), ""),
            asset().replace("\"Rouge\"", "\"Inconnue\""),
            asset().replace("\"Merlot\"", "\"\""),
        ).forEach { invalide -> assertTrue(runCatching { decoderCatalogueVins(invalide) }.isFailure) }
    }
}
