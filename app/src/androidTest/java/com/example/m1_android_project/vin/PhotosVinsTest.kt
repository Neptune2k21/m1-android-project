package com.example.m1_android_project.vin

import androidx.test.platform.app.InstrumentationRegistry
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.example.m1_android_project.core.data.decoderCatalogueVins
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotosVinsTest {
    @Test fun coilChargeLesQuatrePhotosEmbarquees() = runBlocking {
        val contexte = InstrumentationRegistry.getInstrumentation().targetContext
        val catalogue = contexte.assets.open("vins.json").bufferedReader().use { it.readText() }
        val chargeur = ImageLoader.Builder(contexte).build()
        try {
            decoderCatalogueVins(catalogue).map { requireNotNull(it.photoUrl) }.distinct().forEach { uri ->
                val resultat = chargeur.execute(ImageRequest.Builder(contexte).data(uri).size(960, 600).build())
                assertTrue("Coil ne charge pas $uri : $resultat", resultat is SuccessResult)
            }
        } finally {
            chargeur.shutdown()
        }
    }
}
