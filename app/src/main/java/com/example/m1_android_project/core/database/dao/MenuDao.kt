package com.example.m1_android_project.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.m1_android_project.core.database.entity.MenuAvecElements
import com.example.m1_android_project.core.database.entity.MenuElementEntity
import com.example.m1_android_project.core.database.entity.MenuEntity
import com.example.m1_android_project.core.model.PlaceMenu
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {
    @Transaction
    @Query("SELECT * FROM menu WHERE id = :id")
    fun observer(id: Long): Flow<MenuAvecElements?>

    @Transaction
    @Query("SELECT * FROM menu WHERE id IN (:ids)")
    fun observerParIds(ids: List<Long>): Flow<List<MenuAvecElements>>

    @Query("SELECT id FROM menu WHERE garde = 0 ORDER BY id DESC LIMIT 1")
    suspend fun brouillon(): Long?

    @Insert
    suspend fun creer(menu: MenuEntity): Long

    @Query("UPDATE menu SET occasion = :occasion, convives = :convives WHERE id = :id")
    suspend fun changer(id: Long, occasion: String?, convives: Int)

    @Upsert
    suspend fun placer(element: MenuElementEntity)

    @Query("DELETE FROM menu_element WHERE menuId = :menuId AND place = :place")
    suspend fun liberer(menuId: Long, place: PlaceMenu)

    @Query("UPDATE menu SET garde = 1 WHERE id = :id")
    suspend fun garder(id: Long)
}
