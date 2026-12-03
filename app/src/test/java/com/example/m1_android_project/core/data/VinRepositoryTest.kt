package com.example.m1_android_project.core.data

import java.io.File
import java.io.IOException
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class VinRepositoryTest {
    @Test fun catalogueChargeUneSeuleFoisEtRechercheId() = runTest {
        var lectures = 0
        val repository = VinRepositoryAsset(
            { lectures++; File("src/main/assets/vins.json").readText() },
            StandardTestDispatcher(testScheduler),
        )
        assertEquals(20, repository.catalogue().size)
        assertEquals("Merlot", repository.vin("vin:merlot")?.cepage)
        assertNull(repository.vin("vin:absent"))
        assertEquals(1, lectures)
    }

    @Test fun lectureEnEchecPeutEtreReessayee() = runTest {
        var echec = true
        val repository = VinRepositoryAsset(
            { if (echec) throw IOException("asset"); File("src/main/assets/vins.json").readText() },
            StandardTestDispatcher(testScheduler),
        )
        try { repository.catalogue(); fail("échec attendu") } catch (_: IOException) { }
        echec = false
        assertEquals(20, repository.catalogue().size)
    }
}
