package com.example.m1_android_project.core.model

import com.example.m1_android_project.core.model.Equipement.Four
import com.example.m1_android_project.core.model.Equipement.Grill
import com.example.m1_android_project.core.model.Equipement.MicroOndes
import com.example.m1_android_project.core.model.Equipement.Mixeur
import com.example.m1_android_project.core.model.Equipement.Plaques
import org.junit.Assert.assertEquals
import org.junit.Test

// Phrases tirées des instructions MealDB
class MaterielTest {

    private fun materiel(vararg etapes: String) = lireMateriel(etapes.toList())

    @Test
    fun `four et plaques`() {
        assertEquals(setOf(Four), materiel("Preheat the oven to 200C/180C fan/gas 6."))
        assertEquals(setOf(Four), materiel("Heat oven to 180C/160C fan/gas 4. Cut the baguette into four."))
        assertEquals(setOf(Plaques), materiel("Heat the oil in a large frying pan over a medium heat."))
        assertEquals(setOf(Plaques), materiel("Bring a large saucepan of salted water to the boil."))
    }

    @Test
    fun `un pan americain peut etre un moule`() {
        assertEquals(setOf(Four), materiel("Line a 23cm springform pan with baking paper and bake for 40 minutes."))
        assertEquals(emptySet<Equipement>(), materiel("Sift the flour with the baking powder."))
    }

    @Test
    fun `le grill britannique est celui du four`() {
        assertEquals(setOf(Four), materiel("Heat grill to high. Season the lamb, then grill for 2 mins on each side."))
        assertEquals(setOf(Four), materiel("Place the slices under the grill until golden brown."))
        assertEquals(setOf(Four), materiel("To serve, turn on the grill, and toast the bread."))
    }

    @Test
    fun `le grill de l'app est le barbecue`() {
        assertEquals(setOf(Grill), materiel("Heat a barbecue until hot. Barbecue the chops over the coals for 3 mins on each side."))
        assertEquals(setOf(Grill), materiel("Preheat an outdoor grill for medium-high heat and lightly oil the grate."))
        assertEquals(emptySet<Equipement>(), materiel("Serve with the bbq pork and sliced green onions on top."))
    }

    @Test
    fun `mixeur mais pas un melange a la main`() {
        assertEquals(setOf(Mixeur), materiel("Blitz with a hand blender until smooth."))
        assertEquals(setOf(Mixeur), materiel("Place all the ingredients in a food processor."))
        assertEquals(setOf(Mixeur), materiel("Blend all the mousse ingredients together until smooth."))
        assertEquals(emptySet<Equipement>(), materiel("Add butter; stir until well blended."))
        assertEquals(emptySet<Equipement>(), materiel("Add the tomato purée and the spices."))
    }

    @Test
    fun `une alternative ne rend pas l'appareil obligatoire`() {
        assertEquals(emptySet<Equipement>(), materiel("Melt the chocolate in the microwave or over a pan of barely simmering water."))
        assertEquals(emptySet<Equipement>(), materiel("Satee is also excellent when barbecued."))
        assertEquals(emptySet<Equipement>(), materiel("You can then bake them for a few minutes if you prefer them crispier."))
        assertEquals(setOf(MicroOndes), materiel("In a microwave-safe bowl, microwave the butter until melted."))
    }

    @Test
    fun `deux choix du meme appareil le demandent quand meme`() {
        assertEquals(setOf(Plaques), materiel("Heat the oil in a wok or large frying pan."))
    }

    @Test
    fun `une salade ne demande rien`() {
        assertEquals(emptySet<Equipement>(), materiel("Mix together the hearts of palm, tomatoes and spring onions.", "Drizzle over the salad."))
    }
}
