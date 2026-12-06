package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError

/** Exploration réseau uniquement : ouvrir une fiche passe ensuite par RecetteRepository. */
interface ExplorerRepository {
    suspend fun categories(): ResultatApi<List<Categorie>>
    suspend fun pays(): ResultatApi<List<Pays>>
    suspend fun rechercher(texte: String, categorie: String?, pays: String?): ResultatApi<RecherchePlats>
    suspend fun fiche(id: String): ResultatApi<Recette?>
}

data class RecherchePlats(
    val candidats: List<Apercu>,
    val fiches: List<Recette> = emptyList(),
    val erreur: AppError? = null,
)
