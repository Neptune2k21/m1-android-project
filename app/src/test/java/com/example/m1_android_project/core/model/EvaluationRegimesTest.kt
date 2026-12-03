package com.example.m1_android_project.core.model

import com.example.m1_android_project.core.di.NetworkModule
import com.example.m1_android_project.core.model.Compatibilite.Adaptable
import com.example.m1_android_project.core.model.Compatibilite.Compatible
import com.example.m1_android_project.core.model.Compatibilite.Signalee
import com.example.m1_android_project.core.model.Regime.DeTout
import com.example.m1_android_project.core.model.Regime.Pescetarien
import com.example.m1_android_project.core.model.Regime.SansArachides
import com.example.m1_android_project.core.model.Regime.SansFruitsACoque
import com.example.m1_android_project.core.model.Regime.SansFruitsDeMer
import com.example.m1_android_project.core.model.Regime.SansGluten
import com.example.m1_android_project.core.model.Regime.SansLactose
import com.example.m1_android_project.core.model.Regime.SansOeufs
import com.example.m1_android_project.core.model.Regime.SansPoisson
import com.example.m1_android_project.core.model.Regime.SansPorc
import com.example.m1_android_project.core.model.Regime.Vegetalien
import com.example.m1_android_project.core.model.Regime.Vegetarien
import com.example.m1_android_project.core.model.Remplacement.BeurreVegetal
import com.example.m1_android_project.core.model.Remplacement.FarineSansGluten
import com.example.m1_android_project.core.model.Remplacement.LaitVegetal
import com.example.m1_android_project.core.model.Remplacement.PatesSansGluten
import com.example.m1_android_project.core.network.mealdb.ReponseRepas
import com.example.m1_android_project.core.network.mealdb.recettes
import org.junit.Assert.assertEquals
import org.junit.Test

/** Vraies recettes MealDB, lues par le mapper de l'app */
class EvaluationRegimesTest {

    private val regles = ReglesRegimesTest.chargerRegles()

    private val arrabiata = recette("search-arrabiata.json")
    private val saladeThon = recette("lookup-52777.json")
    private val shakshouka = recette("lookup-53215.json")
    private val tarteBakewell = recette("lookup-52767.json")
    private val aubergineYaourt = recette("lookup-52817.json")
    private val auberginePignons = recette("lookup-52816.json")
    private val yakiUdon = recette("lookup-52871.json")
    private val bourguignon = recette("lookup-52904.json")
    private val saladeCrevettes = recette("lookup-53239.json")
    private val poitrineCubano = recette("lookup-53432.json")
    private val soupePleurotes = recette("lookup-53487.json")

    @Test
    fun `de tout accepte tout`() {
        assertEquals(Compatible, evaluer(bourguignon, DeTout))
        assertEquals(Compatible, regles.evaluer(bourguignon, Profil()))
    }

    @Test
    fun `le pescetarien garde le poisson et ecarte la viande`() {
        assertEquals(Compatible, evaluer(saladeThon, Pescetarien))
        assertEquals(
            signalee(Pescetarien, null, "Goose Fat", "Beef Shin", "Bacon"),
            evaluer(bourguignon, Pescetarien),
        )
    }

    @Test
    fun `la categorie suffit quand MealDB oublie le porc`() {
        assertEquals(signalee(SansPorc, null), evaluer(poitrineCubano, SansPorc))
    }

    @Test
    fun `le lard d'un plat de boeuf est signale`() {
        assertEquals(signalee(SansPorc, "Bacon"), evaluer(bourguignon, SansPorc))
    }

    @Test
    fun `le vegetarien ecarte le thon d'une recette Seafood`() {
        assertEquals(signalee(Vegetarien, null, "tuna"), evaluer(saladeThon, Vegetarien))
        assertEquals(Compatible, evaluer(shakshouka, Vegetarien))
    }

    @Test
    fun `la worcestershire trahit un plat classe Vegetarian`() {
        assertEquals(signalee(Vegetarien, "Worcestershire Sauce"), evaluer(yakiUdon, Vegetarien))
        assertEquals(signalee(SansPoisson, "Worcestershire Sauce"), evaluer(yakiUdon, SansPoisson))
    }

