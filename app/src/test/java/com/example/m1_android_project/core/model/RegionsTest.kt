package com.example.m1_android_project.core.model

import com.example.m1_android_project.core.di.NetworkModule
import com.example.m1_android_project.core.network.mealdb.CodesPays
import com.example.m1_android_project.core.network.mealdb.ReponsePays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegionsTest {

    @Test
    fun `un pays n'est que dans une region`() {
        val codes = Region.entries.flatMap { it.pays }

        assertEquals(codes.size, codes.toSet().size)
    }

    @Test
    fun `les regions ne citent que des pays de TheMealDB`() {
        val texte = checkNotNull(javaClass.getResource("/api/mealdb/list-areas.json")).readText()
        val connus = NetworkModule.provideJson().decodeFromString<ReponsePays>(texte).meals.orEmpty()
            .mapNotNull { CodesPays.code(it.strCountry) }

        Region.entries.flatMap { it.pays }.forEach { assertTrue(it, it in connus) }
    }

    @Test
    fun `un pays inconnu n'a pas de region`() {
        assertEquals(Region.ExtremeOrient, regionDe("CN"))
        assertNull(regionDe("NZ"))
        assertNull(regionDe(null))
    }
}
