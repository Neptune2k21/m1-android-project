package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.di.NetworkModule
import com.example.m1_android_project.core.network.FauxServeur
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.cocktaildb.CocktailDbDataSource
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.FauxBoissonDao
import com.example.m1_android_project.core.testing.contenu
import java.net.UnknownHostException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoissonRepositoryRoomTest {

    private val serveur = FauxServeur()
    private val dao = FauxBoissonDao()
    private val source = CocktailDbDataSource(
        NetworkModule.provideCocktailApi(NetworkModule.provideCocktailDbRetrofit(serveur.client, NetworkModule.provideJson())),
    )

    @Test
    fun `un cocktail ouvert reste lisible hors ligne`() = runTest {
        serveur.repondre("cocktaildb/lookup-11007.json")
        val enLigne = repository().observerCocktail(ID).contenu()
        assertEquals("Margarita", enLigne.donnees.nom)

        serveur.couper(UnknownHostException())
        val horsLigne = repository().observerCocktail(ID).first { it is UiState.Contenu && it.erreur != null }

        assertEquals(UiState.Contenu(enLigne.donnees, AppError.HorsLigne), horsLigne)
    }

    @Test
    fun `un type de boisson inconnu est retelecharge`() = runTest {
        serveur.repondre("cocktaildb/lookup-11007.json")
        dao.enregistrer(ligneInconnue())

        val cocktail = repository().observerCocktail(ID).contenu()

        assertEquals("Margarita", cocktail.donnees.nom)
        assertEquals("COCKTAIL", dao.lignes.value.getValue(ID).type)
    }

    @Test
    fun `la recherche n'est pas mise en cache`() = runTest {
        serveur.repondre("cocktaildb/lookup-11007.json")

        val resultats = repository().rechercherCocktails("Margarita")

        assertTrue((resultats as ResultatApi.Succes).valeur.isNotEmpty())
        assertTrue(dao.lignes.value.isEmpty())
    }

    private fun TestScope.repository() = BoissonRepositoryRoom(dao, source, UnconfinedTestDispatcher(testScheduler))

    private fun ligneInconnue() = BoissonEntity(
        id = ID, nom = "Margarita", photoUrl = null, type = "BIERE", contientAlcool = true,
        ingredientsJson = null, etapesJson = null, verre = null, cepage = null, couleur = null,
        profilGustatif = null, accordsJson = null, temperatureServiceCelsius = null, dateMiseEnCacheEpochMillis = 0L,
    )

    private companion object {
        const val ID = "cocktaildb:11007"
    }
}
