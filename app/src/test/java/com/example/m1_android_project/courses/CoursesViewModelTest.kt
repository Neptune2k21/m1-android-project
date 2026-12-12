package com.example.m1_android_project.courses

import androidx.lifecycle.SavedStateHandle
import com.example.m1_android_project.core.data.FausseListeCourses
import com.example.m1_android_project.core.data.FauxMenuRepository
import com.example.m1_android_project.core.model.ArticleCourses
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Rayon
import com.example.m1_android_project.core.model.RayonsTest
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CoursesViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val courses = FausseListeCourses(
        listOf(
            PlatCourses(
                "mealdb:1", "Salade", 4, 4,
                listOf(
                    ArticleCourses("Rice", lireQuantite("200 g"), coche = true, id = 1),
                    ArticleCourses("Onions", lireQuantite("2"), id = 2),
                ),
                ajouteLe = 1,
            ),
            PlatCourses(
                "mealdb:2", "Tajine", 2, 2,
                listOf(ArticleCourses("onion", lireQuantite("1"), id = 3), ArticleCourses("Milk", lireQuantite("1 l"), coche = true, id = 4)),
                ajouteLe = 2,
            ),
        ),
    )
    private val navigation = SavedStateHandle()
    private val menus = FauxMenuRepository(listOf(Menu(7, "Samedi soir", 6, emptyMap(), creeLe = 0, garde = true)))
    private val vm by lazy { CoursesViewModel(courses, RayonsTest.chargerRayons(), navigation, menus) }

    @Test
    fun `tout additionne les plats et range les lignes par rayon`() = runTest {
        suivre()

        assertEquals(
            listOf(
                Rayon.FruitsLegumes to listOf("Onions" to lireQuantite("3")),
                Rayon.Cremerie to listOf("Milk" to lireQuantite("1 l")),
                Rayon.Epicerie to listOf("Rice" to lireQuantite("200 g")),
            ),
            liste().rayons.map { rayon -> rayon.rayon to rayon.lignes.map { it.nom to it.quantite } },
        )
        assertEquals(1 to 2, liste().aAcheter to liste().coches)
    }

    @Test
    fun `un plat choisi montre ses seules lignes et ses personnes les recalculent`() = runTest {
        suivre()
        vm.choisir("mealdb:2")
        runCurrent()
        assertEquals(listOf("onion" to lireQuantite("1"), "Milk" to lireQuantite("1 l")), lignes())

        vm.changerPortions(6)
        runCurrent()
        assertEquals(listOf("onion" to lireQuantite("3"), "Milk" to lireQuantite("3 l")), lignes())
        assertEquals("mealdb:2", navigation.get<String>("plat"))
    }

    @Test
    fun `cocher une ligne additionnee coche chaque plat`() = runTest {
        suivre()
        val oignons = liste().lignes.first { it.nom == "Onions" }

        vm.cocher(oignons, true)
        runCurrent()

        assertEquals(0, liste().aAcheter)
        vm.choisir("mealdb:2")
        runCurrent()
        assertEquals(listOf(true, true), liste().lignes.map { it.coche })
    }

    @Test
    fun `retirer les coches puis annuler remet les plats en place`() = runTest {
        suivre()
        val avant = liste()

        vm.retirerCoches()
        runCurrent()
        assertEquals(listOf("Onions"), liste().lignes.map { it.nom })
        assertEquals(Retrait.Articles(2, vm.retrait.value!!.plats), vm.retrait.value)

        vm.annulerRetrait()
        runCurrent()
        assertEquals(avant, liste())
        assertNull(vm.retrait.value)
    }

    @Test
    fun `retirer le plat choisi revient a tout et l annulation s oublie apres le delai`() = runTest {
        suivre()
        vm.choisir("mealdb:1")
        runCurrent()

        vm.retirerPlat()
        runCurrent()
        assertNull(liste().selection)
        assertEquals(listOf("Tajine"), liste().plats.map { it.nom })
        assertEquals("Salade", (vm.retrait.value as Retrait.Plat).nom)

        advanceTimeBy(CoursesViewModel.DELAI_ANNULATION + 1)
        assertNull(vm.retrait.value)
        vm.annulerRetrait()
        runCurrent()
        assertEquals(listOf("Tajine"), liste().plats.map { it.nom })
    }

    @Test
    fun `le compteur de l onglet compte les lignes a prendre plats additionnes`() = runTest {
        val compteur = CompteurCoursesViewModel(courses)
        backgroundScope.launch { compteur.aAcheter.collect {} }
        runCurrent()
        assertEquals(1, compteur.aAcheter.value)

        courses.ajouterPlat(Recette("mealdb:3", "Omelette", listOf(Ingredient("Eggs", lireQuantite("3"))), listOf("Whisk.")), 4)
        runCurrent()
        assertEquals(2, compteur.aAcheter.value)
    }

    @Test
    fun `les plats d un menu se regroupent sous lui a la place du premier`() = runTest {
        courses.envoyerMenu(7, listOf(omelette, soupe), 6)
        suivre()

        val groupes = liste().groupes
        assertEquals(listOf("mealdb:1", "mealdb:2", "menu:7"), groupes.map { it.cle })
        val menu = groupes.last() as GroupeCourses.DuMenu
        assertEquals("Samedi soir" to listOf("Omelette", "Soupe"), menu.menu?.occasion to menu.plats.map { it.nom })
    }

    @Test
    fun `un menu choisi montre ses lignes et son compteur change tous ses plats`() = runTest {
        courses.envoyerMenu(7, listOf(omelette, soupe), 6)
        suivre()

        vm.choisir("menu:7")
        runCurrent()
        assertEquals(listOf("Eggs" to lireQuantite("6"), "Leek" to lireQuantite("3")), lignes().sortedBy { it.first })

        vm.changerPortions(2)
        runCurrent()
        assertEquals(listOf(2, 2), liste().selection!!.plats.map { it.portions })
        assertEquals(listOf("Eggs" to lireQuantite("2"), "Leek" to lireQuantite("1")), lignes().sortedBy { it.first })
    }

    @Test
    fun `retirer le menu emporte ses plats et annuler les rend`() = runTest {
        courses.envoyerMenu(7, listOf(omelette, soupe), 6)
        suivre()
        vm.choisir("menu:7")
        runCurrent()

        vm.retirerPlat()
        runCurrent()
        assertNull(liste().selection)
        assertEquals(listOf("Salade", "Tajine"), liste().plats.map { it.nom })
        assertEquals(7L, (vm.retrait.value as Retrait.DuMenu).menu?.id)

        vm.annulerRetrait()
        runCurrent()
        assertEquals(listOf("mealdb:1", "mealdb:2", "menu:7"), liste().groupes.map { it.cle })
    }

    @Test
    fun `sans selection ni coche rien n est retire ni annulable`() = runTest {
        suivre()
        val avant = liste()

        vm.changerPortions(8)
        vm.retirerPlat()
        vm.annulerRetrait()
        runCurrent()

        assertEquals(avant, liste())
        assertNull(vm.retrait.value)
        vm.choisir("mealdb:2")
        runCurrent()
        liste().lignes.filter { it.coche }.forEach { vm.cocher(it, false) }
        runCurrent()
        vm.retirerCoches()
        runCurrent()
        assertNull(vm.retrait.value)
    }

    @Test
    fun `les personnes restent entre 1 et 12 et chaque rayon compte ses lignes prises`() = runTest {
        suivre()
        vm.choisir("mealdb:2")
        runCurrent()

        vm.changerPortions(40)
        runCurrent()
        assertEquals(12, liste().selection!!.portions)
        vm.changerPortions(0)
        runCurrent()
        assertEquals(1, liste().selection!!.portions)

        vm.choisir(null)
        runCurrent()
        assertEquals(listOf(Rayon.FruitsLegumes to 0, Rayon.Cremerie to 1, Rayon.Epicerie to 1), liste().rayons.map { it.rayon to it.pris })
    }

    @Test
    fun `un nouveau retrait remplace le precedent qui devient definitif`() = runTest {
        suivre()
        vm.choisir("mealdb:1")
        runCurrent()
        vm.retirerPlat()
        runCurrent()
        vm.choisir("mealdb:2")
        runCurrent()
        vm.retirerPlat()
        runCurrent()
        assertEquals("Tajine", (vm.retrait.value as Retrait.Plat).nom)

        vm.annulerRetrait()
        runCurrent()
        assertEquals(listOf("Tajine"), liste().plats.map { it.nom })
    }

    @Test
    fun `un menu dont la fiche manque reste une puce sans nom`() {
        val plat = PlatCourses("mealdb:5", "Soupe", 4, 4, emptyList(), ajouteLe = 1, menuId = 99)
        val groupes = grouper(listOf(plat), emptyMap())
        assertEquals(listOf(GroupeCourses.DuMenu(99, null, listOf(plat))), groupes)
        assertEquals(4, groupes.single().portions)
    }

    private val omelette = Recette("mealdb:3", "Omelette", listOf(Ingredient("Eggs", lireQuantite("4"))), listOf("Whisk."))
    private val soupe = Recette("mealdb:4", "Soupe", listOf(Ingredient("Leek", lireQuantite("2"))), listOf("Simmer."))

    private fun TestScope.suivre() {
        backgroundScope.launch { vm.etat.collect {} }
        runCurrent()
    }

    private fun liste() = (vm.etat.value as UiState.Contenu).donnees

    private fun lignes() = liste().lignes.map { it.nom to it.quantite }
}
