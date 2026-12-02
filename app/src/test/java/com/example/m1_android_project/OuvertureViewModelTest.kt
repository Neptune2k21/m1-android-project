package com.example.m1_android_project

import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.testing.FauxProfilRepository
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class OuvertureViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val profils = FauxProfilRepository()

    // Créé après la règle ->viewModelScope tourne sur le dispatcher de test
    private val viewModel by lazy { OuvertureViewModel(profils) }

    @Test
    fun `rien n'est decide tant que le profil n'est pas lu`() = runTest {
        assertNull(viewModel.premierLancement.value)
    }

    @Test
    fun `un premier lancement passe par l'onboarding`() = runTest {
        viewModel.premierLancement
        advanceUntilIdle()

        assertEquals(true, viewModel.premierLancement.value)
    }

    @Test
    fun `une table deja dressee ouvre sur la carte`() = runTest {
        profils.terminerPremierLancement(Profil())

        viewModel.premierLancement
        advanceUntilIdle()

        assertEquals(false, viewModel.premierLancement.value)
    }

    @Test
    fun `finir l'onboarding ne change pas l'ecran de depart`() = runTest {
        viewModel.premierLancement
        advanceUntilIdle()

        profils.terminerPremierLancement(Profil())
        advanceUntilIdle()

        assertEquals(true, viewModel.premierLancement.value)
    }
}
