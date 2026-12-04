package com.example.m1_android_project.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), TableDatabase::class.java)

    @Test
    fun la_v2_garde_les_recettes_en_cache() {
        helper.createDatabase(BASE, 1).use { v1 ->
            v1.execSQL(
                "INSERT INTO recette (id, nom, portionsBase, ingredients, etapes, materiel, dureeMinutes, dateMiseEnCacheEpochMillis) " +
                    "VALUES ('mealdb:1', 'Soupe', 4, '[]', '[\"Simmer for 20 minutes.\"]', '[\"Plaques\"]', 20, 0)",
            )
        }

        helper.runMigrationsAndValidate(BASE, 2, true).use { v2 ->
            v2.query("SELECT nom, etapes FROM recette WHERE id = 'mealdb:1'").use { ligne ->
                ligne.moveToFirst()
                assertEquals("Soupe", ligne.getString(0))
                assertEquals("[\"Simmer for 20 minutes.\"]", ligne.getString(1))
            }
        }
    }

    private companion object {
        const val BASE = "migration-test"
    }
}
