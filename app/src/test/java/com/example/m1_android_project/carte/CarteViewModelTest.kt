package com.example.m1_android_project.carte

import com.example.m1_android_project.core.data.CarteDuJour
import com.example.m1_android_project.core.data.CarteDuJourRepository
import com.example.m1_android_project.core.data.FauxDessertRepository
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.Fixtures
import com.example.m1_android_project.core.testing.MainDispatcherRule
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CarteViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val horloge = Horloge(LocalDate.of(2026, 12, 6))
    private val profils = FauxProfilRepository()
    private val carte = CarteDuJour(horloge.date, Fixtures.recette, Place.Vide, Place.Servie(FauxDessertRepository.Exemple))
    private val cartes = FausseCarte(UiState.Contenu(carte))

    private fun viewModel() = CarteViewModel(profils, cartes, horloge)

    @Test
    fun `affiche la carte du jour`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        assertEquals(UiState.Contenu(carte), viewModel.etat.value)
    }

    @Test
    fun `au retour le meme jour la carte ne bouge pas`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.actualiser()
        advanceUntilIdle()

        assertEquals(1, cartes.demandes.size)
    }

    @Test
    fun `au retour un autre jour la nouvelle carte est tiree`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        horloge.date = horloge.date.plusDays(1)
        viewModel.actualiser()
        advanceUntilIdle()

        assertEquals(2, cartes.demandes.size)
    }

    @Test
    fun `au retour une place qui attendait le reseau se reessaie`() = runTest {
        cartes.reponse = UiState.Contenu(carte.copy(verre = Place.Indisponible(AppError.HorsLigne)))
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.actualiser()
        advanceUntilIdle()

        assertEquals(2, cartes.demandes.size)
    }

    @Test
    fun `reessayer apres une erreur dresse la table le temps du tirage`() = runTest {
        cartes.reponse = UiState.Erreur(AppError.HorsLigne)
        val viewModel = viewModel()
        advanceUntilIdle()

        cartes.reponse = UiState.Contenu(carte)
        viewModel.reessayer()

        assertEquals(UiState.Chargement, viewModel.etat.value)
        advanceUntilIdle()
        assertEquals(UiState.Contenu(carte), viewModel.etat.value)
    }

    @Test
    fun `un nouveau profil relance la carte`() = runTest {
        viewModel()
        advanceUntilIdle()

        val vegetarien = Profil(regimes = setOf(Regime.Vegetarien))
        profils.terminerPremierLancement(vegetarien)
        advanceUntilIdle()

        assertEquals(listOf(Profil(), vegetarien), cartes.demandes)
    }

    private class FausseCarte(var reponse: UiState<CarteDuJour>) : CarteDuJourRepository {
        val demandes = mutableListOf<Profil>()

        override suspend fun carteDuJour(profil: Profil): UiState<CarteDuJour> {
            demandes += profil
            return reponse
        }
    }

    /** Une horloge qu'on avance d'un jour */
    private class Horloge(var date: LocalDate) : Clock() {
        override fun getZone(): ZoneId = ZoneOffset.UTC

        override fun withZone(zone: ZoneId?): Clock = this

        override fun instant(): Instant = date.atStartOfDay().toInstant(ZoneOffset.UTC)
    }
}
