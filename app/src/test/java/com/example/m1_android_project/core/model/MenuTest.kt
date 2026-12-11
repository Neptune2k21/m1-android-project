package com.example.m1_android_project.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MenuTest {

    @Test
    fun `l id de favori aller et retour`() {
        val menu = Menu(12, occasion = null, convives = 4, elements = emptyMap(), creeLe = 0)

        assertEquals("menu:12", menu.idFavori)
        assertEquals(12L, menuIdDe(menu.idFavori))
    }

    @Test
    fun `un favori d une autre source n est pas un menu`() {
        assertNull(menuIdDe("mealdb:12"))
        assertNull(menuIdDe("menu:douze"))
    }

    @Test
    fun `un element sans source est refuse`() {
        assertThrows(IllegalArgumentException::class.java) { ElementMenu("52777", "Shakshuka") }
    }
}
