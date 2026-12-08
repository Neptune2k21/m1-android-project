package com.example.m1_android_project.explorer

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.ui.libelle

private enum class FamilleFiltre(@StringRes val titre: Int) {
    Categorie(R.string.explorer_categorie),
    Regime(R.string.explorer_regime), Materiel(R.string.explorer_materiel),
}

/** Une famille de filtres à la fois. Les pays sont choisis sur la carte du monde. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FiltresExplorer(
    etat: EtatExplorer,
    onFermer: () -> Unit,
    onCategorie: (String?) -> Unit,
    onRegime: (Regime) -> Unit,
    onMateriel: (Equipement) -> Unit,
    onReessayer: () -> Unit,
) {
    var famille by rememberSaveable { mutableStateOf(FamilleFiltre.Categorie) }
    val espaces = TableTheme.espacements
    ModalBottomSheet(
        onDismissRequest = onFermer,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = TableTheme.couleurs.fond,
        contentColor = TableTheme.couleurs.texte,
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.85f).imePadding().padding(horizontal = espaces.marge)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.explorer_options), Modifier.weight(1f), style = TableTheme.typo.section)
                TextButton(onFermer) { Text(stringResource(R.string.explorer_terminer_filtres)) }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(espaces.s)) {
                FamilleFiltre.entries.forEach { choix ->
                    FilterChip(famille == choix, { famille = choix }, label = { Text(stringResource(choix.titre)) })
                }
            }
            if (etat.erreurOptions != null && famille == FamilleFiltre.Categorie) {
                Text(stringResource(R.string.explorer_options_erreur), style = TableTheme.typo.corps)
                TextButton(onReessayer) { Text(stringResource(R.string.reessayer)) }
            }
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(top = espaces.m, bottom = espaces.xl),
                verticalArrangement = Arrangement.spacedBy(espaces.s),
            ) {
                when (famille) {
                    FamilleFiltre.Categorie -> {
                        item { ChoixUnique(stringResource(R.string.explorer_toutes_categories), etat.categorie == null) { onCategorie(null) } }
                        item {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(espaces.s)) {
                                etat.categories.forEach { categorie ->
                                    FilterChip(etat.categorie == categorie.nom,
                                        { onCategorie(if (etat.categorie == categorie.nom) null else categorie.nom) },
                                        label = { Text(categorie.nom) })
                                }
                            }
                        }
                    }
                    FamilleFiltre.Regime -> item {
                        Text(stringResource(R.string.explorer_regimes_aide), style = TableTheme.typo.corps)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(espaces.s)) {
                            val essentiels = listOf(Regime.Vegetarien, Regime.Vegetalien, Regime.Pescetarien, Regime.SansGluten, Regime.SansLactose)
                            (essentiels + etat.regimes).distinct().forEach { regime ->
                                FilterChip(regime in etat.regimes, { onRegime(regime) }, label = { Text(stringResource(regime.libelle())) })
                            }
                        }
                    }
                    FamilleFiltre.Materiel -> item {
                        Text(stringResource(R.string.explorer_materiel_aide), style = TableTheme.typo.corps)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(espaces.s)) {
                            Equipement.entries.forEach { appareil ->
                                FilterChip(appareil in etat.materiel.orEmpty(), { onMateriel(appareil) },
                                    label = { Text(stringResource(appareil.libelle())) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChoixUnique(texte: String, selectionne: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .selectable(selectionne, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = TableTheme.espacements.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(texte, Modifier.weight(1f), style = TableTheme.typo.corps)
        RadioButton(selectionne, onClick = null)
    }
}

@ThemePreviews
@Composable
private fun ApercuFiltres() = TableTheme {
    FiltresExplorer(EtatExplorer(categories = listOf(Categorie("Beef"), Categorie("Chicken"), Categorie("Dessert"),
        Categorie("Seafood"), Categorie("Vegetarian")), categorie = "Seafood"), {}, {}, {}, {}, {})
}
