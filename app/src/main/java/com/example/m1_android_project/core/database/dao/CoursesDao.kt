package com.example.m1_android_project.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.m1_android_project.core.database.entity.ArticleCoursesEntity
import com.example.m1_android_project.core.database.entity.PlatAvecArticles
import com.example.m1_android_project.core.database.entity.PlatCoursesEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CoursesDao {
    @Transaction
    @Query("SELECT * FROM plat_courses ORDER BY ajouteLe, recetteId")
    abstract fun observer(): Flow<List<PlatAvecArticles>>

    @Transaction
    @Query("SELECT * FROM plat_courses ORDER BY ajouteLe, recetteId")
    abstract suspend fun tous(): List<PlatAvecArticles>

    @Query("SELECT * FROM plat_courses WHERE recetteId = :recetteId")
    abstract suspend fun plat(recetteId: String): PlatCoursesEntity?

    /** Mise à jour sans remplacement : la cascade n'efface pas les articles */
    @Upsert
    abstract suspend fun enregistrerPlat(plat: PlatCoursesEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun ajouterPlatsAbsents(plats: List<PlatCoursesEntity>)

    @Upsert
    abstract suspend fun enregistrerArticles(articles: List<ArticleCoursesEntity>)

    @Query("SELECT recetteId FROM plat_courses WHERE menuId = :menuId")
    abstract suspend fun platsDuMenu(menuId: Long): List<String>

    @Query("UPDATE plat_courses SET portions = :portions WHERE recetteId = :recetteId")
    abstract suspend fun changerPortions(recetteId: String, portions: Int)

    @Query("UPDATE article_courses SET coche = :coche WHERE id IN (:ids)")
    abstract suspend fun cocher(ids: List<Long>, coche: Boolean)

    @Query("DELETE FROM article_courses WHERE recetteId = :recetteId")
    abstract suspend fun viderPlat(recetteId: String)

    @Query("DELETE FROM article_courses WHERE id IN (:ids)")
    abstract suspend fun supprimerArticles(ids: List<Long>)

    @Query("DELETE FROM plat_courses WHERE recetteId IN (:recetteIds)")
    abstract suspend fun supprimerPlats(recetteIds: List<String>)

    @Transaction
    open suspend fun remplacerPlat(plat: PlatCoursesEntity, articles: List<ArticleCoursesEntity>) {
        enregistrerPlat(plat)
        viderPlat(plat.recetteId)
        enregistrerArticles(articles)
    }

    /** Un plat sorti du menu quitte aussi la liste */
    @Transaction
    open suspend fun remplacerMenu(menuId: Long, plats: List<PlatAvecArticles>) {
        supprimerPlats(platsDuMenu(menuId) - plats.map { it.plat.recetteId }.toSet())
        plats.forEach { remplacerPlat(it.plat, it.articles) }
    }

    @Transaction
    open suspend fun retirer(articles: List<Long>, plats: List<String>) {
        supprimerArticles(articles)
        supprimerPlats(plats)
    }

    @Transaction
    open suspend fun remettre(plats: List<PlatCoursesEntity>, articles: List<ArticleCoursesEntity>) {
        ajouterPlatsAbsents(plats)
        enregistrerArticles(articles)
    }
}
