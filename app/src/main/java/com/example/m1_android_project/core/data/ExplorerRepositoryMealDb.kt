package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.mealdb.MealDbDataSource
import com.example.m1_android_project.core.network.mealdb.CodesPays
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
            val resultat = if (pays != null) source.parPays(paysPourFiltre(pays)) else source.parCategorie(categorie ?: "Vegetarian")
            return when (resultat) {
                is ResultatApi.Echec -> resultat
                is ResultatApi.Succes -> ResultatApi.Succes(RecherchePlats(resultat.valeur.distinctBy { it.id }))
            }
        }
        val origine = origineRecherchee(texte)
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

    private fun origineRecherchee(texte: String): String {
        val saisie = normaliser(texte)
        fun Pays.noms() = listOfNotNull(nom, origineCulinaire, code?.let(::nomPays), code?.let(CodesPays::nom)).map(::normaliser)
        paysConnus.firstOrNull { saisie in it.noms() }?.let { return it.nomPourFiltre() }
        if (saisie.length >= 3) {
            paysConnus.filter { pays -> pays.noms().any { it.startsWith(saisie) } }
                .singleOrNull()?.let { return it.nomPourFiltre() }
        }
        // La recherche reste utilisable même si la liste des pays n'a pas encore répondu.
        val code = Locale.getISOCountries().firstOrNull {
            saisie == normaliser(nomPays(it)) || saisie == normaliser(CodesPays.nom(it))
        }
        return code?.let(CodesPays::nom) ?: texte.trim()
    }

    private fun paysPourFiltre(origine: String): String =
        paysConnus.firstOrNull { it.origineCulinaire == origine }?.nomPourFiltre() ?: origine

    private fun Pays.nomPourFiltre(): String = code?.let(CodesPays::nom) ?: nom

    private fun normaliser(texte: String) = Normalizer.normalize(texte.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
}
