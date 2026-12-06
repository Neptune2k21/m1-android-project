package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.database.dao.CarteDuJourDao
import com.example.m1_android_project.core.database.dao.RecetteDao
import com.example.m1_android_project.core.database.entity.CarteDuJourEntity
import com.example.m1_android_project.core.database.mapper.toDomainOuNull
import com.example.m1_android_project.core.database.mapper.toEntity
import com.example.m1_android_project.core.di.IoDispatcher
import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.Compatibilite
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.ReglesRegimes
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.evaluer
import com.example.m1_android_project.core.model.lireMateriel
import com.example.m1_android_project.core.model.noteFixe
import com.example.m1_android_project.core.model.peutProposer
import com.example.m1_android_project.core.model.peutServir
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.network.cocktaildb.SOURCE_COCKTAILDB
import com.example.m1_android_project.core.network.enPlace
import com.example.m1_android_project.core.network.mealdb.MealDbDataSource
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.state.servie
import java.time.Clock
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Le plat se tire dans un ordre propre à la date ; ce qui est servi reste la journée tant que le profil l'accepte */
@Singleton
class CarteDuJourRepositoryRoom @Inject constructor(
    private val cartes: CarteDuJourDao,
    private val recettes: RecetteDao,
    private val source: MealDbDataSource,
    private val accords: AccordsRepository,
    private val vins: VinRepository,
    private val boissons: BoissonRepository,
    private val desserts: DessertRepository,
    private val regles: ReglesRegimes,
    private val photos: PhotosHorsLigne,
    private val horloge: Clock,
    @IoDispatcher private val io: CoroutineDispatcher,
) : CarteDuJourRepository {

    // La carte et l'onglet Accords ouverts ensemble ne tirent pas deux cartes
    private val verrou = Mutex()

    // Les filtres réussis, le temps de la session : un nouveau tirage ne les redemande pas
    private val filtres = ConcurrentHashMap<String, List<String>>()

    override suspend fun carteDuJour(profil: Profil): UiState<CarteDuJour> = withContext(io) {
        verrou.withLock {
            val date = LocalDate.now(horloge)
            val enregistree = cartes.duJour(date.toString())
            val garde = enregistree?.let { recetteEnCache(it.platId) }?.takeIf { regles.peutProposer(it, profil) }
            val plat = garde ?: when (val tirage = tirerPlat(date, profil)) {
                is ResultatApi.Succes -> tirage.valeur
                is ResultatApi.Echec -> return@withLock UiState.Erreur(tirage.erreur)
            }
            // Un nouveau plat appelle son propre verre et son propre dessert
            val choix = enregistree?.takeIf { garde != null }
            val verre = verre(plat, profil, choix?.verreId)
            val dessert = dessert(plat, profil, choix?.dessertId)

            val ligne = CarteDuJourEntity(date.toString(), plat.id, verre.servie()?.id, dessert.servie()?.id)
            if (ligne != enregistree) cartes.enregistrer(ligne)
            if (enregistree == null) cartes.oublierAvant(date.minusDays(JOURS_SANS_REPETITION).toString())
            photos.garder(listOfNotNull(plat.photoUrl, verre.servie()?.photoUrl, dessert.servie()?.photoUrl))
            UiState.Contenu(CarteDuJour(date, plat, verre, dessert))
        }
    }

    /** Par lots dans l'ordre du jour : le premier plat faisable avec le matériel du profil, à défaut le premier qui convient */
    private suspend fun tirerPlat(date: LocalDate, profil: Profil): ResultatApi<Recette> = coroutineScope {
        val categories = CATEGORIES_PLATS.filter { regles.evaluer(emptyList(), it, profil) !is Compatibilite.Signalee }
        val enCache = recettes.parCategories(categories).mapNotNull { it.toDomainOuNull() }.associateBy { it.id }
        val parCategorie = categories.map { async { filtre(it) } }.awaitAll()
        val enLigne = parCategorie.flatMap { (it as? ResultatApi.Succes)?.valeur.orEmpty() }
        var erreur = parCategorie.firstNotNullOfOrNull { (it as? ResultatApi.Echec)?.erreur }.takeIf { enLigne.isEmpty() }

        val servis = cartes.platsDepuis(date.minusDays(JOURS_SANS_REPETITION).toString()).toSet()
        // Un plat déjà servi ne revient qu'à défaut d'autre, plutôt qu'une ardoise hors ligne
        var restants = (enCache.keys + enLigne).sortedByDescending { noteFixe("carte:$date", it) }.sortedBy { it in servis }

        var secours: Recette? = null
        var lots = 0
        while (restants.isNotEmpty() && lots < LOTS_MAX && (lots < LOTS_FAISABLES || secours == null)) {
            // Sans réseau, au départ ou en route, on tire dans le cache
            if (erreur != null) restants = restants.filter { it in enCache }
            val fiches = restants.take(LOT).map { id ->
                async { enCache[id]?.let { ResultatApi.Succes(it) } ?: if (erreur == null) telecharger(id) else null }
            }.awaitAll()
            restants = restants.drop(LOT)
            lots++
            erreur = erreur ?: fiches.firstNotNullOfOrNull { (it as? ResultatApi.Echec)?.erreur }
            val proposables = fiches.mapNotNull { fiche -> (fiche as? ResultatApi.Succes)?.valeur?.takeIf { regles.peutProposer(it, profil) } }
            proposables.firstOrNull { faisable(it, profil) }?.let { return@coroutineScope ResultatApi.Succes(it) }
            secours = secours ?: proposables.firstOrNull()
        }
        secours?.let { ResultatApi.Succes(it) } ?: ResultatApi.Echec(erreur ?: AppError.Introuvable)
    }

    private suspend fun filtre(categorie: String): ResultatApi<List<String>> =
        filtres[categorie]?.let { ResultatApi.Succes(it) } ?: when (val reponse = source.parCategorie(categorie)) {
            is ResultatApi.Succes -> ResultatApi.Succes(reponse.valeur.map { it.id }.also { filtres[categorie] = it })
            is ResultatApi.Echec -> reponse
        }

    /** Le verre gardé s'il convient encore, sinon celui de la table : le vin, ou la première boisson sans alcool qui convient */
    private suspend fun verre(plat: Recette, profil: Profil, choisi: String?): Place<Boisson> {
        choisi?.let { boisson(it) }?.takeIf { convient(it, profil) }?.let { return Place.Servie(it) }
        val accord = try {
            accords.accords(plat, profil)
        } catch (annulation: CancellationException) {
            throw annulation
        } catch (_: Exception) {
            return Place.Indisponible(AppError.Serveur)
        }
        if (profil.peutVoirAlcool() && accord.vins.isNotEmpty()) {
            return vin(accord.vins.first())?.let { Place.Servie(it) } ?: Place.Indisponible(AppError.Serveur)
        }
        var cause: AppError? = null
        for (id in accord.mocktails) {
            when (val etat = cocktail(id)) {
                is UiState.Contenu -> if (regles.peutServir(etat.donnees, profil, alcoolPermis = false)) return Place.Servie(etat.donnees)
                is UiState.Erreur -> cause = cause ?: etat.cause
                UiState.Chargement -> Unit
            }
        }
        return cause?.let { Place.Indisponible(it) } ?: Place.Vide
    }

    private suspend fun dessert(plat: Recette, profil: Profil, choisi: String?): Place<Recette> {
        choisi?.let { recetteEnCache(it) }?.takeIf { regles.peutProposer(it, profil) }?.let { return Place.Servie(it) }
        return desserts.dessertPour(plat, profil).enPlace()
    }

    private fun convient(boisson: Boisson, profil: Profil): Boolean = when (boisson) {
        is Vin -> profil.peutVoirAlcool()
        is Cocktail -> regles.peutServir(boisson, profil, alcoolPermis = profil.peutVoirAlcool())
    }

    private fun faisable(plat: Recette, profil: Profil): Boolean =
        profil.equipements.isEmpty() || profil.equipements.containsAll(lireMateriel(plat.etapes))

    private suspend fun boisson(id: String): Boisson? =
        if (id.startsWith("$SOURCE_COCKTAILDB:")) (cocktail(id) as? UiState.Contenu)?.donnees else vin(id)

    // Le cache répond d'abord ; sinon la fiche est téléchargée et gardée
    private suspend fun cocktail(id: String): UiState<Cocktail> = boissons.observerCocktail(id).first { it !is UiState.Chargement }

    private suspend fun vin(id: String): Vin? = try {
        vins.vin(id)
    } catch (annulation: CancellationException) {
        throw annulation
    } catch (_: Exception) {
        null
    }

    private suspend fun recetteEnCache(id: String): Recette? = recettes.observerParId(id).first()?.toDomainOuNull()

    // Chaque fiche ouverte reste en cache : le tirage hors ligne s'en sert
    private suspend fun telecharger(id: String): ResultatApi<Recette?> =
        source.fiche(id).also { reponse ->
            if (reponse is ResultatApi.Succes) reponse.valeur?.let { recettes.enregistrer(it.toEntity(horloge.millis())) }
        }

    private companion object {
        /** Les catégories MealDB d'un plat : ni dessert, ni entrée, ni accompagnement, ni petit-déjeuner, ni divers (huiles, sauces, pains) */
        val CATEGORIES_PLATS = listOf("Beef", "Chicken", "Lamb", "Goat", "Pork", "Seafood", "Pasta", "Vegetarian", "Vegan")
        const val JOURS_SANS_REPETITION = 30L
        const val LOT = 4
        const val LOTS_FAISABLES = 5
        const val LOTS_MAX = 10
    }
}
