package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.network.ResultatApi

/** Catégorie MealDB des desserts, telle que l'attend le filtre */
const val CATEGORIE_DESSERT = "Dessert"

/** Même pays, sinon même région, sinon ailleurs : un plat donne toujours le même dessert */
interface DessertRepository {
    /** Succes(null) : rien ne convient ou le plat est un dessert ; Echec : hors ligne, rien en cache ne convient */
    suspend fun dessertPour(recette: Recette, profil: Profil): ResultatApi<Recette?>
}
