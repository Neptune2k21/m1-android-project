package com.example.m1_android_project.core.database.mapper

import com.example.m1_android_project.core.database.entity.PlatAvecArticles
import com.example.m1_android_project.core.model.ArticleCourses
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Quantite
import com.example.m1_android_project.core.model.lireQuantite
import org.junit.Assert.assertEquals
import org.junit.Test

class CoursesMapperTest {

    @Test
    fun `un plat et chaque sorte de quantite reviennent tels quels`() {
        val plat = PlatCourses(
            "mealdb:1", "Cake", 4, 6,
            listOf(
                ArticleCourses("Flour", lireQuantite("0.5 kg"), false, 1),
                ArticleCourses("Sugar", lireQuantite("1 1/2 cups"), true, 2),
                ArticleCourses("Salt", Quantite.Libre("to taste"), false, 3),
                ArticleCourses("Basil", Quantite.NonRenseignee, false, 4),
            ),
            photoUrl = "https://exemple.test/cake.jpg",
            ajouteLe = 42,
            menuId = 7,
        )

        // Room rend une relation dans le désordre
        assertEquals(plat, PlatAvecArticles(plat.toEntity(), plat.articlesEntity().reversed()).toDomain())
    }

    @Test
    fun `la valeur s ecrit sans notation scientifique`() {
        assertEquals("1000", ArticleCourses("Water", lireQuantite("1000 ml")).toEntity("mealdb:1").valeur)
    }
}
