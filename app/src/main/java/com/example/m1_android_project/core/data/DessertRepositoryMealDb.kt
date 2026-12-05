package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.mapper.toDomainOuNull
import com.example.m1_android_project.core.database.mapper.toEntity
import com.example.m1_android_project.core.di.IoDispatcher
import com.example.m1_android_project.core.model.Apercu
import com.example.m1_android_project.core.model.Compatibilite
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.ReglesRegimes
import com.example.m1_android_project.core.model.contientAlcool
import com.example.m1_android_project.core.model.evaluer
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.model.regionDe
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.mealdb.MealDbDataSource
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

/** Les filtres disent d'où vient un dessert, sa fiche dit s'il convient : on ne l'ouvre qu'à son tour */
@Singleton
class DessertRepositoryMealDb @Inject constructor(
    private val dao: RecetteDao,
    private val source: MealDbDataSource,
    private val regles: ReglesRegimes,
    @IoDispatcher private val io: CoroutineDispatcher,
) : DessertRepository {

    // Les filtres réussis, le temps de la session
    private val filtres = ConcurrentHashMap<String, Set<String>>()

    override suspend fun dessertPour(recette: Recette, profil: Profil): ResultatApi<Recette?> = withContext(io) {
        if (recette.categorie == CATEGORIE_DESSERT) return@withContext ResultatApi.Succes(null)

        val enCache = dao.parCategorie(CATEGORIE_DESSERT).mapNotNull { it.toDomainOuNull() }.associateBy { it.id }
        val enLigne = filtre(CATEGORIE_DESSERT) { source.parCategorie(CATEGORIE_DESSERT) }
        val voisins = voisins(recette.pays)
        var erreur = (enLigne as? ResultatApi.Echec)?.erreur

        fun palier(id: String) = minOf(enCache[id]?.let { palier(recette.pays, it.pays) } ?: AILLEURS, voisins[id] ?: AILLEURS)

        val candidats = (enCache.keys + (enLigne as? ResultatApi.Succes)?.valeur.orEmpty()) - recette.id
        val ordre = candidats.sortedWith(compareBy<String> { palier(it) }.thenByDescending { note(recette.id, it) })

        for (lot in ordre.chunked(LOT)) {
            val fiches = coroutineScope {
                lot.map { id -> async { enCache[id]?.let { ResultatApi.Succes(it) } ?: if (erreur == null) telecharger(id) else null } }
                    .awaitAll()
            }
            // Coupé en route : on finit avec le cache
            erreur = erreur ?: fiches.firstNotNullOfOrNull { (it as? ResultatApi.Echec)?.erreur }
            val choisi = fiches.firstNotNullOfOrNull { fiche ->
                if (fiche is ResultatApi.Succes) fiche.valeur?.takeIf { convient(it, profil) } else null
            }
            if (choisi != null) return@withContext ResultatApi.Succes(choisi)
        }
        erreur?.let { ResultatApi.Echec(it) } ?: ResultatApi.Succes(null)
    }

    private fun convient(dessert: Recette, profil: Profil): Boolean =
        regles.evaluer(dessert, profil) !is Compatibilite.Signalee &&
            (profil.peutVoirAlcool() || !regles.contientAlcool(dessert))

    /** Palier des recettes du pays et de sa région, d'après les filtres */
    private suspend fun voisins(pays: String?): Map<String, Int> {
        val region = regionDe(pays) ?: return emptyMap()
        val parPays = coroutineScope {
            region.pays.map { code -> async { code to filtre("pays:$code") { source.parCodePays(code) } } }.awaitAll()
        }
        val paliers = mutableMapOf<String, Int>()
        for ((code, reponse) in parPays) {
            val palier = if (code == pays) MEME_PAYS else MEME_REGION
            (reponse as? ResultatApi.Succes)?.valeur.orEmpty().forEach { id -> paliers[id] = minOf(paliers[id] ?: palier, palier) }
        }
        return paliers
    }

    private suspend fun filtre(cle: String, appel: suspend () -> ResultatApi<List<Apercu>>): ResultatApi<Set<String>> =
        filtres[cle]?.let { ResultatApi.Succes(it) } ?: when (val reponse = appel()) {
            is ResultatApi.Succes -> ResultatApi.Succes(reponse.valeur.map { it.id }.toSet().also { filtres[cle] = it })
            is ResultatApi.Echec -> reponse
        }

    // Chaque fiche ouverte reste en cache : le dessert s'ouvre ensuite hors ligne
    private suspend fun telecharger(id: String): ResultatApi<Recette?> =
        source.fiche(id).also { reponse ->
            if (reponse is ResultatApi.Succes) reponse.valeur?.let { dao.enregistrer(it.toEntity(System.currentTimeMillis())) }
        }

    private companion object {
        const val MEME_PAYS = 0
        const val MEME_REGION = 1
        const val AILLEURS = 2
        const val LOT = 4

        fun palier(pays: String?, autre: String?): Int = when {
            pays == null || autre == null -> AILLEURS
            pays == autre -> MEME_PAYS
            regionDe(pays) != null && regionDe(pays) == regionDe(autre) -> MEME_REGION
            else -> AILLEURS
        }

        /** Note fixe du couple : le mieux noté le reste dans n'importe quel sous-ensemble, le cache hors ligne compris */
        fun note(plat: String, dessert: String): Int {
            var h = "$plat|$dessert".hashCode()
            h = (h xor (h ushr 16)) * 0x85ebca6b.toInt()
            h = (h xor (h ushr 13)) * 0xc2b2ae35.toInt()
            return h xor (h ushr 16)
        }
    }
}
