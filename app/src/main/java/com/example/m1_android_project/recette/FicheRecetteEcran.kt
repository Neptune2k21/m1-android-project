package com.example.m1_android_project.recette

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.BoutonRetour
import com.example.m1_android_project.core.designsystem.composant.CompteurPortions
import com.example.m1_android_project.core.designsystem.composant.EtagereIngredients
import com.example.m1_android_project.core.designsystem.composant.IngredientEtagere
import com.example.m1_android_project.core.designsystem.composant.LigneIngredient
import com.example.m1_android_project.core.designsystem.composant.Rubrique
import com.example.m1_android_project.core.designsystem.composant.langueDesTextes
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.model.nomPays
import com.example.m1_android_project.core.navigation.photoPartagee
import com.example.m1_android_project.core.network.Sources
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.ui.ArdoiseErreur
import com.example.m1_android_project.core.ui.BandeauErreur
import com.example.m1_android_project.core.ui.ChargementDiffere
import com.example.m1_android_project.core.ui.texteQuantite

@Composable
fun FicheRecetteRoute(onRetour: () -> Unit, viewModel: FicheRecetteViewModel = hiltViewModel()) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()

    FicheRecetteEcran(
        id = viewModel.id,
        etat = etat,
        onRetour = onRetour,
        onReessayer = viewModel::reessayer,
        onPortionsChange = viewModel::changerPortions,
        onCocheChange = viewModel::cocherIngredient,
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
) {
    val recette = (etat as? UiState.Contenu)?.donnees?.recette
    val photo = recette?.photoUrl
    val titre = recette?.nom

    // Fond plein : pendant le retour prédictif la fiche rétrécit au-dessus de la carte
    BoxWithConstraints(modifier.fillMaxSize().background(TableTheme.couleurs.fond)) {
        val hauteurEcran = maxHeight
        // Présente dès l'ouverture pour que la photo de la carte grandisse jusqu'ici
        Box(
            Modifier
                .photoPartagee(id)
                .fillMaxWidth()
                .height(HauteurPhoto)
                .background(TableTheme.couleurs.teinteAccent),
        ) {
            AsyncImage(model = photo, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        val defilement = rememberScrollState()
        val debutFeuille = with(LocalDensity.current) { (HauteurPhoto - Chevauchement).roundToPx() }
        val feuilleEnHaut by remember(debutFeuille) { derivedStateOf { defilement.value >= debutFeuille } }

        Column(Modifier.fillMaxSize().verticalScroll(defilement)) {
            Spacer(Modifier.height(HauteurPhoto - Chevauchement))
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = hauteurEcran - HauteurPhoto + Chevauchement)
                    .background(TableTheme.couleurs.fond, TableTheme.formes.feuille),
            ) {
                AnimatedContent(
                    targetState = etat,
                    contentKey = { it::class },
                    transitionSpec = { fadeIn(tween(220, delayMillis = 90)) togetherWith fadeOut(tween(90)) },
                    label = "fiche",
                ) { courant ->
                    when (courant) {
                        UiState.Chargement -> ChargementDiffere(Modifier.fillMaxWidth().padding(vertical = HauteurAttente))
                        is UiState.Erreur -> ArdoiseErreur(courant.cause, onReessayer, Modifier.padding(TableTheme.espacements.marge))
                        is UiState.Contenu -> Feuille(courant.donnees, courant.erreur, onReessayer, onPortionsChange, onCocheChange)
                    }
                }
            }
        }
        // La feuille arrivée en haut, le titre prend place à côté du retour
        AnimatedVisibility(feuilleEnHaut && titre != null, enter = fadeIn(), exit = fadeOut()) {
            BarreTitre(titre.orEmpty())
        }
        BoutonRetour(onRetour, Modifier.padding(TableTheme.espacements.s))
    }
}

@Composable
private fun BarreTitre(titre: String) {
    Column(Modifier.fillMaxWidth().background(TableTheme.couleurs.fond)) {
        Text(
            titre,
            modifier = Modifier
                .fillMaxWidth()
                // Même centre que le bouton retour posé par-dessus
                .padding(vertical = TableTheme.espacements.s)
                .heightIn(min = TableTheme.espacements.cibleTactile)
                .padding(start = TableTheme.espacements.cibleTactile + TableTheme.espacements.m, end = TableTheme.espacements.marge)
                .wrapContentHeight(),
            style = TableTheme.typo.valeur,
            color = TableTheme.couleurs.texte,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HorizontalDivider(thickness = TableTheme.espacements.filet, color = TableTheme.couleurs.filet)
    }
}

@Composable
private fun Feuille(
    fiche: FicheRecette,
    erreur: AppError?,
    onReessayer: () -> Unit,
    onPortionsChange: (Int) -> Unit,
    onCocheChange: (index: Int, coche: Boolean) -> Unit,
) {
    val espacements = TableTheme.espacements
    val marge = Modifier.padding(horizontal = espacements.marge)

    Column(Modifier.fillMaxWidth().padding(top = espacements.xl, bottom = espacements.xxl)) {
        BandeauRafraichissement(erreur, onReessayer)
        EnTete(fiche.recette, marge)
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
private fun EnTete(recette: Recette, modifier: Modifier) {
    val numero = stringResource(R.string.fiche_numero, recette.id.substringAfter(':'))
    // Le pays vient de son code ISO, la catégorie reste celle de l'API
    val origine = listOfNotNull(recette.pays?.let(::nomPays) ?: recette.origineCulinaire, recette.categorie)
        .joinToString(" · ")
        .ifEmpty { null }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(TableTheme.espacements.l)) {
        Rubrique(texte = origine ?: numero, droite = numero.takeIf { origine != null })
        Text(
            recette.nom,
            modifier = Modifier.semantics { heading() },
            style = TableTheme.typo.titre,
            color = TableTheme.couleurs.texte,
        )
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

private val HauteurPhoto = 300.dp
// La feuille remonte sur la photo de la hauteur de ses coins
private val Chevauchement = 28.dp
private val HauteurAttente = 64.dp
private val LargeurNumero = 32.dp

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
        "Meanwhile, wash the tomatoes and cut into quarters. Slice the olives. Wash the basil.",
    ),
    pays = "IT",
    categorie = "Seafood",
)

@ThemePreviews
@Composable
private fun ApercuFiche() = Apercu(UiState.Contenu(FicheRecette(Exemple, coches = setOf(5))))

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
