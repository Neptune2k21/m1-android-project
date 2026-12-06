package com.example.m1_android_project.explorer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.m1_android_project.core.navigation.LocalRetoucheOnglet
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.Bandeau
import com.example.m1_android_project.core.designsystem.composant.BoutonSecondaire
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.state.*
import com.example.m1_android_project.core.ui.*

@Composable
fun ExplorerRoute(onOuvrirFiche: (String) -> Unit, viewModel: ExplorerViewModel = hiltViewModel()) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    ExplorerEcran(etat, viewModel::chercher, onOuvrirFiche, viewModel::voirPlus, viewModel::reessayer,
        viewModel::categorie, viewModel::pays, viewModel::regime, viewModel::materiel, viewModel::reessayerOptions)
}

@Composable
fun ExplorerEcran(
    etat: EtatExplorer,
    onRecherche: (String) -> Unit,
    onOuvrirFiche: (String) -> Unit,
    onVoirPlus: () -> Unit,
    onReessayer: () -> Unit,
    onCategorie: (String?) -> Unit,
    onPays: (String?) -> Unit,
    onRegime: (Regime) -> Unit,
    onMateriel: (Equipement) -> Unit,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    var filtres by rememberSaveable { mutableStateOf(false) }
    val espaces = TableTheme.espacements
    val grille = rememberLazyGridState()
    val retouches = LocalRetoucheOnglet.current
    LaunchedEffect(retouches) { retouches.collect { grille.animateScrollToItem(0) } }
    val criteres = listOf(etat.texte, etat.categorie, etat.pays, etat.regimes.toString(), etat.materiel.toString()).toString()
    var derniersCriteres by rememberSaveable { mutableStateOf(criteres) }
    LaunchedEffect(criteres) {
        if (derniersCriteres != criteres) {
            grille.scrollToItem(0)
            derniersCriteres = criteres
        }
    }
    Column(modifier.fillMaxSize().background(TableTheme.couleurs.fond).padding(horizontal = espaces.marge)) {
        Text(stringResource(R.string.onglet_explorer), Modifier.padding(vertical = espaces.l).semantics { heading() },
            style = TableTheme.typo.titre, color = TableTheme.couleurs.texte)
        PrimaryTabRow(selectedTabIndex = onglet, containerColor = TableTheme.couleurs.fond, contentColor = TableTheme.couleurs.action) {
            listOf(R.string.explorer_plats, R.string.explorer_cocktails, R.string.explorer_vins).forEachIndexed { index, titre ->
                Tab(onglet == index, onClick = { onglet = index }, text = { Text(stringResource(titre), style = TableTheme.typo.action) })
            }
        }
        if (onglet != 0) {
            Text(stringResource(R.string.explorer_bientot), Modifier.padding(vertical = espaces.xl),
                style = TableTheme.typo.corps, color = TableTheme.couleurs.texteSecondaire)
        } else {
            OutlinedTextField(
                etat.texte, onRecherche, Modifier.fillMaxWidth().padding(top = espaces.l),
                placeholder = { Text(stringResource(R.string.explorer_recherche)) },
                singleLine = true, shape = TableTheme.formes.bouton,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(espaces.s), contentPadding = PaddingValues(vertical = espaces.s)) {
                item {
                    FilterChip(false, { filtres = true }, label = { Text(stringResource(R.string.explorer_filtres,
                        etat.regimes.size + (etat.materiel?.size ?: 0) + listOfNotNull(etat.categorie, etat.pays).size)) })
                }
                etat.categorie?.let { item { PuceActive(it) { onCategorie(null) } } }
                etat.pays?.let { origine ->
                    item { PuceActive(etat.paysDisponibles.firstOrNull { it.origineCulinaire == origine }?.let { it.code?.let(::nomPays) ?: it.nom } ?: origine) { onPays(null) } }
                }
                items(etat.regimes.toList()) { regime -> PuceActive(stringResource(regime.libelle())) { onRegime(regime) } }
                items(etat.materiel.orEmpty().toList()) { appareil -> PuceActive(stringResource(appareil.libelle())) { onMateriel(appareil) } }
            }
            val contenu = etat.resultats as? UiState.Contenu
            if (contenu?.erreur != null) {
                Bandeau(
                    titre = stringResource(R.string.explorer_partiel),
                    message = stringResource(R.string.explorer_partiel_message),
                    action = stringResource(R.string.reessayer), onAction = onReessayer,
                )
            }
            StateScreen(contenu?.copy(erreur = null) ?: etat.resultats, onReessayer, Modifier.weight(1f)) { plats ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2), state = grille,
                    verticalArrangement = Arrangement.spacedBy(espaces.l),
                    horizontalArrangement = Arrangement.spacedBy(espaces.m),
                    contentPadding = PaddingValues(bottom = espaces.xl),
                ) {
                    if (plats.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(stringResource(R.string.explorer_vide), style = TableTheme.typo.corps, color = TableTheme.couleurs.texte)
                    }
                    itemsIndexed(plats, key = { _, plat -> plat.recette.id }, span = { index, _ ->
                        GridItemSpan(if (index == 0) maxLineSpan else 1)
                    }) { index, plat ->
                        CartePlat(plat, index == 0) { onOuvrirFiche(plat.recette.id) }
                    }
                    if (etat.suite) item(span = { GridItemSpan(maxLineSpan) }) {
                        BoutonSecondaire(stringResource(R.string.explorer_plus), onVoirPlus, Modifier.fillMaxWidth(), actif = !etat.chargeSuite)
                    }
                }
            }
        }
    }
    if (filtres) AlertDialog(
        onDismissRequest = { filtres = false },
        title = { Text(stringResource(R.string.explorer_options)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (etat.erreurOptions != null) {
                    BandeauErreur(etat.erreurOptions, onOptions)
                }
                Text(stringResource(R.string.explorer_categorie), style = TableTheme.typo.section)
                etat.categories.forEach { categorie ->
                    FilterChip(etat.categorie == categorie.nom, { onCategorie(if (etat.categorie == categorie.nom) null else categorie.nom) },
                        label = { Text(categorie.nom) })
                }
                Text(stringResource(R.string.explorer_pays), style = TableTheme.typo.section)
                etat.paysDisponibles.forEach { pays ->
                    FilterChip(etat.pays == pays.origineCulinaire, { onPays(if (etat.pays == pays.origineCulinaire) null else pays.origineCulinaire) },
                        label = { Text(pays.code?.let(::nomPays) ?: pays.nom) })
                }
                Text(stringResource(R.string.explorer_regime), style = TableTheme.typo.section)
                Regime.entries.filter { it != Regime.DeTout }.forEach { regime ->
                    FilterChip(regime in etat.regimes, { onRegime(regime) }, label = { Text(stringResource(regime.libelle())) })
                }
                Text(stringResource(R.string.explorer_materiel), style = TableTheme.typo.section)
                Equipement.entries.forEach { appareil ->
                    FilterChip(appareil in etat.materiel.orEmpty(), { onMateriel(appareil) }, label = { Text(stringResource(appareil.libelle())) })
                }
            }
        },
        confirmButton = { TextButton({ filtres = false }) { Text(stringResource(R.string.cuisine_fermer_liste)) } },
    )
}

