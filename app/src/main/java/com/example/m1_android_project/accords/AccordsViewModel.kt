package com.example.m1_android_project.accords

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.AccordsRepository
import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.CarteDuJourRepository
import com.example.m1_android_project.core.data.DessertRepository
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.data.VinRepository
import com.example.m1_android_project.core.model.Accords
import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.ReglesRegimes
import com.example.m1_android_project.core.model.noteFixe
import com.example.m1_android_project.core.model.peutServir
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.network.enPlace
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.state.map
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Le plat ne bouge pas : les verres et le dessert suivent le profil et le service choisi */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AccordsViewModel @Inject constructor(
    navigation: SavedStateHandle,
    recettes: RecetteRepository,
    profils: ProfilRepository,
    cartes: CarteDuJourRepository,
    private val accords: AccordsRepository,
    private val vins: VinRepository,
    private val boissons: BoissonRepository,
    private val desserts: DessertRepository,
    private val regles: ReglesRegimes,
) : ViewModel() {

    /** Argument de Routes.Table ; l'onglet seul montre le plat de la carte du jour */
    private val id: String? = navigation["id"]

    private val essais = MutableStateFlow(0)
    private val choixAlcool = MutableStateFlow(true)
    private val profil = profils.profil.distinctUntilChanged()

    private val plat: Flow<UiState<Recette>> = essais.flatMapLatest {
        id?.let(recettes::observerRecette) ?: profil.mapLatest { cartes.carteDuJour(it).map { carte -> carte.plat } }
    }.shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    // Un rafraîchissement de la fiche ne relance pas les accords
    private val recette = plat.map { (it as? UiState.Contenu)?.donnees }.filterNotNull().distinctUntilChanged()

    private val verres: Flow<Verres> = combine(recette, profil, choixAlcool, essais) { recette, profil, choix, _ ->
        Triple(recette, profil, choix && profil.peutVoirAlcool())
    }.flatMapLatest { (recette, profil, avecAlcool) -> verres(recette, profil, avecAlcool) }.onStart { emit(Verres()) }

    // Servi sans alcool, le dessert l'est aussi ; il ne s'efface pas pendant qu'on vérifie
    private var dernierDessert: Place<Recette> = Place.EnCours
    private val dessert: Flow<Place<Recette>> = combine(recette, profil, choixAlcool, essais) { recette, profil, choix, essai ->
        val sansAlcool = profil.peutVoirAlcool() && !choix
        Triple(recette, if (sansAlcool) profil.copy(preferenceBoissons = PreferenceBoissons.SansAlcool) else profil, essai)
    }.distinctUntilChanged().flatMapLatest { (recette, profil) ->
        flow {
            if (dernierDessert !is Place.Servie) emit(Place.EnCours)
            emit(desserts.dessertPour(recette, profil).enPlace().also { dernierDessert = it })
        }
    }.onStart { emit(Place.EnCours) }

    val etat: StateFlow<UiState<TableDressee>> = combine(plat, profil, choixAlcool, verres, dessert) { plat, profil, choix, verres, dessert ->
        when (plat) {
            UiState.Chargement -> UiState.Chargement
            is UiState.Erreur -> plat
            is UiState.Contenu -> {
                val selecteur = profil.peutVoirAlcool()
                val avecAlcool = selecteur && choix
                // Des verres choisis pour l'autre service ne restent pas affichés
                val aJour = verres.avecAlcool == avecAlcool
                val table = TableDressee(
                    plat.donnees,
                    selecteur,
                    avecAlcool,
                    if (aJour) verres.verre else Place.EnCours,
                    if (aJour) verres.cocktail else Place.EnCours,
                    dessert,
                )
                UiState.Contenu(table, plat.erreur)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Chargement)

    fun choisirAlcool(avecAlcool: Boolean) {
        choixAlcool.value = avecAlcool
    }

    // Relance le plat, les accords et le dessert
    fun reessayer() = essais.update { it + 1 }

    /** Les deux verres et le service pour lequel ils ont été choisis */
    private data class Verres(
        val avecAlcool: Boolean? = null,
        val verre: Place<Boisson> = Place.EnCours,
        val cocktail: Place<Cocktail> = Place.EnCours,
    )

    private fun verres(plat: Recette, profil: Profil, avecAlcool: Boolean): Flow<Verres> = flow {
        emit(Verres(avecAlcool))
        val accord = lireAccords(plat, profil) ?: return@flow emit(Verres(avecAlcool, INDISPONIBLE, INDISPONIBLE))
        if (avecAlcool && accord.vins.isNotEmpty()) {
            val vin = lireVin(accord.vins.first())
            emitAll(choisir(accord.cocktails, plat, profil, alcoolPermis = true).map { (cocktail, _) -> Verres(avecAlcool, vin, cocktail) })
        } else {
            emitAll(choisir(accord.mocktails, plat, profil, alcoolPermis = false).map { (verre, cocktail) -> Verres(avecAlcool, verre, cocktail) })
        }
    }

    /** La première boisson qui convient au profil, puis une autre de la liste qui change d'un plat à l'autre */
    private fun choisir(ids: List<String>, plat: Recette, profil: Profil, alcoolPermis: Boolean): Flow<Pair<Place<Cocktail>, Place<Cocktail>>> {
        if (ids.isEmpty()) return flowOf(Place.Vide to Place.Vide)
        return combine(ids.map { boissons.observerCocktail(it) }) { etats ->
            if (etats.any { it is UiState.Chargement }) return@combine Place.EnCours to Place.EnCours
            // Une boisson sans alcool mal rangée ne passe jamais
            val servies = etats.mapNotNull { if (it is UiState.Contenu) it.donnees else null }
                .filter { regles.peutServir(it, profil, alcoolPermis) }
            val cause = etats.firstNotNullOfOrNull { (it as? UiState.Erreur)?.cause }
            val premiere = servies.firstOrNull()
            val seconde = servies.drop(1).maxByOrNull { noteFixe(plat.id, it.id) }
            premiere.enPlace(cause) to seconde.enPlace(cause)
        }
    }

    private fun Cocktail?.enPlace(cause: AppError?): Place<Cocktail> = when {
        this != null -> Place.Servie(this)
        cause != null -> Place.Indisponible(cause)
        else -> Place.Vide
    }

    // Le catalogue local illisible : le plat reste, ses verres se réessaient
    private suspend fun lireAccords(plat: Recette, profil: Profil): Accords? = try {
        accords.accords(plat, profil)
    } catch (annulation: CancellationException) {
        throw annulation
    } catch (_: Exception) {
        null
    }

    private suspend fun lireVin(id: String): Place<Boisson> = try {
        vins.vin(id)?.let { Place.Servie(it) } ?: Place.Indisponible(AppError.Introuvable)
    } catch (annulation: CancellationException) {
        throw annulation
    } catch (_: Exception) {
        INDISPONIBLE
    }

    private companion object {
        val INDISPONIBLE = Place.Indisponible(AppError.Serveur)
    }
}
