package com.example.m1_android_project.explorer

import com.example.m1_android_project.core.data.PaysCarte
import com.example.m1_android_project.core.data.RegionsRepository
import com.example.m1_android_project.core.testing.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CarteMondeViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val france = PaysCarte("Europe", "FR", "France", "France", "French", "mealdb:52904", "Beef Bourguignon")

    @Test fun afficheLeCataloguePuisPermetDeRelancerApresErreur() = runTest {
        var echec = true
        val depot = object : RegionsRepository {
            override suspend fun pays(): List<PaysCarte> {
                if (echec) throw IOException()
                return listOf(france)
            }
        }
        val vm = CarteMondeViewModel(depot)
        testScheduler.advanceUntilIdle()
        assertEquals(EtatCarteMonde.Erreur, vm.etat.value)
        echec = false
        vm.charger()
        testScheduler.advanceUntilIdle()
        assertEquals(EtatCarteMonde.Contenu(listOf(france)), vm.etat.value)
    }
}
