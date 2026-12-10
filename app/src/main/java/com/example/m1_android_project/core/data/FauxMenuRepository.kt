package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Menus en mémoire, même contrat que les vrais, pour coder l'écran et les favoris sans Room */
class FauxMenuRepository(depart: List<Menu> = emptyList()) : MenuRepository {
    private val menus = MutableStateFlow(depart.associateBy { it.id })
    private var dernierId = depart.maxOfOrNull { it.id } ?: 0

    override fun observer(id: Long): Flow<Menu?> = menus.map { it[id] }

    override fun observerParIds(ids: List<Long>): Flow<List<Menu>> = menus.map { table -> ids.mapNotNull { table[it] } }

    override suspend fun brouillon(): Long {
        menus.value.values.filter { !it.garde }.maxOfOrNull { it.id }?.let { return it }
        val menu = Menu(++dernierId, occasion = null, convives = Menu.CONVIVES_PAR_DEFAUT, elements = emptyMap(), creeLe = dernierId)
        menus.update { it + (menu.id to menu) }
        return menu.id
    }

    override suspend fun changer(id: Long, occasion: String?, convives: Int) =
        modifier(id) { it.copy(occasion = nettoyerOccasion(occasion), convives = convives.coerceIn(Menu.CONVIVES)) }

    override suspend fun placer(id: Long, place: PlaceMenu, element: ElementMenu?) = modifier(id) { menu ->
        menu.copy(elements = (if (element == null) menu.elements - place else menu.elements + (place to element)).toSortedMap())
    }

    override suspend fun garder(id: Long) = modifier(id) { it.copy(garde = true) }

    private fun modifier(id: Long, transformation: (Menu) -> Menu) = menus.update { table ->
        table[id]?.let { table + (id to transformation(it)) } ?: table
    }
}
