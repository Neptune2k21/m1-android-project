package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Recette
import kotlinx.coroutines.flow.Flow

/** Les courses rangées par plat, gardées sur le téléphone */
interface CoursesRepository {
    /** Dans l'ordre d'ajout */
    val plats: Flow<List<PlatCourses>>

    /** Ingrédients à acheter, quantités de la recette ; un plat déjà présent est remplacé et reste dans son menu */
    suspend fun ajouterPlat(recette: Recette, portions: Int, ingredients: List<Ingredient> = recette.ingredients)

    /** Tous les ingrédients, aux convives ; renvoyé, le menu remplace ses plats d'avant */
    suspend fun envoyerMenu(menuId: Long, plats: List<Recette>, convives: Int)

    suspend fun changerPortions(recetteId: String, portions: Int)

    suspend fun cocher(ids: List<Long>, coche: Boolean)

    /** Un plat sans article restant s'en va aussi ; renvoie de quoi les remettre */
    suspend fun retirerArticles(ids: List<Long>): List<PlatCourses>

    suspend fun retirerPlat(recetteId: String): List<PlatCourses>

    /** Annule un retrait : plats et articles reprennent leur place */
    suspend fun remettre(plats: List<PlatCourses>)
}
