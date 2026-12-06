package com.example.m1_android_project.cuisine

import org.junit.Assert.*
import org.junit.Test

class MinuteurTest {
    private var maintenant = 0L
    private val minuteur = Minuteur { maintenant }

    @Test fun tempsEcoulePauseRepriseEtFinSansDerive() {
        minuteur.demarrer(2, 10)
        maintenant = 3_500
        assertEquals(7, minuteur.etat()!!.restantes)
        minuteur.pauseOuReprise()
        maintenant = 50_000
        assertEquals(7, minuteur.etat()!!.restantes)
        minuteur.pauseOuReprise()
        maintenant = 56_500
        assertEquals(0, minuteur.etat()!!.restantes)
        assertFalse(minuteur.etat()!!.enCours)
        assertEquals(2, minuteur.etat()!!.etape)
    }

    @Test fun annulerPuisRemplacerRepartDeLaNouvelleDuree() {
        minuteur.demarrer(0, 60)
        maintenant = 10_000
        minuteur.demarrer(1, 15)
        assertEquals(15, minuteur.etat()!!.restantes)
        minuteur.annuler()
        assertNull(minuteur.etat())
    }
}
