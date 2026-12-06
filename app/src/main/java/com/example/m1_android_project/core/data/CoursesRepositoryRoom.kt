package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.dao.CoursesDao
import com.example.m1_android_project.core.database.entity.PlatCoursesEntity
import com.example.m1_android_project.core.database.mapper.articlesEntity
import com.example.m1_android_project.core.database.mapper.toDomain
import com.example.m1_android_project.core.database.mapper.toEntity
import com.example.m1_android_project.core.model.ArticleCourses
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Recette
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class CoursesRepositoryRoom @Inject constructor(
    private val dao: CoursesDao,
    private val horloge: Clock,
) : CoursesRepository {

    // Lire puis écrire d'un bloc : ce qu'on rend pour Annuler est bien ce qui a été retiré
    private val verrou = Mutex()

    override val plats: Flow<List<PlatCourses>> = dao.observer().map { plats -> plats.map { it.toDomain() } }

    override suspend fun ajouterPlat(recette: Recette, portions: Int, ingredients: List<Ingredient>) = verrou.withLock {
        // Rajouté, le plat garde sa place dans la liste
        val ajouteLe = dao.plat(recette.id)?.ajouteLe ?: horloge.millis()
        val plat = PlatCoursesEntity(recette.id, recette.nom, recette.photoUrl, recette.portionsBase, portions, ajouteLe)
        dao.remplacerPlat(plat, ingredients.map { ArticleCourses(it.nom, it.quantite).toEntity(recette.id) })
    }

    override suspend fun changerPortions(recetteId: String, portions: Int) = verrou.withLock {
        dao.changerPortions(recetteId, portions)
    }

    override suspend fun cocher(ids: List<Long>, coche: Boolean) = verrou.withLock { dao.cocher(ids, coche) }

    override suspend fun retirerArticles(ids: List<Long>): List<PlatCourses> = verrou.withLock {
        val (retires, vides) = partagerRetrait(dao.tous().map { it.toDomain() }, ids.toSet())
        dao.retirer(ids, vides)
        retires
    }

    override suspend fun retirerPlat(recetteId: String): List<PlatCourses> = verrou.withLock {
        val retire = dao.tous().map { it.toDomain() }.filter { it.recetteId == recetteId }
        dao.retirer(emptyList(), listOf(recetteId))
        retire
    }

    override suspend fun remettre(plats: List<PlatCourses>) = verrou.withLock {
        dao.remettre(plats.map { it.toEntity() }, plats.flatMap { it.articlesEntity() })
    }
}

/** Ce que le retrait emporte, plat par plat, et les plats qu'il laisse vides */
internal fun partagerRetrait(plats: List<PlatCourses>, ids: Set<Long>): Pair<List<PlatCourses>, List<String>> {
    val retires = plats.mapNotNull { plat ->
        plat.copy(articles = plat.articles.filter { it.id in ids }).takeIf { it.articles.isNotEmpty() }
    }
    val vides = retires.filter { retire -> plats.first { it.recetteId == retire.recetteId }.articles.size == retire.articles.size }
    return retires to vides.map { it.recetteId }
}
