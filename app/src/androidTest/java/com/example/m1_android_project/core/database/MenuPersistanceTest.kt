package com.example.m1_android_project.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.m1_android_project.core.data.CoursesRepositoryRoom
import com.example.m1_android_project.core.data.MenuRepositoryRoom
import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.PlaceMenu
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.lireQuantite
import java.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Une vraie base sur disque, fermée puis rouverte comme après un redémarrage */
@RunWith(AndroidJUnit4::class)
class MenuPersistanceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val plat = ElementMenu("mealdb:1", "Shakshuka")
    private val vin = ElementMenu("vin:merlot", "Merlot souple", parAccord = true)

    @After
    fun nettoyer() {
        context.deleteDatabase(BASE)
    }

    @Test
    fun le_brouillon_se_retrouve_apres_la_fermeture_de_la_base() = runBlocking {
        var id = 0L
        avecBase { base ->
            val menus = MenuRepositoryRoom(base.menuDao(), Clock.systemUTC())
            id = menus.brouillon()
            menus.changer(id, "Samedi soir", 6)
            menus.placer(id, PlaceMenu.Plat, plat)
            menus.placer(id, PlaceMenu.Boisson, vin)
        }

        avecBase { base ->
            val menus = MenuRepositoryRoom(base.menuDao(), Clock.systemUTC())
            assertEquals(id, menus.brouillon())
            val menu = menus.observer(id).first()!!
            assertEquals("Samedi soir" to 6, menu.occasion to menu.convives)
            assertEquals(mapOf(PlaceMenu.Plat to plat, PlaceMenu.Boisson to vin), menu.elements)
        }
    }

    @Test
    fun les_plats_d_un_menu_envoye_restent_relies_a_lui() = runBlocking {
        var id = 0L
        avecBase { base ->
            id = MenuRepositoryRoom(base.menuDao(), Clock.systemUTC()).brouillon()
            CoursesRepositoryRoom(base.coursesDao(), Clock.systemUTC())
                .envoyerMenu(id, listOf(Recette("mealdb:1", "Shakshuka", listOf(Ingredient("Eggs", lireQuantite("4"))), listOf("Cook."))), 6)
        }

        avecBase { base ->
            val plat = CoursesRepositoryRoom(base.coursesDao(), Clock.systemUTC()).plats.first().single()
            assertEquals(id to 6, plat.menuId to plat.portions)
        }
    }

    private suspend fun avecBase(bloc: suspend (TableDatabase) -> Unit) {
        val base = Room.databaseBuilder(context, TableDatabase::class.java, BASE).build()
        try {
            bloc(base)
        } finally {
            base.close()
        }
    }

    private companion object {
        const val BASE = "menu-persistance-test.db"
    }
}
