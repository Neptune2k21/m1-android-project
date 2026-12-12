package com.example.m1_android_project.accords

import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.Recette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccordsEcranTest {
    private val plat = Recette("mealdb:1", "Tajine", emptyList(), listOf("Cuire."))

    @Test
    fun `l origine dit le pays en francais puis la categorie`() {
        assertEquals("Maroc · Lamb", origine(plat.copy(pays = "MA", origineCulinaire = "Moroccan", categorie = "Lamb")))
    }

    @Test
    fun `sans code pays l origine culinaire de la source prend le relais`() {
        assertEquals("Moroccan", origine(plat.copy(origineCulinaire = "Moroccan")))
        assertEquals("Lamb", origine(plat.copy(categorie = "Lamb")))
    }

    @Test
    fun `sans pays ni categorie la ligne n a pas de detail`() {
        assertNull(origine(plat))
    }

    @Test
    fun `chaque couleur de vin a son propre libelle`() {
        assertEquals(CouleurVin.entries.size, CouleurVin.entries.map { it.libelle() }.toSet().size)
    }
}
