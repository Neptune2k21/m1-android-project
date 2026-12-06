package com.example.m1_android_project.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.m1_android_project.core.data.CoursesRepositoryRoom
import com.example.m1_android_project.core.model.Ingredient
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
class CoursesPersistanceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @After
    fun nettoyer() {
        context.deleteDatabase(BASE)
    }

    @Test
    fun la_liste_et_ses_coches_survivent_a_la_fermeture_de_la_base() = runBlocking {
        avecBase { base ->
            val courses = CoursesRepositoryRoom(base.coursesDao(), Clock.systemUTC())
            courses.ajouterPlat(Recette("mealdb:1", "Soupe", listOf(Ingredient("Butter", lireQuantite("25 g")), Ingredient("Salt", lireQuantite("to taste"))), listOf("Simmer.")), 6)
            courses.cocher(listOf(courses.plats.first().single().articles.last().id), true)
        }

        avecBase { base ->
            val plat = CoursesRepositoryRoom(base.coursesDao(), Clock.systemUTC()).plats.first().single()
            assertEquals("Soupe" to 6, plat.nom to plat.portions)
            assertEquals(
                listOf(Triple("Butter", lireQuantite("37.5 g"), false), Triple("Salt", lireQuantite("to taste"), true)),
                plat.articlesAjustes.map { Triple(it.nom, it.quantite, it.coche) },
            )
        }
    }

    @Test
    fun retirer_un_plat_efface_ses_articles_en_cascade() = runBlocking {
        avecBase { base ->
            val courses = CoursesRepositoryRoom(base.coursesDao(), Clock.systemUTC())
            courses.ajouterPlat(Recette("mealdb:1", "Soupe", listOf(Ingredient("Leeks", lireQuantite("2"))), listOf("Simmer.")), 4)
            courses.retirerPlat("mealdb:1")

            base.query("SELECT COUNT(*) FROM article_courses", null).use { ligne ->
                ligne.moveToFirst()
                assertEquals(0, ligne.getInt(0))
            }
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
        const val BASE = "courses-persistance-test.db"
    }
}
