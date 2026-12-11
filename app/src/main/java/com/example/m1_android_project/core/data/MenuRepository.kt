package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import kotlinx.coroutines.flow.Flow

/** Un seul brouillon à la fois */
interface MenuRepository {
    fun observer(id: Long): Flow<Menu?>

    /** Dans l'ordre des ids, sans les absents */
    fun observerParIds(ids: List<Long>): Flow<List<Menu>>

    /** Le menu en cours, créé vide s'il n'y en a pas */
    suspend fun brouillon(): Long

    /** Occasion vide ->null, convives bornés à Menu.CONVIVES */
    suspend fun changer(id: Long, occasion: String?, convives: Int)

    /** Null libère la place */
    suspend fun placer(id: Long, place: PlaceMenu, element: ElementMenu?)

    /** Après le cœur ou les courses ->n'est plus le brouillon */
    suspend fun garder(id: Long)
}

internal fun nettoyerOccasion(occasion: String?): String? = occasion?.trim()?.ifEmpty { null }
