package com.example.m1_android_project.vin

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.m1_android_project.core.data.VinRepository
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.state.*
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class FicheVinViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val vin = Vin("vin:merlot", "Merlot souple", "Merlot", CouleurVin.Rouge,
        "Fruité", listOf("Volaille"), temperatureServiceCelsius = 16)
    private val profils = FauxProfilRepository()
    private var echec = false
    private var malforme = false
    private var absent = false
    private var lectures = 0
    private val source = object : VinRepository {
        override suspend fun catalogue(): List<Vin> {
            lectures++
            if (echec) throw IOException("asset illisible")
            require(!malforme) { "JSON invalide" }
            return if (absent) emptyList() else listOf(vin)
        }
    }
    private fun vm() = FicheVinViewModel(SavedStateHandle(mapOf("id" to vin.id)), source, profils)
    private suspend fun majeur() = profils.terminerPremierLancement(
        Profil(Majorite.Majeur, PreferenceBoissons.VinsEtCocktails))

    @Test fun affichePuisMasqueQuandProfilChange() = runTest {
        majeur()
        vm().etat.test {
            assertEquals(UiState.Chargement, awaitItem())
            assertEquals(UiState.Contenu(FicheVin.Visible(vin)), awaitItem())
            profils.terminerPremierLancement(Profil())
            assertEquals(UiState.Contenu(FicheVin.Masque), awaitItem())
        }
    }

    @Test fun masqueToutesLesCombinaisonsNonAutoriseesSansLireAsset() = runTest {
        Majorite.entries.forEach { age ->
            PreferenceBoissons.entries.forEach { choix ->
                if (age != Majorite.Majeur || choix != PreferenceBoissons.VinsEtCocktails) {
                    profils.terminerPremierLancement(Profil(age, choix))
                    vm().etat.test {
                        awaitItem()
                        assertEquals(UiState.Contenu(FicheVin.Masque), awaitItem())
                    }
                }
            }
        }
        assertEquals(0, lectures)
    }

    @Test fun idAbsentEstDistinctDuneErreurLectureEtRelancePossible() = runTest {
        majeur()
        absent = true
        val vm = vm()
        vm.etat.test {
            awaitItem()
            assertEquals(UiState.Erreur(AppError.Introuvable), awaitItem())
            absent = false
            echec = true
            vm.reessayer()
            assertEquals(UiState.Chargement, awaitItem())
            assertEquals(UiState.Contenu(FicheVin.EchecLecture), awaitItem())
            echec = false
            vm.reessayer()
            assertEquals(UiState.Chargement, awaitItem())
            assertEquals(UiState.Contenu(FicheVin.Visible(vin)), awaitItem())
        }
    }

    @Test fun unCatalogueMalFormeSAfficheCommeUnEchecDeLecture() = runTest {
        majeur()
        malforme = true
        vm().etat.test {
            assertEquals(UiState.Chargement, awaitItem())
            assertEquals(UiState.Contenu(FicheVin.EchecLecture), awaitItem())
        }
    }
}
