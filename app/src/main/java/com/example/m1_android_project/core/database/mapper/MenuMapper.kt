package com.example.m1_android_project.core.database.mapper

import com.example.m1_android_project.core.database.entity.MenuAvecElements
import com.example.m1_android_project.core.database.entity.MenuElementEntity
import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu

fun MenuAvecElements.toDomain(): Menu = Menu(
    id = menu.id,
    occasion = menu.occasion,
    convives = menu.convives,
    elements = elements.sortedBy { it.place }.associate { it.place to ElementMenu(it.elementId, it.nom, it.photoUrl, it.parAccord) },
    creeLe = menu.creeLe,
    garde = menu.garde,
)

fun ElementMenu.toEntity(menuId: Long, place: PlaceMenu): MenuElementEntity =
    MenuElementEntity(menuId, place, id, nom, photoUrl, parAccord)
