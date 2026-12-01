package com.example.m1_android_project.core.ui

import java.math.BigDecimal
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class QuantitesTest {

    @Test
    fun `les grammes s'arrondissent a l'unite`() {
        assertEquals("263", lisible("262.5", "g"))
        // Espace fine ou insécable selon le JDK
        assertEquals("1 000", lisible("1000", "g").replace('\u202F', ' ').replace('\u00A0', ' '))
    }

    @Test
    fun `les petites mesures metriques gardent une decimale`() {
        assertEquals("1,5", lisible("1.5", "l"))
        assertEquals("0,3", lisible("0.25", "kg"))
    }

    @Test
    fun `les mesures de cuisine passent en fractions`() {
        assertEquals("½", lisible("0.5", "cup"))
        assertEquals("1\u00A0½", lisible("1.5", "tbsp"))
        assertEquals("⅓", lisible("0.3333333333", "cup"))
        assertEquals("2\u00A0¾", lisible("2.75", null))
    }

    @Test
    fun `sans fraction connue on garde deux decimales`() {
        assertEquals("1,2", lisible("1.2", "tsp"))
        assertEquals("0,13", lisible("0.125", "oz"))
        assertEquals("3", lisible("3", null))
    }

    private fun lisible(valeur: String, unite: String?) = nombreLisible(BigDecimal(valeur), unite, Locale.FRENCH)
}
