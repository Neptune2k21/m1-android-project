package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.ArticleCourses
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Recette
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/** Courses en mémoire, même contrat que la vraie liste, pour coder la fiche et les menus sans Room */
class FausseListeCourses(depart: List<PlatCourses> = emptyList()) : CoursesRepository {
    private var dernierId = depart.flatMap { it.articles }.maxOfOrNull { it.id } ?: 0
    private var tic = depart.maxOfOrNull { it.ajouteLe } ?: 0
    private val liste = MutableStateFlow(depart)

    override val plats: StateFlow<List<PlatCourses>> = liste

    override suspend fun ajouterPlat(recette: Recette, portions: Int, ingredients: List<Ingredient>) =
        liste.update { plats -> plats.avec(recette, portions, ingredients, menuId = plats.firstOrNull { it.recetteId == recette.id }?.menuId) }

    override suspend fun envoyerMenu(menuId: Long, plats: List<Recette>, convives: Int) = liste.update { actuels ->
        val gardes = plats.map { it.id }.toSet()
        plats.distinctBy { it.id }.fold(actuels.filter { it.menuId != menuId || it.recetteId in gardes }) { liste, recette ->
            liste.avec(recette, convives, recette.ingredients, menuId)
        }
    }

    private fun List<PlatCourses>.avec(recette: Recette, portions: Int, ingredients: List<Ingredient>, menuId: Long?): List<PlatCourses> {
        val articles = ingredients.map { ArticleCourses(it.nom, it.quantite, id = ++dernierId) }
        val ancien = firstOrNull { it.recetteId == recette.id }
        val plat = PlatCourses(recette.id, recette.nom, recette.portionsBase, portions, articles, recette.photoUrl, ancien?.ajouteLe ?: ++tic, menuId)
        return if (ancien == null) this + plat else map { if (it.recetteId == recette.id) plat else it }
    }

    override suspend fun changerPortions(recetteId: String, portions: Int) =
        modifier { if (it.recetteId == recetteId) it.copy(portions = portions) else it }

    override suspend fun cocher(ids: List<Long>, coche: Boolean) = modifier { plat ->
        plat.copy(articles = plat.articles.map { if (it.id in ids) it.copy(coche = coche) else it })
    }

    override suspend fun retirerArticles(ids: List<Long>): List<PlatCourses> {
        val (retires, vides) = partagerRetrait(liste.value, ids.toSet())
        liste.update { plats ->
            plats.filter { it.recetteId !in vides }.map { plat -> plat.copy(articles = plat.articles.filter { it.id !in ids }) }
        }
        return retires
    }

    override suspend fun retirerPlat(recetteId: String): List<PlatCourses> {
        val retire = liste.value.filter { it.recetteId == recetteId }
        liste.update { plats -> plats.filter { it.recetteId != recetteId } }
        return retire
    }

    override suspend fun remettre(plats: List<PlatCourses>) = liste.update { actuels ->
        val completes = actuels.map { plat ->
            val rendus = plats.firstOrNull { it.recetteId == plat.recetteId }?.articles.orEmpty()
            plat.copy(articles = (plat.articles + rendus).sortedBy { it.id })
        }
        (completes + plats.filter { rendu -> actuels.none { it.recetteId == rendu.recetteId } }).sortedBy { it.ajouteLe }
    }

    private fun modifier(transformation: (PlatCourses) -> PlatCourses) = liste.update { plats -> plats.map(transformation) }
}
