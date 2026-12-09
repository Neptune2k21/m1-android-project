package com.example.m1_android_project.vin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.*
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.ui.CadreFiche

@Composable
fun FicheVinRoute(
    onRetour: () -> Unit,
    viewModel: FicheVinViewModel = hiltViewModel(),
    favorisViewModel: com.example.m1_android_project.favoris.FavorisViewModel = hiltViewModel(),
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val idsFavoris by favorisViewModel.idsBoissons.collectAsStateWithLifecycle()
    FicheVinEcran(
        viewModel.id,
        etat,
        onRetour,
        viewModel::reessayer,
        favori = viewModel.id in idsFavoris,
        onBasculerFavori = {
            favorisViewModel.basculer(com.example.m1_android_project.core.data.TypeFavori.Boisson, viewModel.id)
        },
        photoLocale = favorisViewModel.photoLocale(viewModel.id),
    )
}

@Composable
fun FicheVinEcran(
    id: String,
    etat: UiState<FicheVin>,
    onRetour: () -> Unit,
    onReessayer: () -> Unit,
    modifier: Modifier = Modifier,
    favori: Boolean = false,
    onBasculerFavori: () -> Unit = {},
    photoLocale: String? = null,
) {
    val vin = ((etat as? UiState.Contenu)?.donnees as? FicheVin.Visible)?.vin
    CadreFiche(id, etat, photoLocale ?: vin?.photoUrl, vin?.nom, onRetour, onReessayer, modifier,
        hauteurPhoto = if (vin?.photoUrl == null) 96.dp else 300.dp) { fiche, _ ->
        Column(
            Modifier.fillMaxWidth().padding(horizontal = TableTheme.espacements.marge,
                vertical = TableTheme.espacements.xl),
            verticalArrangement = Arrangement.spacedBy(TableTheme.espacements.l),
        ) {
            when (fiche) {
                FicheVin.Masque -> Texte(stringResource(R.string.cocktail_masque))
                FicheVin.EchecLecture -> {
                    Section(stringResource(R.string.vin_erreur_titre))
                    Texte(stringResource(R.string.vin_erreur_texte))
                    BoutonPrincipal(stringResource(R.string.reessayer), onClick = onReessayer)
                }
                is FicheVin.Visible -> {
                    val detail = fiche.vin
                    Rubrique(stringResource(R.string.vin_rubrique))
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(
                            detail.nom,
                            Modifier.weight(1f).semantics { heading() },
                            style = TableTheme.typo.titre,
                            color = TableTheme.couleurs.texte,
                        )
                        BoutonFavori(favori, { onBasculerFavori() })
                    }
                    BadgeAlcool(stringResource(R.string.cocktail_avec_alcool))
                    Section(stringResource(R.string.vin_couleur))
                    Texte(stringResource(when (detail.couleur) {
                        CouleurVin.Rouge -> R.string.vin_rouge
                        CouleurVin.Blanc -> R.string.vin_blanc
                        CouleurVin.Rose -> R.string.vin_rose
                        CouleurVin.Effervescent -> R.string.vin_effervescent
                    }))
                    Section(stringResource(R.string.vin_cepage))
                    Texte(detail.cepage)
                    Section(stringResource(R.string.vin_profil))
                    Texte(detail.profilGustatif)
                    Section(stringResource(R.string.vin_temperature))
                    Texte(stringResource(R.string.vin_degres, detail.temperatureServiceCelsius))
                    Section(stringResource(R.string.vin_accords))
                    detail.accords.forEach { Texte(it) }
                    MentionSanitaire()
                }
            }
        }
    }
}

@Composable
private fun Section(texte: String) = Text(texte, Modifier.semantics { heading() },
    style = TableTheme.typo.section, color = TableTheme.couleurs.action)

@Composable
private fun Texte(texte: String) = Text(texte,
    style = TableTheme.typo.corps, color = TableTheme.couleurs.texte)

@ThemePreviews
@Composable
private fun ApercuVin() = TableTheme {
    val vin = Vin("vin:merlot", "Merlot souple", "Merlot", CouleurVin.Rouge,
        "Fruits rouges mûrs, tanins souples, bouche ronde", listOf("Volaille rôtie", "Pâtes à la tomate"),
        temperatureServiceCelsius = 16)
    FicheVinEcran(vin.id, UiState.Contenu(FicheVin.Visible(vin)), {}, {})
}
