package com.example.m1_android_project.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Phrases tirées des instructions MealDB
class DureesTest {

    private fun secondes(etape: String) = lireDurees(etape).map { it.secondes }

    @Test
    fun `une duree simple et sa position`() {
        val etape = "Cover and simmer for 20 minutes, stirring occasionally."
        val duree = lireDurees(etape).single()

        assertEquals(1_200..1_200, duree.secondes)
        assertEquals("20 minutes", etape.substring(duree.debut, duree.fin))
        assertFalse(duree.repos)
    }

    @Test
    fun `les formes ecrites dans les recettes`() {
        assertEquals(listOf(120..180), secondes("Whisk in the egg for 2 to 3 mins until the mixture has thickened."))
        assertEquals(listOf(5_400..5_400), secondes("Cover and steam for 1 1/2 hours."))
        assertEquals(listOf(5_400..5_400), secondes("Simmer for 1½ hours without a lid."))
        assertEquals(listOf(3_600..5_400), secondes("Leave to rise for at least 1 hr-1 hr 30 mins."))
        assertEquals(listOf(16_200..16_200), secondes("Roast for four and a half hours."))
        assertEquals(listOf(4_800..4_800), secondes("Cook for 1 hour 20 minutes."))
        assertEquals(listOf(120..120), secondes("Fry the onions for a couple of minutes until golden."))
        assertEquals(listOf(60..60), secondes("Cook for another minute or so until well coloured."))
        assertEquals(listOf(120..120), secondes("Cook for 2 more minutes until the sauce thickens."))
        assertEquals(listOf(1_800..1_800), secondes("Let the salad rest for at least half an hour."))
        assertEquals(listOf(30..30), secondes("Cook until fragrant, 30 seconds."))
        assertEquals(listOf(120..300), secondes("Toast the cumin seeds for a few minutes."))
    }

    @Test
    fun `par face compte deux fois dans la preparation`() {
        val etape = "Cook for 4-5 minutes per side until golden."

        assertTrue(lireDurees(etape).single().parFace)
        assertEquals(10, lireTemps(listOf(etape)).preparationMinutes)
    }

    @Test
    fun `le verbe le plus proche decide du repos`() {
        assertTrue(lireDurees("Remove and leave to rest on a wire rack for 5 mins.").single().repos)
        assertTrue(lireDurees("Let cool slightly, about 3 minutes.").single().repos)
        assertFalse(lireDurees("Put a lid on and leave to simmer for 15 mins.").single().repos)
        assertFalse(lireDurees("Stir-fry the garlic and chilli for 20 seconds.").single().repos)
        assertFalse(lireDurees("Simmer until tender, about 20 minutes.").single().repos)
    }

    @Test
    fun `une nuit sauf si c'est une option`() {
        assertTrue(lireDurees("Cover and chill overnight.").single().nuit)

        val option = lireDurees("Refrigerate for at least 1 hour or overnight.")
        assertEquals(listOf(3_600..3_600), option.map { it.secondes })
        assertFalse(option.single().nuit)
    }

    @Test
    fun `la conservation n'est pas une duree`() {
        assertTrue(lireDurees("Store in an airtight container for up to 3 days.").isEmpty())
        assertTrue(lireDurees("Keep in the fridge until required (it will last for 3 days in the fridge).").isEmpty())
        assertTrue(lireDurees("Ideally, use bread that is a couple of days old.").isEmpty())
    }

    @Test
    fun `les reperes ne s'additionnent pas`() {
        assertTrue(lireDurees("After 10 minutes, reduce the heat to low.").isEmpty())
        assertTrue(lireDurees("Check every 10 minutes.").isEmpty())
        assertTrue(lireDurees("Microwave the chocolate in 20-second intervals.").isEmpty())
        assertTrue(lireDurees("Add the smoked sausage for the last 15 minutes of cooking time.").isEmpty())
        assertTrue(lireDurees("Add the herbs 5 minutes before serving.").isEmpty())
        assertEquals(listOf(120..120), secondes("Leave to stand for a couple of minutes before serving."))
    }

    @Test
    fun `une autre methode ne s'ajoute pas`() {
        assertEquals(listOf(2_700..3_000), secondes("Bake for 45-50 mins until crisp, or barbecue for 20 mins."))
        assertTrue(lireDurees("You can then bake them for a few minutes if you prefer them crispier.").isEmpty())
        assertEquals(
            listOf(5_400..5_400),
            secondes("Cook over a very low heat for 1 hr 30 mins or until the beef is soft – this can take up to 3 hrs."),
        )
    }

    @Test
    fun `les temps de la fiche`() {
        val temps = lireTemps(
            listOf(
                "Fry the onion for 5 mins until soft.",
                "Simmer for 20-25 minutes.",
                "Leave to rest for 10 minutes, then chill overnight.",
            ),
        )

        assertEquals(Temps(preparationMinutes = 30, reposMinutes = 10, uneNuit = true), temps)
    }

    @Test
    fun `des secondes arrondies a la minute`() {
        assertEquals(1, lireTemps(listOf("Fry for 30 seconds.")).preparationMinutes)
    }

    @Test
    fun `sans duree ecrite rien n'est connu`() {
        val temps = lireTemps(listOf("Mix together the tomatoes and spring onions.", "Drizzle over the salad."))

        assertEquals(Temps(null, null, false), temps)
        assertFalse(temps.connu)
    }
}