@Composable
private fun PuceActive(texte: String, onRetirer: () -> Unit) {
    FilterChip(true, onRetirer, label = { Text(texte) }, trailingIcon = { Text("×") })
}

@Composable
private fun CartePlat(plat: PlatExplorer, principal: Boolean, onClick: () -> Unit) {
    val couleurs = TableTheme.couleurs
    Column(Modifier.clip(TableTheme.formes.photo).clickable(onClick = onClick)) {
        AsyncImage(plat.recette.photoUrl, null, Modifier.fillMaxWidth().aspectRatio(if (principal) 1.8f else 1.3f)
            .clip(TableTheme.formes.photo).background(couleurs.teinteAccent), contentScale = ContentScale.Crop)
        Text(plat.recette.nom, Modifier.padding(top = TableTheme.espacements.s),
            style = if (principal) TableTheme.typo.section else TableTheme.typo.action, color = couleurs.texte)
        plat.recette.pays?.let { Text(nomPays(it), style = TableTheme.typo.corps, color = couleurs.texteSecondaire) }
        when (val compatibilite = plat.compatibilite) {
            Compatibilite.Compatible -> Unit
            is Compatibilite.Signalee -> Text(stringResource(R.string.explorer_signalee), style = TableTheme.typo.corps, color = couleurs.texteSecondaire)
            is Compatibilite.Adaptable -> compatibilite.substitutions.forEach {
                Text(stringResource(R.string.explorer_substitution, it.ingredient, stringResource(it.remplacement.libelle())),
                    style = TableTheme.typo.corps, color = couleurs.action)
            }
        }
        if (plat.materiel.isEmpty()) Text(stringResource(R.string.explorer_materiel_inconnu), style = TableTheme.typo.corps, color = couleurs.texteSecondaire)
    }
}

@ThemePreviews
@Composable
private fun ApercuExplorer() = TableTheme {
    ExplorerEcran(EtatExplorer(
        regimes = setOf(Regime.SansGluten), materiel = setOf(Equipement.Plaques),
        resultats = UiState.Contenu(listOf(
            PlatExplorer(Recette("mealdb:1", "Shakshuka", emptyList(), emptyList(), pays = "EG"), Compatibilite.Compatible, setOf(Equipement.Plaques)),
            PlatExplorer(Recette("mealdb:2", "Penne all’arrabbiata", emptyList(), emptyList(), pays = "IT"), Compatibilite.Compatible, setOf(Equipement.Plaques)),
        ))), {}, {}, {}, {}, {}, {}, {}, {}, {})
}
