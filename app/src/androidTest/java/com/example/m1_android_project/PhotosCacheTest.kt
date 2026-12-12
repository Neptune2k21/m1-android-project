package com.example.m1_android_project

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Les tests tournent sur HiltTestApplication ->le chargeur se construit à part */
@RunWith(AndroidJUnit4::class)
class PhotosCacheTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun le_cache_disque_des_photos_a_une_taille_fixe() {
        val cache = requireNotNull(TableApplication().newImageLoader(context).diskCache)

        assertEquals(100L * 1024 * 1024, cache.maxSize)
        assertEquals(context.cacheDir.resolve("image_cache").absolutePath, cache.directory.toString())
    }
}
