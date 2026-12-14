package com.example.m1_android_project.explorer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import coil3.compose.AsyncImage
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.Bandeau
import com.example.m1_android_project.core.designsystem.composant.BoutonRetour
import com.example.m1_android_project.core.designsystem.composant.BoutonSecondaire
import com.example.m1_android_project.core.designsystem.composant.EtatVide
import com.example.m1_android_project.core.data.PaysCarte
import com.example.m1_android_project.core.network.Sources
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.navigation.LocalRetoucheOnglet
import com.example.m1_android_project.core.state.*
import com.example.m1_android_project.core.ui.*

@Composable
fun ExplorerRoute(
    onOuvrirFiche: (String) -> Unit,
    onOuvrirCocktail: (String) -> Unit = {},
    onOuvrirVin: (String) -> Unit = {},
    onOuvrirCarteMonde: () -> Unit = {},
    viewModel: ExplorerViewModel = hiltViewModel(),
    cocktailsViewModel: CocktailsExplorerViewModel = hiltViewModel(),
    vinsViewModel: VinsExplorerViewModel = hiltViewModel(),
    favorisViewModel: com.example.m1_android_project.favoris.FavorisViewModel = hiltViewModel(),
    choix: ChoixExplorer? = null,
    onRetour: () -> Unit = {},
) {
    val idsPlatsFavoris by favorisViewModel.idsPlats.collectAsStateWithLifecycle()
    val idsBoissonsFavoris by favorisViewModel.idsBoissons.collectAsStateWithLifecycle()
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val etatCocktails by cocktailsViewModel.etat.collectAsStateWithLifecycle()
    val etatVins by vinsViewModel.etat.collectAsStateWithLifecycle()
    val etatRegions by hiltViewModel<CarteMondeViewModel>().etat.collectAsStateWithLifecycle()
    ExplorerEcran(
        etat = etat,
        onRecherche = viewModel::chercher,
        onOuvrirFiche = onOuvrirFiche,
        onVoirPlus = viewModel::voirPlus,
        onReessayer = viewModel::reessayer,
        onCategorie = viewModel::categorie,
        onPays = viewModel::pays,
        onRegime = viewModel::regime,
        onMateriel = viewModel::materiel,
        onOptions = viewModel::reessayerOptions,
        etatCocktails = etatCocktails,
        onRechercheCocktails = cocktailsViewModel::chercher,
        onTypeCocktail = cocktailsViewModel::type,
        onReessayerCocktails = cocktailsViewModel::reessayer,
        onOuvrirCocktail = onOuvrirCocktail,
        etatVins = etatVins,
        onRechercheVins = vinsViewModel::chercher,
        onReessayerVins = vinsViewModel::reessayer,
        onOuvrirVin = onOuvrirVin,
        onOuvrirCarteMonde = onOuvrirCarteMonde,
        paysEmblematiques = (etatRegions as? EtatCarteMonde.Contenu)?.pays.orEmpty(),
        idsPlatsFavoris = idsPlatsFavoris,
        idsBoissonsFavoris = idsBoissonsFavoris,
        onBasculerPlatFavori = { favorisViewModel.basculer(com.example.m1_android_project.core.data.TypeFavori.Plat, it) },
        onBasculerBoissonFavori = { favorisViewModel.basculer(com.example.m1_android_project.core.data.TypeFavori.Boisson, it) },
        photoFavorite = favorisViewModel::photoLocale,
        choix = choix,
        onRetour = onRetour,
    )
}

