package com.example.m1_android_project.cocktail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.*
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.ui.*

@Composable
fun FicheCocktailRoute(onRetour: () -> Unit, viewModel: FicheCocktailViewModel = hiltViewModel(),
    onPreparer: (String, Int) -> Unit = { _, _ -> }) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    FicheCocktailEcran(viewModel.id, etat, onRetour, viewModel::reessayer,
        onVerresChange = viewModel::changerVerres, onPreparer = { onPreparer(viewModel.id, it) })
}

@Composable
fun FicheCocktailEcran(
    id: String,
    etat: UiState<FicheCocktail>,
    onRetour: () -> Unit,
    onReessayer: () -> Unit,
    modifier: Modifier = Modifier,
    onVerresChange: (Int) -> Unit = {},
    onPreparer: (Int) -> Unit = {},
) {
    val cocktail = ((etat as? UiState.Contenu)?.donnees as? FicheCocktail.Visible)?.cocktail
    CadreFiche(id, etat, cocktail?.photoUrl, cocktail?.nom, onRetour, onReessayer, modifier) { fiche, erreur ->
        val espaces = TableTheme.espacements
        Column(
            Modifier.fillMaxWidth().padding(horizontal = espaces.marge, vertical = espaces.xl),
            verticalArrangement = Arrangement.spacedBy(espaces.l),
        ) {
            when (fiche) {
                FicheCocktail.Masque -> Text(
                    stringResource(R.string.cocktail_masque),
                    style = TableTheme.typo.corps,
                    color = TableTheme.couleurs.texte,
                )
                is FicheCocktail.Visible -> {
                    val boisson = fiche.cocktail
                    if (erreur != null) BandeauErreur(erreur, onReessayer)
                    Rubrique(stringResource(R.string.cocktail_rubrique),
                        droite = stringResource(R.string.fiche_numero, boisson.id.substringAfter(':')))
                    Text(boisson.nom, Modifier.semantics { heading() },
                        style = TableTheme.typo.titre, color = TableTheme.couleurs.texte)
                    if (boisson.contientAlcool) BadgeAlcool(stringResource(R.string.cocktail_avec_alcool))
                    else BadgeSansAlcool(stringResource(R.string.cocktail_sans_alcool))
                    boisson.verre?.takeIf { it.isNotBlank() }?.let { verre ->
                        TitreSection(stringResource(R.string.cocktail_verre))
                        Text(verre, style = TableTheme.typo.corps, color = TableTheme.couleurs.texte)
                    }
                    TitreSection(stringResource(R.string.cocktail_ingredients))
                    val retirer = stringResource(R.string.cuisine_verres_moins)
                    val ajouter = stringResource(R.string.cuisine_verres_plus)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        androidx.compose.material3.TextButton({ onVerresChange(fiche.verres - 1) },
                            enabled = fiche.verres > 1, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics { contentDescription = retirer }) { Text("−") }
                        Text(stringResource(R.string.cuisine_verres, fiche.verres), Modifier.weight(1f), style = TableTheme.typo.action)
                        androidx.compose.material3.TextButton({ onVerresChange(fiche.verres + 1) },
                            enabled = fiche.verres < 12, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics { contentDescription = ajouter }) { Text("+") }
                    }
                    fiche.ingredients.forEach { ingredient ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(espaces.m)) {
                            Text(ingredient.nom, Modifier.weight(1f),
                                style = TableTheme.typo.corps, color = TableTheme.couleurs.texte)
                            Text(texteQuantite(ingredient.quantite),
                                style = TableTheme.typo.valeur, color = TableTheme.couleurs.action)
                        }
                        HorizontalDivider(color = TableTheme.couleurs.filet, thickness = espaces.filet)
                    }
                    BoutonSecondaire(stringResource(R.string.cuisine_preparer), { onPreparer(fiche.verres) },
                        Modifier.fillMaxWidth(), actif = boisson.etapes.isNotEmpty())
                    TitreSection(stringResource(R.string.fiche_preparation))
                    boisson.etapes.forEachIndexed { index, texte ->
                        Column(verticalArrangement = Arrangement.spacedBy(espaces.s)) {
                            Text(stringResource(R.string.fiche_etape, index + 1),
                                style = TableTheme.typo.section, color = TableTheme.couleurs.action)
                            Text(texte, style = TableTheme.typo.corps, color = TableTheme.couleurs.texte)
                        }
                    }
                    if (boisson.contientAlcool) MentionSanitaire()
                }
            }
        }
    }
}

@Composable
private fun TitreSection(texte: String) {
    Text(texte, Modifier.padding(top = TableTheme.espacements.l).semantics { heading() },
        style = TableTheme.typo.section, color = TableTheme.couleurs.texte)
}

@ThemePreviews
@Composable
private fun ApercuCocktail() = TableTheme {
    val cocktail = Cocktail("cocktaildb:11000", "Mojito", true,
        listOf(Ingredient("Lime", lireQuantite("1")), Ingredient("Sugar", lireQuantite("2 tsp"))),
        listOf("Muddle mint leaves with sugar and lime juice. Add rum and top with soda water."),
        verre = "Highball glass")
    FicheCocktailEcran(cocktail.id, UiState.Contenu(FicheCocktail.Visible(cocktail)), {}, {})
}
