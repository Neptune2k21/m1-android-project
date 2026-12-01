package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.mapper.toDomainOuNull
import com.example.m1_android_project.core.database.mapper.toEntity
import com.example.m1_android_project.core.di.NetworkModule
import com.example.m1_android_project.core.network.FauxServeur
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.mealdb.MealDbDataSource
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxRecetteDao
import com.example.m1_android_project.core.testing.contenu
import java.net.UnknownHostException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecetteRepositoryRoomTest {

    private val serveur = FauxServeur()
    private val dao = FauxRecetteDao()
    private val source = MealDbDataSource(
        NetworkModule.provideMealApi(NetworkModule.provideMealDbRetrofit(serveur.client, NetworkModule.provideJson())),
    )

    @Test
    fun `une fiche ouverte reste lisible hors ligne`() = runTest {
        serveur.repondre("mealdb/lookup-52777.json")
        val enLigne = repository().observerRecette(ID).contenu()
        assertEquals("Mediterranean Pasta Salad", enLigne.donnees.nom)

        serveur.couper(UnknownHostException())
        val horsLigne = repository().observerRecette(ID).first { it is UiState.Contenu && it.erreur != null }

        assertEquals(UiState.Contenu(enLigne.donnees, AppError.HorsLigne), horsLigne)
    }

    @Test
    fun `une ligne illisible est retelechargee`() = runTest {
        serveur.repondre("mealdb/lookup-52777.json")
        val abimee = source.fiche(ID).let { (it as ResultatApi.Succes).valeur!! }
            .toEntity(0L)
            .copy(ingredientsJson = "pas du json")
        dao.enregistrer(abimee)

        val fiche = repository().observerRecette(ID).contenu()

        assertEquals(9, fiche.donnees.ingredients.size)
        assertNotNull(dao.lignes.value.getValue(ID).toDomainOuNull())
    }

    @Test
    fun `une fiche inconnue de TheMealDB est introuvable`() = runTest {
        serveur.repondre("mealdb/vide.json")

        val etat = repository().observerRecette(ID).first { it !is UiState.Chargement }

        assertEquals(UiState.Erreur(AppError.Introuvable), etat)
    }

    @Test
    fun `la recherche n'est pas mise en cache`() = runTest {
        serveur.repondre("mealdb/search-arrabiata.json")

        val resultats = repository().rechercher("Arrabiata")

        assertTrue((resultats as ResultatApi.Succes).valeur.isNotEmpty())
        assertTrue(dao.lignes.value.isEmpty())
    }

    private fun TestScope.repository() = RecetteRepositoryRoom(dao, source, UnconfinedTestDispatcher(testScheduler))

    private companion object {
        const val ID = "mealdb:52777"
    }
}