    @Test
    fun `le vegetalien adapte le beurre et le lait`() {
        assertEquals(
            Adaptable(listOf(Substitution("Butter", BeurreVegetal), Substitution("Milk", LaitVegetal))),
            evaluer(soupePleurotes, Vegetalien),
        )
    }

    @Test
    fun `une raison l'emporte sur les substitutions`() {
        assertEquals(signalee(Vegetalien, "free-range egg, beaten"), evaluer(tarteBakewell, Vegetalien))
    }

    @Test
    fun `sans gluten propose des pates ou de la farine`() {
        assertEquals(Adaptable(listOf(Substitution("penne rigate", PatesSansGluten))), evaluer(arrabiata, SansGluten))
        assertEquals(Adaptable(listOf(Substitution("Flour", FarineSansGluten))), evaluer(soupePleurotes, SansGluten))
    }

    @Test
    fun `la sauce soja n'a pas de substitution`() {
        assertEquals(signalee(SansGluten, "Soy Sauce"), evaluer(yakiUdon, SansGluten))
    }

    @Test
    fun `les nouilles de riz sont sans gluten`() {
        assertEquals(Compatible, evaluer(saladeCrevettes, SansGluten))
    }

    @Test
    fun `sans lactose ecarte le fromage mais pas le lait de coco`() {
        assertEquals(signalee(SansLactose, "Parmigiano-Reggiano"), evaluer(arrabiata, SansLactose))
        assertEquals(Compatible, evaluer(saladeCrevettes, SansLactose))
    }

    @Test
    fun `sans oeufs ignore les aubergines`() {
        assertEquals(signalee(SansOeufs, "Egg"), evaluer(shakshouka, SansOeufs))
        assertEquals(Compatible, evaluer(aubergineYaourt, SansOeufs))
    }

    @Test
    fun `sans poisson garde les crevettes d'une recette Seafood`() {
        assertEquals(signalee(SansPoisson, "tuna"), evaluer(saladeThon, SansPoisson))
        assertEquals(Compatible, evaluer(saladeCrevettes, SansPoisson))
    }

    @Test
    fun `sans fruits de mer garde le thon et les pleurotes`() {
        assertEquals(signalee(SansFruitsDeMer, "Prawns"), evaluer(saladeCrevettes, SansFruitsDeMer))
        assertEquals(Compatible, evaluer(saladeThon, SansFruitsDeMer))
        assertEquals(Compatible, evaluer(soupePleurotes, SansFruitsDeMer))
    }

    @Test
    fun `sans fruits a coque ecarte les amandes mais pas les pignons ni l'arachide`() {
        assertEquals(
            signalee(SansFruitsACoque, "ground almonds", "almond extract", "flaked almonds"),
            evaluer(tarteBakewell, SansFruitsACoque),
        )
        assertEquals(Compatible, evaluer(auberginePignons, SansFruitsACoque))
        assertEquals(Compatible, evaluer(saladeCrevettes, SansFruitsACoque))
    }

    @Test
    fun `sans arachides ecarte le beurre de cacahuete`() {
        assertEquals(signalee(SansArachides, "Peanut Butter"), evaluer(saladeCrevettes, SansArachides))
    }

    @Test
    fun `les regimes se cumulent`() {
        assertEquals(
            Adaptable(listOf(Substitution("penne rigate", PatesSansGluten))),
            evaluer(arrabiata, Vegetarien, SansGluten),
        )
        val soupe = evaluer(soupePleurotes, Vegetalien, SansGluten) as Adaptable
        assertEquals(setOf("Butter", "Milk", "Flour"), soupe.substitutions.map { it.ingredient }.toSet())
    }

    private fun evaluer(recette: Recette, vararg regimes: Regime) = regles.evaluer(recette, Profil(regimes = regimes.toSet()))

    private fun signalee(regime: Regime, vararg ingredients: String?) = Signalee(ingredients.map { Raison(regime, it) })

    private fun recette(fichier: String): Recette {
        val texte = checkNotNull(javaClass.getResource("/api/mealdb/$fichier")) { "$fichier absent" }.readText()
        return NetworkModule.provideJson().decodeFromString<ReponseRepas>(texte).recettes().single()
    }
}
