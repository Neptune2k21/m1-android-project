package com.example.m1_android_project.menu

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.example.m1_android_project.R
import com.example.m1_android_project.core.data.CATEGORIE_DESSERT
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import java.time.Instant
import java.time.ZoneId

/** Clé du savedStateHandle où Explorer rend la fiche choisie */
const val CLE_CHOIX_MENU = "choix_menu"

/** Plat mealdb:52777 */
fun encoderChoix(place: PlaceMenu, idFiche: String): String = "${place.name} $idFiche"

fun decoderChoix(choix: String): Pair<PlaceMenu, String>? {
    val (place, id) = choix.split(' ', limit = 2).takeIf { it.size == 2 } ?: return null
    return PlaceMenu.entries.firstOrNull { it.name == place }?.let { it to id }
}

/** Catégorie MealDB filtrée dans Explorer */
val PlaceMenu.categorie: String?
    get() = when (this) {
        PlaceMenu.Entree -> CATEGORIE_ENTREE
        PlaceMenu.Dessert -> CATEGORIE_DESSERT
        PlaceMenu.Plat, PlaceMenu.Boisson -> null
    }

@get:StringRes
val PlaceMenu.libelle: Int
    get() = when (this) {
        PlaceMenu.Entree -> R.string.menu_place_entree
        PlaceMenu.Plat -> R.string.menu_place_plat
        PlaceMenu.Dessert -> R.string.menu_place_dessert
        PlaceMenu.Boisson -> R.string.menu_place_boisson
    }

@get:StringRes
val PlaceMenu.choisir: Int
    get() = when (this) {
        PlaceMenu.Entree -> R.string.menu_choisir_entree
        PlaceMenu.Plat -> R.string.menu_choisir_plat
        PlaceMenu.Dessert -> R.string.menu_choisir_dessert
        PlaceMenu.Boisson -> R.string.menu_choisir_boisson
    }

/** Sans occasion ->le jour et le moment de création, Jeudi soir */
@Composable
fun libelleOccasion(menu: Menu): String {
    menu.occasion?.let { return it }
    val creation = Instant.ofEpochMilli(menu.creeLe).atZone(ZoneId.systemDefault())
    val jour = stringArrayResource(R.array.menu_jours)[creation.dayOfWeek.ordinal]
    return stringResource(if (creation.hour < HEURE_DU_SOIR) R.string.menu_occasion_midi else R.string.menu_occasion_soir, jour)
}

/** Samedi soir · 6 convives */
@Composable
fun occasionEtConvives(menu: Menu): String =
    stringResource(R.string.menu_occasion_convives, libelleOccasion(menu), pluralStringResource(R.plurals.menu_convives, menu.convives, menu.convives))

private const val CATEGORIE_ENTREE = "Starter"
private const val HEURE_DU_SOIR = 15
