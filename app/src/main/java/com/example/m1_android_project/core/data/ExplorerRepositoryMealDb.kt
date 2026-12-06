package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.mealdb.MealDbDataSource
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class ExplorerRepositoryMealDb @Inject constructor(private val source: MealDbDataSource) : ExplorerRepository {
    private var paysConnus = emptyList<Pays>()

    override suspend fun categories() = source.categories()
    override suspend fun pays(): ResultatApi<List<Pays>> = source.pays().also {
        if (it is ResultatApi.Succes) paysConnus = it.valeur
    }
    override suspend fun fiche(id: String) = source.fiche(id)

    override suspend fun rechercher(texte: String, categorie: String?, pays: String?): ResultatApi<RecherchePlats> {
        if (texte.isBlank()) {
            val resultat = if (pays != null) source.parPays(pays) else source.parCategorie(categorie ?: "Vegetarian")
            return when (resultat) {
                is ResultatApi.Echec -> resultat
                is ResultatApi.Succes -> ResultatApi.Succes(RecherchePlats(resultat.valeur.distinctBy { it.id }))
            }
        }
        val origine = paysConnus.firstOrNull { paysConnu ->
            listOfNotNull(paysConnu.nom, paysConnu.origineCulinaire, paysConnu.code?.let(::nomPays))
                .any { normaliser(it) == normaliser(texte) }
        }?.origineCulinaire ?: texte
        return coroutineScope {
            val nom = async { source.chercher(texte) }
            val ingredient = async { source.parIngredient(texte) }
            val paysRecherche = async { source.parPays(origine) }
            val recettes = nom.await()
            val listes = listOf(ingredient.await(), paysRecherche.await())
            val erreur = (listOf(recettes) + listes).filterIsInstance<ResultatApi.Echec>().firstOrNull()?.erreur
            if (recettes is ResultatApi.Echec && listes.all { it is ResultatApi.Echec }) {
                ResultatApi.Echec(requireNotNull(erreur))
            } else {
                val fiches = (recettes as? ResultatApi.Succes)?.valeur.orEmpty()
                val apercus = fiches.map { Apercu(it.id, it.nom, it.photoUrl) } +
                    listes.flatMap { (it as? ResultatApi.Succes)?.valeur.orEmpty() }
                ResultatApi.Succes(RecherchePlats(apercus.distinctBy { it.id }, fiches, erreur))
            }
        }
    }

    private fun normaliser(texte: String) = Normalizer.normalize(texte.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
}
