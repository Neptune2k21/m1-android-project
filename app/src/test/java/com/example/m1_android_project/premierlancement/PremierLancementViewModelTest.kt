package com.example.m1_android_project.premierlancement

import app.cash.turbine.test
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PremierLancementViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profils = FauxProfilRepository()
    // Créé à la première utilisation du test, après l'installation du dispatcher Main.
    private val viewModel by lazy { PremierLancementViewModel(profils) }

    @Test
    fun `un majeur part des accords avec vin et cocktails`() {
        viewModel.repondreAge(majeur = true)

        val etat = viewModel.etat.value
        assertEquals(Etape.Regime, etat.etape)
        assertEquals(Majorite.Majeur, etat.majorite)
        assertEquals(PreferenceBoissons.VinsEtCocktails, etat.boissons)
    }

    @Test
    fun `l'age ne se change plus une fois repondu`() {
        viewModel.repondreAge(majeur = false)
        viewModel.repondreAge(majeur = true)

        assertEquals(Majorite.Mineur, viewModel.etat.value.majorite)
    }

    @Test
    fun `le regime tient sur deux pages avant le materiel`() {
        viewModel.repondreAge(majeur = true)
        viewModel.continuer()
        assertEquals(Etape.Evictions, viewModel.etat.value.etape)

        viewModel.continuer()
        assertEquals(Etape.Materiel, viewModel.etat.value.etape)
    }

    @Test
    fun `un mineur reste en sans alcool meme s'il choisit vins et cocktails`() = runTest {
        viewModel.repondreAge(majeur = false)
        repeat(3) { viewModel.continuer() }
        viewModel.choisirBoissons(PreferenceBoissons.VinsEtCocktails)

        assertEquals(PreferenceBoissons.SansAlcool, viewModel.etat.value.boissons)

        viewModel.continuer()
        advanceUntilIdle()

        val attendu = Profil(Majorite.Mineur, PreferenceBoissons.SansAlcool, regimes = setOf(Regime.DeTout))
        assertEquals(attendu, profils.ecritures.single())
    }

    @Test
    fun `le parcours complet enregistre les choix puis se termine`() = runTest {
        viewModel.repondreAge(majeur = true)
        viewModel.choisirRegime(Regime.Vegetarien)
        viewModel.continuer()
        viewModel.basculerEviction(Regime.SansGluten)
        viewModel.basculerEviction(Regime.SansPoisson)
        viewModel.continuer()
        viewModel.basculerEquipement(Equipement.Four)
        viewModel.basculerEquipement(Equipement.Mixeur)
        viewModel.continuer()
        viewModel.choisirBoissons(PreferenceBoissons.SansAlcool)

        viewModel.etat.test {
            assertFalse(awaitItem().termine)
            viewModel.continuer()
            assertTrue(awaitItem().enregistrement)
            assertTrue(awaitItem().termine)
        }

        val attendu = Profil(
            majorite = Majorite.Majeur,
            preferenceBoissons = PreferenceBoissons.SansAlcool,
            regimes = setOf(Regime.Vegetarien, Regime.SansGluten),
            equipements = setOf(Equipement.Four, Equipement.Mixeur),
        )
        assertEquals(listOf(attendu), profils.ecritures)
    }

    @Test
    fun `rien n'est enregistre avant dresser ma table`() = runTest {
        viewModel.repondreAge(majeur = true)
        viewModel.choisirRegime(Regime.Pescetarien)
        repeat(3) { viewModel.continuer() }
        advanceUntilIdle()

        assertEquals(Etape.Boissons, viewModel.etat.value.etape)
        assertTrue(profils.ecritures.isEmpty())
    }

    @Test
    fun `un double appui sur dresser ma table n'ecrit qu'une fois`() = runTest {
        viewModel.repondreAge(majeur = true)
        repeat(3) { viewModel.continuer() }
        viewModel.continuer()
        viewModel.continuer()
        advanceUntilIdle()

        assertEquals(1, profils.ecritures.size)
    }

    @Test
    fun `passer oublie les choix de la page`() {
        viewModel.repondreAge(majeur = true)
        viewModel.choisirRegime(Regime.Vegetalien)
        viewModel.passer()

        assertEquals(Etape.Evictions, viewModel.etat.value.etape)
        assertTrue(viewModel.etat.value.regimes.isEmpty())

        viewModel.basculerEviction(Regime.SansGluten)
        viewModel.passer()

        assertEquals(Etape.Materiel, viewModel.etat.value.etape)
        assertTrue(viewModel.etat.value.regimes.isEmpty())
    }

    @Test
    fun `le retour remonte page par page et garde les choix`() {
        viewModel.repondreAge(majeur = true)
        viewModel.continuer()
        viewModel.continuer()
        viewModel.basculerEquipement(Equipement.Grill)
        viewModel.continuer()

        viewModel.revenir()
        assertEquals(Etape.Materiel, viewModel.etat.value.etape)
        assertEquals(setOf(Equipement.Grill), viewModel.etat.value.equipements)

        viewModel.revenir()
        assertEquals(Etape.Evictions, viewModel.etat.value.etape)

        viewModel.revenir()
        viewModel.revenir()
        assertEquals(Etape.Regime, viewModel.etat.value.etape)
    }

    @Test
    fun `passer le materiel l oublie et passer les boissons dresse la table`() = runTest {
        viewModel.repondreAge(majeur = true)
        viewModel.continuer()
        viewModel.continuer()
        viewModel.basculerEquipement(Equipement.Grill)
        viewModel.basculerEquipement(Equipement.Four)
        viewModel.basculerEquipement(Equipement.Grill)
        assertEquals(setOf(Equipement.Four), viewModel.etat.value.equipements)

        viewModel.passer()
        assertEquals(Etape.Boissons, viewModel.etat.value.etape)
        assertTrue(viewModel.etat.value.equipements.isEmpty())

        viewModel.passer()
        assertTrue(viewModel.etat.value.enregistrement)
        viewModel.revenir()
        assertEquals("On ne revient pas pendant l'enregistrement", Etape.Boissons, viewModel.etat.value.etape)
        advanceUntilIdle()
        assertTrue(viewModel.etat.value.termine)
    }

    @Test
    fun `l age ne se passe pas et on ne revient pas avant le regime`() {
        viewModel.passer()
        assertEquals(Etape.Age, viewModel.etat.value.etape)

        viewModel.repondreAge(majeur = false)
        viewModel.revenir()
        assertEquals(Etape.Regime, viewModel.etat.value.etape)
    }
}
