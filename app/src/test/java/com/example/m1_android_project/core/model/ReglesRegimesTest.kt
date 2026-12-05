package com.example.m1_android_project.core.model

import com.example.m1_android_project.core.di.NetworkModule
import com.example.m1_android_project.core.network.mealdb.ReponseCategories
import com.example.m1_android_project.core.network.mealdb.categories
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Vérifie assets/regimes.json lui-même */
class ReglesRegimesTest {

    private val regles = chargerRegles()

    @Test
    fun `chaque regime a sa regle sauf De tout`() {
        assertEquals(Regime.entries.toSet() - Regime.DeTout, regles.regimes.keys)
    }

    @Test
    fun `les mots sont ecrits comme on les compare`() {
        val motifs = regles.regimes.values + regles.substitutions + regles.alcool
        motifs.flatMap { it.mots + it.exceptions }.forEach { mot ->
            assertEquals(mot, motsDe(mot).trim())
        }
    }

    @Test
    fun `aucun regime ne s'inclut lui-meme`() {
        regles.regimes.forEach { (regime, regle) ->
            assertFalse(regime.name, regle.inclut.any { regime in regles.deplier(it) })
        }
    }

    @Test
    fun `les categories existent dans MealDB`() {
        val texte = checkNotNull(javaClass.getResource("/api/mealdb/categories.json")).readText()
        val connues = NetworkModule.provideJson().decodeFromString<ReponseCategories>(texte).categories().map { it.nom }
        assertTrue(connues.containsAll(regles.regimes.values.flatMap { it.categories }))
    }

    @Test
    fun `une substitution ne remplace que ce que son regime ecarte`() {
        regles.substitutions.forEach { substitution ->
            val regle = regles.regimes.getValue(substitution.regime)
            substitution.mots.forEach { assertTrue(it, regle.reconnait(motsDe(it))) }
        }
    }

    @Test
    fun `mots entiers au singulier ou au pluriel`() {
        val oeufs = regles.regimes.getValue(Regime.SansOeufs)
        assertTrue(oeufs.reconnait(motsDe("Eggs")))
        assertTrue(oeufs.reconnait(motsDe("free-range egg, beaten")))
        assertFalse(oeufs.reconnait(motsDe("Eggplant")))
        assertFalse(oeufs.reconnait(motsDe("Egg Plants")))
        assertFalse(oeufs.reconnait(motsDe("Flax Eggs")))
    }

    @Test
    fun `les faux amis des fruits a coque`() {
        val coque = regles.regimes.getValue(Regime.SansFruitsACoque)
        assertTrue(coque.reconnait(motsDe("Cashew Nuts")))
        listOf("Nutmeg", "Butternut Squash", "Coconut", "Pine Nuts", "Peanuts", "Ground Nut Oil", "Chestnuts").forEach {
            assertFalse(it, coque.reconnait(motsDe(it)))
        }
    }

    @Test
    fun `l'alcool sans les vinaigres ni les extraits`() {
        fun alcool(nom: String) = regles.contientAlcool(Recette("mealdb:1", "Test", listOf(Ingredient(nom)), emptyList()))

        listOf("Brandy", "Dark Rum", "dry white wine", "Grand Marnier", "Shaoxing wine", "Mirin", "Stout").forEach {
            assertTrue(it, alcool(it))
        }
        listOf("red wine vinegar", "apple cider vinegar", "Rum extract", "Scotch Bonnet", "Ginger Ale", "Ginger").forEach {
            assertFalse(it, alcool(it))
        }
    }

    @Test
    fun `les accents sont ignores`() {
        assertEquals(" gruyere ", motsDe("Gruyère"))
        assertTrue(regles.regimes.getValue(Regime.SansPorc).reconnait(motsDe("Jamón ibérico")))
    }

    companion object {
        // Les tests JVM tournent depuis le dossier du module app
        fun chargerRegles(): ReglesRegimes = lireReglesRegimes(File("src/main/assets/regimes.json").readText())
    }
}
