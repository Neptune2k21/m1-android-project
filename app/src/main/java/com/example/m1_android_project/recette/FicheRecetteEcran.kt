package com.example.m1_android_project.recette

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.BoutonFavori
import com.example.m1_android_project.core.designsystem.composant.CompteurPortions
import com.example.m1_android_project.core.designsystem.composant.Drapeau
import com.example.m1_android_project.core.designsystem.composant.EtagereIngredients
import com.example.m1_android_project.core.designsystem.composant.IngredientEtagere
import com.example.m1_android_project.core.designsystem.composant.LigneIngredient
import com.example.m1_android_project.core.designsystem.composant.Rubrique
import com.example.m1_android_project.core.designsystem.composant.langueDesTextes
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.Compatibilite
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Raison
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.Remplacement
import com.example.m1_android_project.core.model.Substitution
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.model.nomPays
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.network.Sources
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.ui.BandeauErreur
import com.example.m1_android_project.core.ui.texteQuantite

@Composable
fun FicheRecetteRoute(
    onRetour: () -> Unit,
    onDresserTable: (String) -> Unit = {},
    onCuisiner: (String, Int) -> Unit = { _, _ -> },
    viewModel: FicheRecetteViewModel = hiltViewModel(),
    favorisViewModel: com.example.m1_android_project.favoris.FavorisViewModel = hiltViewModel(),
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val idsFavoris by favorisViewModel.idsPlats.collectAsStateWithLifecycle()

    FicheRecetteEcran(
        id = viewModel.id,
        etat = etat,
        onRetour = onRetour,
        onReessayer = viewModel::reessayer,
        onPortionsChange = viewModel::changerPortions,
        onCocheChange = viewModel::cocherIngredient,
        onDresserTable = { onDresserTable(viewModel.id) },
        onCuisiner = { portions -> onCuisiner(viewModel.id, portions) },
        favori = viewModel.id in idsFavoris,
        onBasculerFavori = { favorisViewModel.basculer(com.example.m1_android_project.core.data.TypeFavori.Plat, viewModel.id) },
        photoLocale = favorisViewModel.photoLocale(viewModel.id),
    )
}

/** La photo reste en place et la feuille défile par-dessus */
@Composable
fun FicheRecetteEcran(
    id: String,
    etat: UiState<FicheRecette>,
    onRetour: () -> Unit,
    onReessayer: () -> Unit,
    onPortionsChange: (Int) -> Unit,
    onCocheChange: (index: Int, coche: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onDresserTable: () -> Unit = {},
    onCuisiner: (Int) -> Unit = {},
    favori: Boolean = false,
    onBasculerFavori: () -> Unit = {},
    photoLocale: String? = null,
) {
    val recette = (etat as? UiState.Contenu)?.donnees?.recette
    com.example.m1_android_project.core.ui.CadreFiche(
        id, etat, photoLocale ?: recette?.photoUrl, recette?.nom, onRetour, onReessayer, modifier,
    ) { fiche, erreur ->
        Feuille(
            fiche, erreur, onReessayer, onPortionsChange, onCocheChange, onDresserTable, onCuisiner,
            favori, onBasculerFavori,
        )
    }
}

@Composable
private fun Feuille(
    fiche: FicheRecette,
    erreur: AppError?,
    onReessayer: () -> Unit,
    onPortionsChange: (Int) -> Unit,
    onCocheChange: (index: Int, coche: Boolean) -> Unit,
    onDresserTable: () -> Unit,
    onCuisiner: (Int) -> Unit,
    favori: Boolean,
    onBasculerFavori: () -> Unit,
) {
    val espacements = TableTheme.espacements
    val marge = Modifier.padding(horizontal = espacements.marge)

    Column(Modifier.fillMaxWidth().padding(top = espacements.xl, bottom = espacements.xxl)) {
        BandeauRafraichissement(erreur, onReessayer)
        EnTete(fiche.recette, marge, favori, onBasculerFavori)
        TempsRecette(fiche.temps, marge.padding(top = espacements.xl))
        MaterielRecette(fiche.materiel, fiche.manquant, marge.padding(top = espacements.l))
        EncartProfil(fiche.compatibilite, fiche.profil.regimes, fiche.recette.categorie, marge.padding(top = espacements.l))
        InvitationTable(fiche.profil.peutVoirAlcool(), onDresserTable, marge.padding(top = espacements.l))
        Section(
            titre = stringResource(R.string.fiche_etagere),
            modifier = marge.padding(top = espacements.xxl),
        ) {
            Text(
                pluralStringResource(R.plurals.fiche_nombre_ingredients, fiche.ingredients.size, fiche.ingredients.size),
                style = TableTheme.typo.action,
                color = TableTheme.couleurs.action,
            )
        }
        EtagereIngredients(
            ingredients = fiche.ingredients.mapIndexed { index, ingredient ->
                IngredientEtagere(
                    nom = ingredient.nom.capitalise(),
                    quantite = texteQuantite(ingredient.quantite),
                    image = Sources.imageIngredient(ingredient.nom),
                    coche = index in fiche.coches,
                )
            },
            onCocheChange = onCocheChange,
        )
        Section(
            titre = stringResource(R.string.fiche_ingredients),
            modifier = marge.padding(top = espacements.xxl, bottom = espacements.s),
        ) {
            CompteurPortions(fiche.portions, onPortionsChange)
        }
        Column(marge) {
            fiche.ingredients.forEachIndexed { index, ingredient ->
                LigneIngredient(
                    nom = ingredient.nom.capitalise(),
                    quantite = texteQuantite(ingredient.quantite),
                    coche = index in fiche.coches,
                    onCocheChange = { onCocheChange(index, it) },
                )
            }
        }
        Section(
            titre = stringResource(R.string.fiche_preparation),
            modifier = marge.padding(top = espacements.xxl, bottom = espacements.s),
        )
        com.example.m1_android_project.core.designsystem.composant.BoutonSecondaire(
            stringResource(R.string.cuisine_cuisiner), { onCuisiner(fiche.portions) },
            marge.fillMaxWidth().padding(bottom = espacements.l), actif = fiche.recette.etapes.isNotEmpty(),
        )
        Column(marge, verticalArrangement = Arrangement.spacedBy(espacements.l)) {
            fiche.recette.etapes.forEachIndexed { index, etape -> Etape(index + 1, etape) }
        }
    }
}

/** Le contenu en cache reste lisible pendant que le bandeau explique pourquoi il n'est pas à jour */
@Composable
private fun BandeauRafraichissement(erreur: AppError?, onReessayer: () -> Unit) {
    // Garde la dernière erreur le temps que le bandeau se replie
    var derniere by remember { mutableStateOf(erreur) }
    if (erreur != null) derniere = erreur

    AnimatedVisibility(
        visible = erreur != null,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        derniere?.let {
            BandeauErreur(
                it,
                onReessayer,
                Modifier.padding(start = TableTheme.espacements.marge, end = TableTheme.espacements.marge, bottom = TableTheme.espacements.l),
            )
        }
    }
}

@Composable
private fun EnTete(recette: Recette, modifier: Modifier, favori: Boolean, onBasculerFavori: () -> Unit) {
    // Le pays vient de son code ISO, la catégorie reste celle de l'API
    val origine = listOfNotNull(recette.pays?.let(::nomPays) ?: recette.origineCulinaire, recette.categorie)
        .joinToString(" · ")
        .ifEmpty { null }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(TableTheme.espacements.l)) {
        if (origine != null) {
            Rubrique(
                texte = origine,
                fin = recette.pays?.let { code -> { Drapeau(Sources.drapeau(code), Modifier.size(TailleDrapeau)) } },
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                recette.nom,
                modifier = Modifier.weight(1f).semantics { heading() },
                style = TableTheme.typo.titre,
                color = TableTheme.couleurs.texte,
            )
            BoutonFavori(favori, { onBasculerFavori() })
        }
    }
}

