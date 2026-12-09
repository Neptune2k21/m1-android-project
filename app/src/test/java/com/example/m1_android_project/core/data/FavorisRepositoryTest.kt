package com.example.m1_android_project.core.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class FavorisRepositoryTest {
    @Test fun basculeAjouteRetireEtObserveLesTypesSeparement() = runTest {
        val depot = FauxFavorisRepository()
        assertTrue(depot.observer(TypeFavori.Plat).first().isEmpty())

        depot.basculer(TypeFavori.Plat, "mealdb:52771")
        depot.basculer(TypeFavori.Boisson, "cocktaildb:11007")
        depot.basculer(TypeFavori.Boisson, "vin:merlot")

        assertEquals(listOf("mealdb:52771"), depot.observer(TypeFavori.Plat).first().map { it.id })
        assertEquals(setOf("cocktaildb:11007", "vin:merlot"),
            depot.observer(TypeFavori.Boisson).first().map { it.id }.toSet())

        depot.basculer(TypeFavori.Plat, "mealdb:52771")
        assertTrue(depot.observer(TypeFavori.Plat).first().isEmpty())
        assertEquals(2, depot.observer(TypeFavori.Boisson).first().size)
    }
}
