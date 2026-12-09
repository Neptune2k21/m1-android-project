package com.example.m1_android_project.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.m1_android_project.core.database.entity.RecetteEntity
import com.example.m1_android_project.core.database.mapper.toEntity
import com.example.m1_android_project.core.model.Cocktail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomFlowTest {
    private lateinit var database: TableDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TableDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun recetteAbsentePuisEnregistreeEstObserveeSurLeMemeFlow() = runBlocking {
        val dao = database.recetteDao()
        val emissions = kotlinx.coroutines.channels.Channel<RecetteEntity?>(capacity = 3)
        val collecteur = CoroutineScope(kotlinx.coroutines.currentCoroutineContext())
            .launch {
                dao.observerParId(RECETTE_ID).take(3).collect(emissions::send)
            }

        assertNull(emissions.receive())

        dao.enregistrer(recette(timestamp = 10L))
        val premiereFiche = emissions.receive()

        dao.enregistrer(recette(nom = "Recette modifiée", timestamp = 20L))
        val ficheModifiee = emissions.receive()

        collecteur.join()
        emissions.close()

        assertEquals("Recette de test", premiereFiche?.nom)
        assertEquals(10L, premiereFiche?.dateMiseEnCacheEpochMillis)
        assertEquals("Recette modifiée", ficheModifiee?.nom)
        assertEquals(20L, ficheModifiee?.dateMiseEnCacheEpochMillis)
    }

    @Test
    fun cocktailEstObserveDansSaTableBoisson() = runBlocking {
        val dao = database.boissonDao()
        assertNull(dao.observerParId(COCKTAIL_ID).first())

        dao.enregistrer(
            Cocktail(
                id = COCKTAIL_ID,
                nom = "Citron",
                contientAlcool = false,
                ingredients = emptyList(),
                etapes = listOf("Servir."),
            ).toEntity(40L),
        )

        val entity = dao.observerParId(COCKTAIL_ID).first()
        assertNotNull(entity)
        assertEquals("COCKTAIL", entity?.type)
        assertEquals(40L, entity?.dateMiseEnCacheEpochMillis)
    }

    @Test
    fun basculeFavoriEstPersistanteObserveeEtIsoleeParType() = runBlocking {
        val dao = database.favorisDao()
        val favorisPlats = dao.observer("plat")
        val favorisBoissons = dao.observer("boisson")

        assertEquals(emptyList<String>(), favorisPlats.first().map { it.id })

        dao.basculer("plat", RECETTE_ID, 100L)
        dao.basculer("boisson", COCKTAIL_ID, 200L)

        assertEquals(listOf(RECETTE_ID), favorisPlats.first().map { it.id })
        assertEquals(listOf(COCKTAIL_ID), favorisBoissons.first().map { it.id })
        assertEquals(100L, favorisPlats.first().single().dateAjoutEpochMillis)

        dao.basculer("plat", RECETTE_ID, 300L)
        assertTrue(favorisPlats.first().isEmpty())
        assertEquals(listOf(COCKTAIL_ID), favorisBoissons.first().map { it.id })
    }

    private fun recette(
        nom: String = "Recette de test",
        timestamp: Long,
    ) = RecetteEntity(
        id = RECETTE_ID,
        nom = nom,
        photoUrl = null,
        pays = null,
        origineCulinaire = null,
        categorie = null,
        portionsBase = 4,
        ingredientsJson = "[]",
        etapesJson = "[\"Mélanger.\"]",
        dateMiseEnCacheEpochMillis = timestamp,
    )

    private companion object {
        const val RECETTE_ID = "mealdb:room-flow-test"
        const val COCKTAIL_ID = "cocktaildb:room-flow-test"
    }
}
