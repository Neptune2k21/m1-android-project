package com.example.m1_android_project.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.m1_android_project.core.data.NettoyageCache
import com.example.m1_android_project.core.database.entity.BoissonEntity
import com.example.m1_android_project.core.database.entity.CarteDuJourEntity
import com.example.m1_android_project.core.database.entity.MenuElementEntity
import com.example.m1_android_project.core.database.entity.MenuEntity
import com.example.m1_android_project.core.database.entity.PlatCoursesEntity
import com.example.m1_android_project.core.database.entity.RecetteEntity
import com.example.m1_android_project.core.model.PlaceMenu
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** La vraie requête Room : seules les fiches anciennes que rien ne cite s'en vont */
@RunWith(AndroidJUnit4::class)
class NettoyageCacheTest {
    private val maintenant = Instant.parse("2026-12-12T12:00:00Z")
    private val horloge = Clock.fixed(maintenant, ZoneOffset.UTC)
    private val ancienne = maintenant.minus(Duration.ofDays(31)).toEpochMilli()
    private val recente = maintenant.minus(Duration.ofDays(29)).toEpochMilli()
    private lateinit var base: TableDatabase

    @Before
    fun ouvrir() {
        base = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), TableDatabase::class.java).build()
    }

    @After
    fun fermer() = base.close()

    @Test
    fun une_fiche_de_plus_de_30_jours_que_rien_ne_cite_s_en_va() = runBlocking {
        recette("mealdb:ancienne", ancienne)
        recette("mealdb:recente", recente)
        boisson("cocktaildb:ancien", ancienne)
        boisson("cocktaildb:recent", recente)

        assertEquals(2, nettoyer())

        assertEquals(setOf("mealdb:recente"), recettesRestantes())
        assertEquals(setOf("cocktaildb:recent"), boissonsRestantes())
    }

    @Test
    fun un_favori_un_menu_la_carte_ou_les_courses_gardent_la_fiche_sans_limite() = runBlocking {
        listOf("favori", "menu", "carte", "dessert", "courses", "seule").forEach { recette("mealdb:$it", ancienne) }
        listOf("favori", "menu", "verre", "seul").forEach { boisson("cocktaildb:$it", ancienne) }

        base.favorisDao().basculer("plat", "mealdb:favori", recente)
        base.favorisDao().basculer("boisson", "cocktaildb:favori", recente)
        val menu = base.menuDao().creer(MenuEntity(occasion = null, convives = 4, creeLe = recente, garde = false))
        base.menuDao().placer(MenuElementEntity(menu, PlaceMenu.Plat, "mealdb:menu", "Plat", null, parAccord = false))
        base.menuDao().placer(MenuElementEntity(menu, PlaceMenu.Boisson, "cocktaildb:menu", "Boisson", null, parAccord = true))
        base.carteDuJourDao().enregistrer(CarteDuJourEntity("2026-12-12", "mealdb:carte", "cocktaildb:verre", "mealdb:dessert"))
        // Une carte sans verre ni dessert : un NULL ne doit pas tout bloquer
        base.carteDuJourDao().enregistrer(CarteDuJourEntity("2026-12-11", "mealdb:carte", null, null))
        base.coursesDao().enregistrerPlat(PlatCoursesEntity("mealdb:courses", "Plat", null, 4, 4, recente))

        assertEquals(2, nettoyer())

        assertEquals(setOf("mealdb:favori", "mealdb:menu", "mealdb:carte", "mealdb:dessert", "mealdb:courses"), recettesRestantes())
        assertEquals(setOf("cocktaildb:favori", "cocktaildb:menu", "cocktaildb:verre"), boissonsRestantes())
    }

    private suspend fun nettoyer() = NettoyageCache(base.cacheDao(), horloge, Dispatchers.Unconfined).nettoyer()

    private suspend fun recette(id: String, date: Long) =
        base.recetteDao().enregistrer(RecetteEntity(id, id, null, null, null, null, 4, "[]", "[]", date))

    private suspend fun boisson(id: String, date: Long) = base.boissonDao().enregistrer(
        BoissonEntity(id, id, null, "cocktail", false, null, null, null, null, null, null, null, null, date),
    )

    private suspend fun recettesRestantes() = base.recetteDao().observerParIds(TOUS_PLATS).first().map { it.id }.toSet()

    private suspend fun boissonsRestantes() = base.boissonDao().observerParIds(TOUTES_BOISSONS).first().map { it.id }.toSet()

    private companion object {
        val TOUS_PLATS = listOf("ancienne", "recente", "favori", "menu", "carte", "dessert", "courses", "seule").map { "mealdb:$it" }
        val TOUTES_BOISSONS = listOf("ancien", "recent", "favori", "menu", "verre", "seul").map { "cocktaildb:$it" }
    }
}