@Composable
private fun Section(titre: String, modifier: Modifier = Modifier, fin: @Composable () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            titre,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = TableTheme.typo.section,
            color = TableTheme.couleurs.texte,
        )
        fin()
    }
}

@Composable
private fun Etape(numero: Int, texte: String) {
    val annonce = stringResource(R.string.fiche_etape, numero)

    Row(Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            "$numero",
            modifier = Modifier.width(LargeurNumero).semantics { contentDescription = annonce },
            style = TableTheme.typo.section,
            color = TableTheme.couleurs.action,
        )
        Text(texte, style = TableTheme.typo.corps, color = TableTheme.couleurs.texte)
    }
}

// Les noms de l'API arrivent parfois en minuscules
@Composable
private fun String.capitalise(): String {
    val langue = langueDesTextes()
    return replaceFirstChar { it.titlecase(langue) }
}

private val LargeurNumero = 32.dp
private val TailleDrapeau = 22.dp

private val Exemple = Recette(
    id = "mealdb:52777",
    nom = "Mediterranean Pasta Salad",
    ingredients = listOf(
        Ingredient("mozzarella balls", lireQuantite("200 g")),
        Ingredient("baby plum tomatoes", lireQuantite("250 g")),
        Ingredient("fresh basil", lireQuantite("1 bunch")),
        Ingredient("farfalle", lireQuantite("350 g")),
        Ingredient("extra virgin olive oil", lireQuantite("3 tbsp")),
        Ingredient("salt", lireQuantite("to taste")),
    ),
    etapes = listOf(
        "Bring a large saucepan of salted water to the boil",
        "Add the pasta, stir once and cook for about 10 minutes or as directed on the packet.",
        "Meanwhile, wash the tomatoes and cut into quarters. Blitz the basil and oil in a blender until smooth.",
        "Toss everything together and chill for 30 minutes before serving.",
    ),
    pays = "IT",
    categorie = "Seafood",
)

@ThemePreviews
@Composable
private fun ApercuFiche() = Apercu(
    UiState.Contenu(
        FicheRecette(
            Exemple,
            coches = setOf(5),
            profil = Profil(regimes = setOf(Regime.SansGluten), equipements = setOf(Equipement.Plaques, Equipement.Four)),
            compatibilite = Compatibilite.Adaptable(listOf(Substitution("farfalle", Remplacement.PatesSansGluten))),
        ),
    ),
)

@ThemePreviews
@Composable
private fun ApercuFicheSignalee() = Apercu(
    UiState.Contenu(
        FicheRecette(
            Exemple,
            profil = Profil(regimes = setOf(Regime.Vegetalien)),
            compatibilite = Compatibilite.Signalee(
                listOf(Raison(Regime.Vegetalien, "mozzarella balls"), Raison(Regime.Vegetalien, null)),
            ),
        ),
    ),
)

@ThemePreviews
@Composable
private fun ApercuFicheHorsLigne() = Apercu(UiState.Contenu(FicheRecette(Exemple, portions = 6), AppError.HorsLigne))

@ThemePreviews
@Composable
private fun ApercuFicheErreur() = Apercu(UiState.Erreur(AppError.HorsLigne))

@Composable
private fun Apercu(etat: UiState<FicheRecette>) = TableTheme {
    FicheRecetteEcran(
        id = Exemple.id,
        etat = etat,
        onRetour = {},
        onReessayer = {},
        onPortionsChange = {},
        onCocheChange = { _, _ -> },
    )
}
