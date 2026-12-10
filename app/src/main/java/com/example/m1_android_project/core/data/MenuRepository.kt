package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import kotlinx.coroutines.flow.Flow

/** Les menus composés, gardés sur le téléphone ; un seul brouillon à la fois */
interface MenuRepository {
    fun observer(id: Long): Flow<Menu?>

    /** Dans l'ordre des ids, sans ceux qui n'existent pas */
    fun observerParIds(ids: List<Long>): Flow<List<Menu>>

    /** Le menu en cours, créé vide s'il n'y en a pas */
    suspend fun brouillon(): Long

    /** Une occasion vide revient au jour de création ; les convives restent dans Menu.CONVIVES */
    suspend fun changer(id: Long, occasion: String?, convives: Int)

    /** Null libère la place */
    suspend fun placer(id: Long, place: PlaceMenu, element: ElementMenu?)

    /** Mis en favori ou envoyé aux courses ->il n'est plus repris comme brouillon */
    suspend fun garder(id: Long)
}

internal fun nettoyerOccasion(occasion: String?): String? = occasion?.trim()?.ifEmpty { null }
