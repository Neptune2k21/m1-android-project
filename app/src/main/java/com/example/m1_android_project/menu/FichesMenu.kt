package com.example.m1_android_project.menu

import com.example.m1_android_project.core.data.AccordsRepository
import com.example.m1_android_project.core.data.BoissonRepository
import com.example.m1_android_project.core.data.RecetteRepository
import com.example.m1_android_project.core.data.VinRepository
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.ElementCarte
import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.PlaceMenu
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Quantite
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.ReglesRegimes
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.peutServir
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

/** Ce qui s'affiche sous les noms */
data class DetailsMenu(
    /** Ingrédients des fiches ->mozzarella, thon, olives */
    val ingredients: Map<PlaceMenu, List<String>> = emptyMap(),
    val alcool: Boolean = false,
    /** Servie à côté d'un vin ou d'un cocktail ->ou citronnade au basilic */
    val sansAlcool: String? = null,
)

/** Cache d'abord, réseau sinon, catalogue local pour les vins */
class FichesMenu @Inject constructor(
    private val recettes: RecetteRepository,
    private val boissons: BoissonRepository,
    private val vins: VinRepository,
    private val accords: AccordsRepository,
    private val regles: ReglesRegimes,
) {
    suspend fun recette(id: String): UiState<Recette> = recettes.observerRecette(id).first { it !is UiState.Chargement }

    suspend fun element(id: String, parAccord: Boolean = false): UiState<ElementMenu> = fiche(id).let { fiche ->
        when (fiche) {
            is UiState.Contenu -> UiState.Contenu(fiche.donnees.element(parAccord))
            is UiState.Erreur -> fiche
            UiState.Chargement -> UiState.Erreur(AppError.Serveur)
        }
    }

    /** Un vin si le profil le permet, sinon la première boisson sans alcool qui convient */
    suspend fun boissonPour(plat: Recette, profil: Profil): ElementMenu? {
        val accord = lireAccords(plat, profil) ?: return null
        if (profil.peutVoirAlcool()) {
            accord.vins.firstNotNullOfOrNull { vin(it) }?.let { return it.element(parAccord = true) }
        }
        return sansAlcool(accord.mocktails, profil)?.element(parAccord = true)
    }

    suspend fun details(elements: Map<PlaceMenu, ElementMenu>, profil: Profil): DetailsMenu {
        val ingredients = elements.filterKeys { it != PlaceMenu.Boisson }.mapNotNull { (place, element) ->
            (recette(element.id) as? UiState.Contenu)?.donnees?.let { recette -> place to recette.ingredients.map { it.nom } }
        }.toMap()
        val alcool = elements[PlaceMenu.Boisson]?.let { boisson -> (fiche(boisson.id) as? UiState.Contenu)?.donnees?.contientAlcool() } == true
        val plat = elements[PlaceMenu.Plat]?.let { (recette(it.id) as? UiState.Contenu)?.donnees }
        val sansAlcool = if (alcool && plat != null) lireAccords(plat, profil)?.let { sansAlcool(it.mocktails, profil)?.nom } else null
        return DetailsMenu(ingredients, alcool, sansAlcool)
    }

    /** Cocktail en verres, vin en bouteilles, null si la fiche manque */
    suspend fun pourCourses(element: ElementMenu): Recette? = when (val fiche = (fiche(element.id) as? UiState.Contenu)?.donnees) {
        is Recette -> fiche
        is Cocktail -> Recette(fiche.id, fiche.nom, fiche.ingredients, fiche.etapes, fiche.photoUrl, portionsBase = 1)
        is Vin -> Recette(
            fiche.id, fiche.nom,
            listOf(Ingredient("${fiche.cepage} wine", Quantite.Numerique(BigDecimal.ONE, UNITE_BOUTEILLE))),
            emptyList(), fiche.photoUrl, portionsBase = CONVIVES_PAR_BOUTEILLE,
        )
        else -> null
    }

    private suspend fun fiche(id: String): UiState<ElementCarte> = when {
        id.startsWith("vin:") -> vin(id)?.let { UiState.Contenu(it) } ?: UiState.Erreur(AppError.Introuvable)
        id.startsWith("cocktaildb:") -> cocktail(id)
        else -> recette(id)
    }

    private suspend fun cocktail(id: String): UiState<Cocktail> = boissons.observerCocktail(id).first { it !is UiState.Chargement }

    private suspend fun sansAlcool(ids: List<String>, profil: Profil): Cocktail? = ids.firstNotNullOfOrNull { id ->
        (cocktail(id) as? UiState.Contenu)?.donnees?.takeIf { regles.peutServir(it, profil, alcoolPermis = false) }
    }

    private suspend fun vin(id: String): Vin? = sansEchec { vins.vin(id) }

    // Catalogue illisible ->la place reste libre
    private suspend fun lireAccords(plat: Recette, profil: Profil) = sansEchec { accords.accords(plat, profil) }

    private suspend fun <T> sansEchec(lecture: suspend () -> T?): T? = try {
        lecture()
    } catch (annulation: CancellationException) {
        throw annulation
    } catch (_: Exception) {
        null
    }

    companion object {
        /** Six verres par bouteille, deux par convive */
        const val CONVIVES_PAR_BOUTEILLE = 3
        const val UNITE_BOUTEILLE = "bottle"
    }
}

private fun ElementCarte.element(parAccord: Boolean) = ElementMenu(id, nom, photoUrl, parAccord)

private fun ElementCarte.contientAlcool(): Boolean = when (this) {
    is Vin -> true
    is Cocktail -> contientAlcool
    else -> false
}
