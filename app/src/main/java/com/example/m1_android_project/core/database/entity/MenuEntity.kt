package com.example.m1_android_project.core.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.m1_android_project.core.model.PlaceMenu

@Entity(tableName = "menu")
data class MenuEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val occasion: String?,
    val convives: Int,
    val creeLe: Long,
    val garde: Boolean,
)

/** Nom et photo recopiés ->le menu se lit sans charger ses fiches */
@Entity(
    tableName = "menu_element",
    primaryKeys = ["menuId", "place"],
    foreignKeys = [
        ForeignKey(
            entity = MenuEntity::class,
            parentColumns = ["id"],
            childColumns = ["menuId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class MenuElementEntity(
    val menuId: Long,
    val place: PlaceMenu,
    val elementId: String,
    val nom: String,
    val photoUrl: String?,
    val parAccord: Boolean,
)

data class MenuAvecElements(
    @Embedded val menu: MenuEntity,
    @Relation(parentColumn = "id", entityColumn = "menuId")
    val elements: List<MenuElementEntity>,
)
