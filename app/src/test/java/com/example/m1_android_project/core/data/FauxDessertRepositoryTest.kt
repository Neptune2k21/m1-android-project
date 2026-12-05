package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FauxDessertRepositoryTest {
    private fun plat(categorie: String?) = Recette("mealdb:1", "Plat", emptyList(), emptyList(), categorie = categorie)

    @Test
    fun `propose son exemple pour un plat`() = runTest {
        val reponse = FauxDessertRepository().dessertPour(plat("Beef"), Profil())

        assertEquals(ResultatApi.Succes(FauxDessertRepository.Exemple), reponse)
    }

    @Test
    fun `ne propose rien pour un dessert`() = runTest {
        val reponse = FauxDessertRepository().dessertPour(plat(CATEGORIE_DESSERT), Profil())

        assertEquals(ResultatApi.Succes(null), reponse)
    }

    @Test
    fun `rend la reponse choisie par le test`() = runTest {
        val horsLigne = ResultatApi.Echec(AppError.HorsLigne)

        assertEquals(horsLigne, FauxDessertRepository(horsLigne).dessertPour(plat("Beef"), Profil()))
    }
}
