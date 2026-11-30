package com.example.m1_android_project.premierlancement

import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Regime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EtatPremierLancementTest {

    @Test
    fun `un mineur est enregistre sans alcool quoi qu'il arrive`() {
        val etat = EtatPremierLancement(majorite = Majorite.Mineur, boissons = PreferenceBoissons.VinsEtCocktails)

        assertEquals(PreferenceBoissons.SansAlcool, etat.versProfil().preferenceBoissons)
    }

    @Test
    fun `sans regime choisi on enregistre de tout`() {
        val etat = EtatPremierLancement(regimes = setOf(Regime.SansLactose))

        assertEquals(setOf(Regime.DeTout, Regime.SansLactose), etat.versProfil().regimes)
    }

    @Test
    fun `on revient d'une etape a l'autre mais jamais jusqu'a l'age`() {
        assertFalse(EtatPremierLancement(Etape.Age).peutRevenir)
        assertFalse(EtatPremierLancement(Etape.Regime).peutRevenir)
        assertTrue(EtatPremierLancement(Etape.Evictions).peutRevenir)
        assertTrue(EtatPremierLancement(Etape.Materiel).peutRevenir)
        assertTrue(EtatPremierLancement(Etape.Boissons).peutRevenir)
    }
}
