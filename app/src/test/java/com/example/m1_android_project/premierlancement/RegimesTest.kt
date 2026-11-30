package com.example.m1_android_project.premierlancement

import com.example.m1_android_project.core.model.Regime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RegimesTest {

    @Test
    fun `chaque regime est soit un regime de base soit une eviction`() {
        assertEquals(Regime.entries.toSet(), (RegimesDeBase + Evictions).toSet())
        assertTrue(RegimesDeBase.none { it in Evictions })
    }

    @Test
    fun `un seul regime de base a la fois`() {
        assertEquals(setOf(Regime.Vegetalien), setOf(Regime.Vegetarien).avecRegimeDeBase(Regime.Vegetalien))
        assertEquals(setOf(Regime.DeTout), setOf(Regime.Pescetarien).avecRegimeDeBase(Regime.DeTout))
    }

    @Test
    fun `manger de tout sans lactose ni porc`() {
        val regimes = setOf(Regime.DeTout)
            .basculerEviction(Regime.SansLactose)
            .basculerEviction(Regime.SansPorc)

        assertEquals(setOf(Regime.DeTout, Regime.SansLactose, Regime.SansPorc), regimes)
        assertTrue(regimes.comprises().isEmpty())
    }

    @Test
    fun `les evictions choisies survivent au changement de regime`() {
        val regimes = setOf(Regime.Vegetarien, Regime.SansGluten, Regime.SansArachides)
            .avecRegimeDeBase(Regime.Pescetarien)

        assertEquals(setOf(Regime.Pescetarien, Regime.SansGluten, Regime.SansArachides), regimes)
    }

    @Test
    fun `toucher une eviction cochee la decoche`() {
        assertEquals(setOf(Regime.DeTout), setOf(Regime.DeTout, Regime.SansOeufs).basculerEviction(Regime.SansOeufs))
    }

    @Test
    fun `chaque regime exclut deja ce qu'il ne mange pas`() {
        assertTrue(setOf(Regime.DeTout).comprises().isEmpty())
        assertEquals(setOf(Regime.SansPorc), setOf(Regime.Pescetarien).comprises())
        assertEquals(
            setOf(Regime.SansPorc, Regime.SansPoisson, Regime.SansFruitsDeMer),
            setOf(Regime.Vegetarien).comprises(),
        )
        assertEquals(
            setOf(Regime.SansPorc, Regime.SansPoisson, Regime.SansFruitsDeMer, Regime.SansOeufs, Regime.SansLactose),
            setOf(Regime.Vegetalien).comprises(),
        )
    }

    @Test
    fun `une eviction comprise ne se decoche pas`() {
        val vegetarien = setOf(Regime.Vegetarien)

        assertEquals(vegetarien, vegetarien.basculerEviction(Regime.SansPoisson))
    }

    @Test
    fun `une eviction comprise redevient libre en changeant de regime`() {
        val regimes = setOf(Regime.Vegetalien).avecRegimeDeBase(Regime.Vegetarien)

        assertEquals(setOf(Regime.Vegetarien), regimes)
        assertEquals(setOf(Regime.Vegetarien, Regime.SansLactose), regimes.basculerEviction(Regime.SansLactose))
    }

    @Test
    fun `une eviction choisie avant le regime reste choisie apres`() {
        val regimes = setOf(Regime.SansLactose)
            .avecRegimeDeBase(Regime.Vegetalien)
            .avecRegimeDeBase(Regime.DeTout)

        assertEquals(setOf(Regime.DeTout, Regime.SansLactose), regimes)
    }

    @Test
    fun `on enregistre toujours un regime de base`() {
        assertEquals(setOf(Regime.DeTout), emptySet<Regime>().normaliser())
        assertEquals(setOf(Regime.DeTout, Regime.SansGluten), setOf(Regime.SansGluten).normaliser())
        assertEquals(setOf(Regime.Vegetalien), setOf(Regime.Vegetalien).normaliser())
    }
}
