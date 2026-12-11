package com.example.m1_android_project.menu

import com.example.m1_android_project.core.model.PlaceMenu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlacesMenuTest {

    @Test
    fun `le choix d explorer revient tel quel`() {
        assertEquals(PlaceMenu.Boisson to "vin:pinot-noir", decoderChoix(encoderChoix(PlaceMenu.Boisson, "vin:pinot-noir")))
    }

    @Test
    fun `un choix illisible est ignore`() {
        assertNull(decoderChoix("Fromage mealdb:1"))
        assertNull(decoderChoix("Plat"))
    }

    @Test
    fun `l entree et le dessert ouvrent explorer sur leur categorie`() {
        assertEquals(listOf("Starter", null, "Dessert", null), PlaceMenu.entries.map { it.categorie })
    }
}
