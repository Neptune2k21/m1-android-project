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

    @Test
    fun la_v3_ajoute_la_carte_du_jour_sans_toucher_au_cache() {
        helper.createDatabase(BASE, 2).use { v2 ->
            v2.execSQL(
                "INSERT INTO recette (id, nom, portionsBase, ingredients, etapes, dateMiseEnCacheEpochMillis) " +
                    "VALUES ('mealdb:1', 'Soupe', 4, '[]', '[]', 0)",
            )
        }

        helper.runMigrationsAndValidate(BASE, 3, true).use { v3 ->
            v3.execSQL("INSERT INTO carte_du_jour (date, platId, verreId, dessertId) VALUES ('2026-12-06', 'mealdb:1', NULL, NULL)")
            v3.query("SELECT r.nom FROM carte_du_jour c JOIN recette r ON r.id = c.platId").use { ligne ->
                ligne.moveToFirst()
                assertEquals("Soupe", ligne.getString(0))
            }
        }
    }

    @Test
    fun la_v4_ajoute_la_liste_de_courses_sans_toucher_a_la_carte() {
        helper.createDatabase(BASE, 3).use { v3 ->
            v3.execSQL("INSERT INTO carte_du_jour (date, platId, verreId, dessertId) VALUES ('2026-12-06', 'mealdb:1', NULL, NULL)")
        }

        helper.runMigrationsAndValidate(BASE, 4, true).use { v4 ->
            v4.execSQL("INSERT INTO plat_courses (recetteId, nom, photoUrl, portionsBase, portions, ajouteLe) VALUES ('mealdb:1', 'Soupe', NULL, 4, 6, 0)")
            v4.execSQL("INSERT INTO article_courses (recetteId, nom, valeur, unite, texte, coche) VALUES ('mealdb:1', 'Butter', '75', 'g', NULL, 0)")
            v4.query("SELECT a.nom, c.platId FROM article_courses a JOIN plat_courses p ON p.recetteId = a.recetteId, carte_du_jour c").use { ligne ->
                ligne.moveToFirst()
                assertEquals("Butter", ligne.getString(0))
                assertEquals("mealdb:1", ligne.getString(1))
            }
        }
    }

    @Test
    fun la_v5_ajouteLesFavorisSansPerdreLesDonneesEnCache() {
        helper.createDatabase(BASE, 4).use { v4 ->
            v4.execSQL(
                "INSERT INTO recette (id, nom, portionsBase, ingredients, etapes, dateMiseEnCacheEpochMillis) " +
                    "VALUES ('mealdb:1', 'Soupe', 4, '[]', '[]', 10)",
            )
        }

        helper.runMigrationsAndValidate(BASE, 5, true).use { v5 ->
            v5.execSQL(
                "INSERT INTO favori (type, id, dateAjoutEpochMillis) VALUES ('plat', 'mealdb:1', 20)",
            )
            v5.query("SELECT nom FROM recette WHERE id = 'mealdb:1'").use { ligne ->
                ligne.moveToFirst()
                assertEquals("Soupe", ligne.getString(0))
            }
            v5.query("SELECT id, dateAjoutEpochMillis FROM favori WHERE type = 'plat'").use { ligne ->
                ligne.moveToFirst()
                assertEquals("mealdb:1", ligne.getString(0))
                assertEquals(20L, ligne.getLong(1))
            }
        }
    }

    @Test
    fun la_v6_ajoute_les_menus_et_laisse_les_plats_des_courses_hors_menu() {
        helper.createDatabase(BASE, 5).use { v5 ->
            v5.execSQL("INSERT INTO plat_courses (recetteId, nom, photoUrl, portionsBase, portions, ajouteLe) VALUES ('mealdb:1', 'Soupe', NULL, 4, 6, 0)")
        }

        helper.runMigrationsAndValidate(BASE, 6, true).use { v6 ->
            v6.execSQL("INSERT INTO menu (occasion, convives, creeLe, garde) VALUES ('Samedi soir', 6, 0, 0)")
            v6.execSQL("INSERT INTO menu_element (menuId, place, elementId, nom, photoUrl, parAccord) VALUES (1, 'Plat', 'mealdb:1', 'Soupe', NULL, 0)")
            v6.query("SELECT p.menuId, e.nom FROM plat_courses p, menu_element e").use { ligne ->
                ligne.moveToFirst()
                assertEquals(true, ligne.isNull(0))
                assertEquals("Soupe", ligne.getString(1))
            }
        }
    }

    private companion object {
        const val BASE = "migration-test"
    }
}
