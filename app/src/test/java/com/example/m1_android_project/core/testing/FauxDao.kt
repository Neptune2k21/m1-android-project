package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.database.dao.BoissonDao
import com.example.m1_android_project.core.database.dao.CarteDuJourDao
import com.example.m1_android_project.core.database.dao.CoursesDao
import com.example.m1_android_project.core.database.dao.MenuDao
import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.entity.ArticleCoursesEntity
import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.database.entity.CarteDuJourEntity
import com.example.m1_android_project.core.database.entity.MenuAvecElements
import com.example.m1_android_project.core.database.entity.MenuElementEntity
import com.example.m1_android_project.core.database.entity.MenuEntity
import com.example.m1_android_project.core.database.entity.PlatAvecArticles
import com.example.m1_android_project.core.database.entity.PlatCoursesEntity
import com.example.m1_android_project.core.database.entity.RecetteEntity
import com.example.m1_android_project.core.model.PlaceMenu
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Table recette en mémoire qui réémet à chaque écriture, comme Room */
class FauxRecetteDao : RecetteDao {
    val lignes = MutableStateFlow<Map<String, RecetteEntity>>(emptyMap())

    override fun observerParId(id: String): Flow<RecetteEntity?> = lignes.map { it[id] }

    override fun observerParIds(ids: List<String>): Flow<List<RecetteEntity>> =
        lignes.map { table -> ids.mapNotNull(table::get) }

    override suspend fun parCategorie(categorie: String) = lignes.value.values.filter { it.categorie == categorie }

    override suspend fun parCategories(categories: List<String>) = lignes.value.values.filter { it.categorie in categories }

    override suspend fun enregistrer(recette: RecetteEntity) = lignes.update { it + (recette.id to recette) }
}

/** Table boisson en mémoire qui réémet à chaque écriture, comme Room */
class FauxBoissonDao : BoissonDao {
    val lignes = MutableStateFlow<Map<String, BoissonEntity>>(emptyMap())

    override fun observerParId(id: String): Flow<BoissonEntity?> = lignes.map { it[id] }

    override fun observerParIds(ids: List<String>): Flow<List<BoissonEntity>> =
        lignes.map { table -> ids.mapNotNull(table::get) }

    override suspend fun enregistrer(boisson: BoissonEntity) = lignes.update { it + (boisson.id to boisson) }
}

/** Table carte_du_jour en mémoire, les dates ISO comparées comme du texte */
class FauxCarteDuJourDao : CarteDuJourDao {
    val lignes = MutableStateFlow<Map<String, CarteDuJourEntity>>(emptyMap())

    override suspend fun duJour(date: String): CarteDuJourEntity? = lignes.value[date]

    override suspend fun platsDepuis(depuis: String): List<String> = lignes.value.values.filter { it.date >= depuis }.map { it.platId }

    override suspend fun enregistrer(carte: CarteDuJourEntity) = lignes.update { it + (carte.date to carte) }

    override suspend fun oublierAvant(avant: String) = lignes.update { cartes -> cartes.filterKeys { it >= avant } }
}

/** Tables plat_courses et article_courses en mémoire, cascade et id auto-incrémentés comme Room */
class FauxCoursesDao : CoursesDao() {
    private val plats = MutableStateFlow<Map<String, PlatCoursesEntity>>(emptyMap())
    private val articles = MutableStateFlow<Map<Long, ArticleCoursesEntity>>(emptyMap())
    private var dernierId = 0L

    override fun observer(): Flow<List<PlatAvecArticles>> = combine(plats, articles) { _, _ -> lire() }

    override suspend fun tous(): List<PlatAvecArticles> = lire()

    override suspend fun plat(recetteId: String): PlatCoursesEntity? = plats.value[recetteId]

    override suspend fun platsDuMenu(menuId: Long): List<String> = plats.value.values.filter { it.menuId == menuId }.map { it.recetteId }

    override suspend fun enregistrerPlat(plat: PlatCoursesEntity) = plats.update { it + (plat.recetteId to plat) }

    override suspend fun ajouterPlatsAbsents(plats: List<PlatCoursesEntity>) =
        this.plats.update { table -> table + plats.filter { it.recetteId !in table }.associateBy { it.recetteId } }

    override suspend fun enregistrerArticles(articles: List<ArticleCoursesEntity>) = this.articles.update { table ->
        table + articles.map { article ->
            val ligne = if (article.id == 0L) article.copy(id = ++dernierId) else article.also { dernierId = maxOf(dernierId, it.id) }
            ligne.id to ligne
        }
    }

    override suspend fun changerPortions(recetteId: String, portions: Int) =
        plats.update { table -> table[recetteId]?.let { table + (recetteId to it.copy(portions = portions)) } ?: table }

    override suspend fun cocher(ids: List<Long>, coche: Boolean) =
        articles.update { table -> table.mapValues { (id, article) -> if (id in ids) article.copy(coche = coche) else article } }

    override suspend fun viderPlat(recetteId: String) = articles.update { table -> table.filterValues { it.recetteId != recetteId } }

    override suspend fun supprimerArticles(ids: List<Long>) = articles.update { it - ids.toSet() }

    override suspend fun supprimerPlats(recetteIds: List<String>) {
        plats.update { it - recetteIds.toSet() }
        articles.update { table -> table.filterValues { it.recetteId !in recetteIds } }
    }

    private fun lire() = plats.value.values.sortedWith(compareBy({ it.ajouteLe }, { it.recetteId })).map { plat ->
        PlatAvecArticles(plat, articles.value.values.filter { it.recetteId == plat.recetteId })
    }
}

/** Tables menu et menu_element en mémoire, id auto-incrémentés comme Room */
class FauxMenuDao : MenuDao {
    private val menus = MutableStateFlow<Map<Long, MenuEntity>>(emptyMap())
    private val elements = MutableStateFlow<Map<Pair<Long, PlaceMenu>, MenuElementEntity>>(emptyMap())
    private var dernierId = 0L

    override fun observer(id: Long): Flow<MenuAvecElements?> = combine(menus, elements) { _, _ -> lire(id) }

    override fun observerParIds(ids: List<Long>): Flow<List<MenuAvecElements>> =
        combine(menus, elements) { _, _ -> ids.mapNotNull(::lire) }

    override suspend fun brouillon(): Long? = menus.value.values.filter { !it.garde }.maxOfOrNull { it.id }

    override suspend fun creer(menu: MenuEntity): Long {
        val id = ++dernierId
        menus.update { it + (id to menu.copy(id = id)) }
        return id
    }

    override suspend fun changer(id: Long, occasion: String?, convives: Int) = modifier(id) { it.copy(occasion = occasion, convives = convives) }

    override suspend fun placer(element: MenuElementEntity) = elements.update { it + ((element.menuId to element.place) to element) }

    override suspend fun liberer(menuId: Long, place: PlaceMenu) = elements.update { it - (menuId to place) }

    override suspend fun garder(id: Long) = modifier(id) { it.copy(garde = true) }

    private fun modifier(id: Long, transformation: (MenuEntity) -> MenuEntity) =
        menus.update { table -> table[id]?.let { table + (id to transformation(it)) } ?: table }

    // Room rend une relation dans le désordre
    private fun lire(id: Long) = menus.value[id]?.let { menu ->
        MenuAvecElements(menu, elements.value.values.filter { it.menuId == id }.reversed())
    }
}