/** Un toucher choisit pour le menu au lieu d'ouvrir la fiche */
data class ChoixExplorer(val titre: String, val boissons: Boolean)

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
    etatCocktails: EtatCocktailsExplorer = EtatCocktailsExplorer(),
    onRechercheCocktails: (String) -> Unit = {},
    onTypeCocktail: (TypeCocktailExplorer, Boolean) -> Unit = { _, _ -> },
    onReessayerCocktails: () -> Unit = {},
    onOuvrirCocktail: (String) -> Unit = {},
    etatVins: EtatVinsExplorer = EtatVinsExplorer(),
    onRechercheVins: (String) -> Unit = {},
    onReessayerVins: () -> Unit = {},
    onOuvrirVin: (String) -> Unit = {},
    onOuvrirCarteMonde: () -> Unit = {},
    paysEmblematiques: List<PaysCarte> = emptyList(),
    idsPlatsFavoris: Set<String> = emptySet(),
    idsBoissonsFavoris: Set<String> = emptySet(),
    onBasculerPlatFavori: (String) -> Unit = {},
    onBasculerBoissonFavori: (String) -> Unit = {},
    photoFavorite: (String) -> String? = { null },
    choix: ChoixExplorer? = null,
    onRetour: () -> Unit = {},
) {
    var onglet by rememberSaveable { mutableIntStateOf(if (choix?.boissons == true) 1 else 0) }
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

    val afficherVins = etatCocktails.peutVoirAlcool
    // Pour le menu, seuls les onglets de la place restent
    val visibles = buildList {
        if (choix?.boissons != true) add(0)
        if (choix == null || choix.boissons) {
            add(1)
            if (afficherVins) add(2)
        }
    }
    val ongletActif = if (onglet in visibles) onglet else visibles.last()
    LaunchedEffect(ongletActif) { if (onglet != ongletActif) onglet = ongletActif }
    val onglets = listOf(R.string.explorer_plats, R.string.explorer_cocktails, R.string.explorer_vins)
    val texteRecherche = when (ongletActif) {
        0 -> etat.texte
        1 -> etatCocktails.texte
        else -> etatVins.texte
    }
    val rechercher: (String) -> Unit = when (ongletActif) {
        0 -> onRecherche
        1 -> onRechercheCocktails
        else -> onRechercheVins
    }
    val placeholder = if (ongletActif == 0) R.string.explorer_recherche else R.string.explorer_recherche_boisson

    Column(modifier.fillMaxSize().background(TableTheme.couleurs.fond).padding(horizontal = espaces.marge)) {
        if (choix != null) {
            Row(Modifier.padding(vertical = espaces.s), verticalAlignment = Alignment.CenterVertically) {
                BoutonRetour(onRetour)
                Text(choix.titre, Modifier.semantics { heading() }, style = TableTheme.typo.section, color = TableTheme.couleurs.texte)
            }
        } else {
            Text(stringResource(R.string.onglet_explorer), Modifier.padding(vertical = espaces.l).semantics { heading() },
                style = TableTheme.typo.titre, color = TableTheme.couleurs.texte)
        }
        if (visibles.size > 1) {
            PrimaryTabRow(selectedTabIndex = visibles.indexOf(ongletActif), containerColor = TableTheme.couleurs.fond, contentColor = TableTheme.couleurs.action) {
                visibles.forEach { index ->
                    Tab(ongletActif == index, onClick = { onglet = index }, text = { Text(stringResource(onglets[index]), style = TableTheme.typo.action) })
                }
            }
        }
        OutlinedTextField(
            texteRecherche, rechercher, Modifier.fillMaxWidth().padding(top = espaces.l),
            placeholder = { Text(stringResource(placeholder)) },
            singleLine = true,
            shape = TableTheme.formes.bouton,
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
        )
        when (ongletActif) {
            0 -> {
                if (choix == null) Button(
                    onClick = onOuvrirCarteMonde,
                    modifier = Modifier.fillMaxWidth().padding(top = espaces.m),
                    shape = TableTheme.formes.bouton,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TableTheme.couleurs.action,
                        contentColor = TableTheme.couleurs.surAction,
                    ),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.carte_monde_ouvrir), style = TableTheme.typo.action)
                        Text("›", style = TableTheme.typo.action)
                    }
                }
                FlowRow(
                    Modifier.fillMaxWidth().padding(vertical = espaces.s),
                    horizontalArrangement = Arrangement.spacedBy(espaces.s),
                    verticalArrangement = Arrangement.spacedBy(espaces.s),
                ) {
                    FilterChip(false, { filtres = true }, label = { Text(stringResource(R.string.explorer_filtres,
                        etat.regimes.size + (etat.materiel?.size ?: 0) + listOfNotNull(etat.categorie, etat.pays).size)) })
                    etat.categorie?.let { PuceActive(it) { onCategorie(null) } }
                    etat.pays?.let { pays ->
                        val nom = etat.paysCode?.let(::nomPays)
                            ?: etat.paysDisponibles.firstOrNull { it.origineCulinaire == pays }?.let {
                                it.code?.let(::nomPays) ?: it.nom
                            } ?: pays
                        PuceActive(nom) { onPays(null) }
                    }
                    etat.regimes.forEach { regime -> PuceActive(stringResource(regime.libelle())) { onRegime(regime) } }
                    etat.materiel.orEmpty().forEach { appareil -> PuceActive(stringResource(appareil.libelle())) { onMateriel(appareil) } }
                }
                val contenu = etat.resultats as? UiState.Contenu
                if (contenu?.erreur != null) {
                    Bandeau(
                        titre = stringResource(R.string.explorer_partiel),
                        message = stringResource(R.string.explorer_partiel_message),
                        action = stringResource(R.string.reessayer), onAction = onReessayer,
                    )
                }
                StateScreen(contenu?.copy(erreur = null) ?: etat.resultats, onReessayer, Modifier.weight(1f),
                    ardoise = { ArdoiseRecherche(it, onReessayer) }) { plats ->
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2), state = grille,
                        verticalArrangement = Arrangement.spacedBy(espaces.l),
                        horizontalArrangement = Arrangement.spacedBy(espaces.m),
                        contentPadding = PaddingValues(bottom = espaces.xl),
                    ) {
                        if (plats.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(stringResource(if (etat.suite) R.string.explorer_vide else R.string.explorer_vide_final),
                                style = TableTheme.typo.corps, color = TableTheme.couleurs.texte)
                        }
                        itemsIndexed(plats, key = { _, plat -> plat.recette.id }, span = { index, _ ->
                            GridItemSpan(if (index == 0) maxLineSpan else 1)
                        }) { index, plat ->
                            CartePlat(
                                plat,
                                index == 0,
                                paysEmblematiques.firstOrNull { it.platId == plat.recette.id },
                                plat.recette.id in idsPlatsFavoris,
                                { onBasculerPlatFavori(plat.recette.id) },
                                photoFavorite(plat.recette.id),
                            ) { onOuvrirFiche(plat.recette.id) }
                        }
                        if (etat.suite) item(span = { GridItemSpan(maxLineSpan) }) {
                            BoutonSecondaire(stringResource(R.string.explorer_plus), onVoirPlus, Modifier.fillMaxWidth(), actif = !etat.chargeSuite)
                        }
                    }
                }
            }
            1 -> {
                if (etatCocktails.peutVoirAlcool) {
                    val inclureAlcool = TypeCocktailExplorer.AvecAlcool in etatCocktails.types
                    FilterChip(
                        selected = inclureAlcool,
                        onClick = { onTypeCocktail(TypeCocktailExplorer.AvecAlcool, !inclureAlcool) },
                        label = { Text(stringResource(R.string.explorer_avec_alcool)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TableTheme.couleurs.accent,
                            selectedLabelColor = TableTheme.couleurs.surAccent,
                            selectedLeadingIconColor = TableTheme.couleurs.surAccent,
                        ),
                    )
                }
                StateScreen(etatCocktails.resultat, onReessayerCocktails, Modifier.weight(1f),
                    ardoise = { ArdoiseRecherche(it, onReessayerCocktails) }) { cocktails ->
                    if (cocktails.isEmpty()) {
                        Text(stringResource(R.string.explorer_aucun_cocktail), Modifier.padding(top = espaces.m),
                            style = TableTheme.typo.corps, color = TableTheme.couleurs.texteSecondaire)
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(espaces.l),
                            horizontalArrangement = Arrangement.spacedBy(espaces.m),
                            contentPadding = PaddingValues(top = espaces.s, bottom = espaces.xl),
                        ) {
                            items(cocktails, key = { it.apercu.id }) { cocktail ->
                                CarteCocktail(
                                    cocktail,
                                    cocktail.apercu.id in idsBoissonsFavoris,
                                    { onBasculerBoissonFavori(cocktail.apercu.id) },
                                    photoFavorite(cocktail.apercu.id),
                                ) { onOuvrirCocktail(cocktail.apercu.id) }
                            }
                        }
                    }
                }
            }
            else -> StateScreen(etatVins.resultat, onReessayerVins, Modifier.weight(1f)) { vins ->
                if (vins.isEmpty()) {
                    Text(stringResource(R.string.explorer_aucun_vin), Modifier.padding(top = espaces.m),
                        style = TableTheme.typo.corps, color = TableTheme.couleurs.texteSecondaire)
                } else {
                    LazyColumn(contentPadding = PaddingValues(top = espaces.s, bottom = espaces.xl)) {
                        CouleurVin.entries.forEach { couleur ->
                            val groupe = vins.filter { it.couleur == couleur }
                            if (groupe.isNotEmpty()) {
                                item(key = "couleur-$couleur") {
                                    Text(stringResource(couleur.libelle()), Modifier.padding(vertical = espaces.s).semantics { heading() },
                                        style = TableTheme.typo.section, color = TableTheme.couleurs.action)
                                }
                                items(groupe, key = Vin::id) { vin ->
                                    CarteVin(vin, vin.id in idsBoissonsFavoris, { onBasculerBoissonFavori(vin.id) }) {
                                        onOuvrirVin(vin.id)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (filtres) FiltresExplorer(etat, { filtres = false }, onCategorie, onRegime, onMateriel, onOptions)
}

/** Hors ligne, la recherche rappelle ce qui reste ouvert ; les autres erreurs gardent l'ardoise commune */
@Composable
private fun ArdoiseRecherche(cause: AppError, onReessayer: () -> Unit) {
    if (cause != AppError.HorsLigne) return ArdoiseErreur(cause, onReessayer)
    EtatVide(
        rubrique = stringResource(R.string.erreur_hors_ligne),
        titre = stringResource(R.string.explorer_hors_ligne_titre),
        texte = stringResource(R.string.explorer_hors_ligne_texte),
        action = stringResource(R.string.reessayer),
        onAction = onReessayer,
        illustration = painterResource(R.drawable.illustration_etat_ardoise_effacee),
    )
}

@Composable
private fun PuceActive(texte: String, onRetirer: () -> Unit) {
    FilterChip(true, onRetirer, label = { Text(texte) }, trailingIcon = { Text("×") })
}

@Composable
private fun CartePlat(
    plat: PlatExplorer,
    principal: Boolean,
    emblematique: PaysCarte?,
    favori: Boolean,
    onFavori: () -> Unit,
    photoLocale: String?,
    onClick: () -> Unit,
) {
    val couleurs = TableTheme.couleurs
    val espaces = TableTheme.espacements
    // Sans fond teinté, l'arrondi du bas rognait le pays
    val forme = if (emblematique != null) TableTheme.formes.photo
        else TableTheme.formes.photo.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0))
    Column(
        Modifier.fillMaxWidth()
            .clip(forme)
            .background(if (emblematique != null) couleurs.teinteAccent else couleurs.fond)
            .clickable(onClick = onClick),
    ) {
        Box {
            AsyncImage(
                photoLocale ?: plat.recette.photoUrl, null,
                Modifier.fillMaxWidth().aspectRatio(if (principal) 1.8f else 1.3f)
                    .background(couleurs.teinteAccent),
                contentScale = ContentScale.Crop,
            )
            com.example.m1_android_project.core.designsystem.composant.BoutonFavori(
                favori = favori,
                onFavoriChange = { onFavori() },
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(4.dp),
                surPhoto = true,
            )
        }
        Column(
            Modifier.fillMaxWidth().then(
                if (emblematique != null) Modifier.padding(horizontal = espaces.s, vertical = espaces.s)
                else Modifier,
            ),
        ) {
            if (emblematique != null) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(espaces.s),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        Sources.drapeau(emblematique.code.lowercase()),
                        null,
                        Modifier.size(24.dp).clip(TableTheme.formes.case),
                        contentScale = ContentScale.Crop,
                    )
                    Text(
                        stringResource(R.string.explorer_emblematique),
                        maxLines = 1,
                        softWrap = false,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        style = TableTheme.typo.libelle,
                        color = couleurs.action,
                    )
                }
            }
            Text(plat.recette.nom, Modifier.padding(top = espaces.s),
                style = if (principal) TableTheme.typo.section else TableTheme.typo.action,
                color = couleurs.texte)
            val paysAffiche = emblematique?.nom ?: plat.recette.pays?.let(::nomPays)
            paysAffiche?.let {
                Text(it, style = TableTheme.typo.corps, color = couleurs.texteSecondaire)
            }
            when (val compatibilite = plat.compatibilite) {
                Compatibilite.Compatible -> Unit
                is Compatibilite.Signalee -> Text(stringResource(R.string.explorer_signalee),
                    style = TableTheme.typo.corps, color = couleurs.texteSecondaire)
                is Compatibilite.Adaptable -> compatibilite.substitutions.forEach {
                    Text(stringResource(R.string.explorer_substitution, it.ingredient, stringResource(it.remplacement.libelle())),
                        style = TableTheme.typo.corps, color = couleurs.action)
                }
            }
            if (plat.materiel.isEmpty()) Text(stringResource(R.string.explorer_materiel_inconnu),
                style = TableTheme.typo.corps, color = couleurs.texteSecondaire)
        }
    }
}
@Composable
private fun CarteCocktail(
    cocktail: CocktailCarteExplorer,
    favori: Boolean,
    onFavori: () -> Unit,
    photoLocale: String?,
    onClick: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().clip(TableTheme.formes.photo).clickable(onClick = onClick)) {
        Box {
            AsyncImage(
                photoLocale ?: cocktail.apercu.photoUrl, null,
                Modifier.fillMaxWidth().aspectRatio(1.05f).clip(TableTheme.formes.photo)
                    .background(TableTheme.couleurs.teinteAccent),
                contentScale = ContentScale.Crop,
            )
            com.example.m1_android_project.core.designsystem.composant.BoutonFavori(
                favori = favori,
                onFavoriChange = { onFavori() },
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(4.dp),
                surPhoto = true,
            )
        }
        Text(cocktail.apercu.nom, Modifier.padding(top = TableTheme.espacements.s),
            style = TableTheme.typo.action, color = TableTheme.couleurs.texte)
        Text(
            stringResource(if (cocktail.contientAlcool) R.string.explorer_avec_alcool else R.string.explorer_sans_alcool),
            style = TableTheme.typo.corps, color = TableTheme.couleurs.texteSecondaire,
        )
    }
}

@Composable
private fun CarteVin(vin: Vin, favori: Boolean, onFavori: () -> Unit, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(TableTheme.formes.carte).clickable(onClick = onClick)
            .padding(vertical = TableTheme.espacements.m),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(vin.nom, style = TableTheme.typo.action, color = TableTheme.couleurs.texte)
            Text(vin.cepage, style = TableTheme.typo.corps, color = TableTheme.couleurs.texteSecondaire)
        }
        com.example.m1_android_project.core.designsystem.composant.BoutonFavori(
            favori = favori,
            onFavoriChange = { onFavori() },
        )
    }
}

private fun CouleurVin.libelle(): Int = when (this) {
    CouleurVin.Rouge -> R.string.vin_rouge
    CouleurVin.Blanc -> R.string.vin_blanc
    CouleurVin.Rose -> R.string.vin_rose
    CouleurVin.Effervescent -> R.string.vin_effervescent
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
