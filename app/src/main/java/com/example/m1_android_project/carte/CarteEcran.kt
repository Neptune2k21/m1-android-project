package com.example.m1_android_project.carte

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.annotation.StringRes
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.m1_android_project.R
import com.example.m1_android_project.core.data.CarteDuJour
import com.example.m1_android_project.core.designsystem.composant.BadgeInfo
import com.example.m1_android_project.core.designsystem.composant.BandeauDate
import com.example.m1_android_project.core.designsystem.composant.LigneNumerotee
import com.example.m1_android_project.core.designsystem.composant.PastilleNumero
import com.example.m1_android_project.core.designsystem.composant.Puce
import com.example.m1_android_project.core.designsystem.composant.PucePays
import com.example.m1_android_project.core.designsystem.composant.TitreAccentue
import com.example.m1_android_project.core.designsystem.composant.langueDesTextes
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.ElementCarte
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.lireMateriel
import com.example.m1_android_project.core.model.lireTemps
import com.example.m1_android_project.core.model.nomPays
import com.example.m1_android_project.core.navigation.RemonterAuRetouche
import com.example.m1_android_project.core.navigation.Routes
import com.example.m1_android_project.core.navigation.photoPartagee
import com.example.m1_android_project.core.network.Sources
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.ui.StateScreen
import com.example.m1_android_project.core.ui.libelle
import com.example.m1_android_project.core.ui.texteDuree
import java.time.LocalDate

@Composable
fun CarteRoute(
    onOuvrirFiche: (String) -> Unit,
    onOuvrirCocktail: (String) -> Unit,
    onOuvrirVin: (String) -> Unit,
    onOuvrirExplorer: (Routes.Explorer) -> Unit,
    modifier: Modifier = Modifier,
    onOuvrirReglages: () -> Unit = {},
    onOuvrirAPropos: () -> Unit = {},
    viewModel: CarteViewModel = hiltViewModel(),
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.actualiser()
        onPauseOrDispose {}
    }

    CarteEcran(
        etat = etat,
        onReessayer = viewModel::reessayer,
        onOuvrirFiche = onOuvrirFiche,
        onOuvrirBoisson = { boisson -> if (boisson is Vin) onOuvrirVin(boisson.id) else onOuvrirCocktail(boisson.id) },
        onOuvrirExplorer = onOuvrirExplorer,
        modifier = modifier,
        profil = { MenuProfil(onOuvrirReglages, onOuvrirAPropos) },
    )
}

/** La carte du jour comme au restaurant : le plat en grand, puis son verre et son dessert */
@Composable
fun CarteEcran(
    etat: UiState<CarteDuJour>,
    onReessayer: () -> Unit,
    onOuvrirFiche: (String) -> Unit,
    onOuvrirBoisson: (Boisson) -> Unit,
    onOuvrirExplorer: (Routes.Explorer) -> Unit = {},
    modifier: Modifier = Modifier,
    profil: @Composable () -> Unit = {},
) {
    val espacements = TableTheme.espacements

    Column(modifier.fillMaxSize().background(TableTheme.couleurs.fond)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = espacements.marge, vertical = espacements.l),
            verticalAlignment = Alignment.CenterVertically) {
            TitreAccentue(
                stringResource(R.string.carte_titre),
                stringResource(R.string.carte_titre_accent),
                Modifier.weight(1f),
                style = TableTheme.typo.section,
            )
            profil()
        }
        StateScreen(etat, onReessayer, Modifier.weight(1f)) { carte ->
            Carte(carte, onReessayer, onOuvrirFiche, onOuvrirBoisson, onOuvrirExplorer)
        }
    }
}

@Composable
private fun Carte(
    carte: CarteDuJour,
    onReessayer: () -> Unit,
    onOuvrirFiche: (String) -> Unit,
    onOuvrirBoisson: (Boisson) -> Unit,
    onOuvrirExplorer: (Routes.Explorer) -> Unit,
) {
    val espacements = TableTheme.espacements
    val liste = rememberLazyListState()
    RemonterAuRetouche(liste)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = liste,
        contentPadding = PaddingValues(start = espacements.marge, end = espacements.marge, bottom = espacements.xxl),
    ) {
        item { BandeauDate(carte.date) }
        item {
            PhotoPlat(carte.plat, onClick = { onOuvrirFiche(carte.plat.id) }, Modifier.padding(top = espacements.l))
        }
        item {
            NomPlat(carte.plat, onClick = { onOuvrirFiche(carte.plat.id) }, Modifier.padding(top = espacements.l))
        }
        item {
            Column(Modifier.padding(top = espacements.l)) {
                HorizontalDivider(thickness = espacements.filet, color = TableTheme.couleurs.filet)
                LigneService(
                    numero = 2,
                    libelle = stringResource(R.string.carte_le_verre),
                    place = carte.verre,
                    vide = stringResource(R.string.carte_verre_vide),
                    onOuvrir = onOuvrirBoisson,
                    onReessayer = onReessayer,
                )
                LigneService(
                    numero = 3,
                    libelle = stringResource(R.string.carte_le_dessert),
                    place = carte.dessert,
                    vide = stringResource(R.string.table_dessert_vide),
                    onOuvrir = { onOuvrirFiche(it.id) },
                    onReessayer = onReessayer,
                )
            }
        }
        item { RaccourcisCarte(onOuvrirExplorer, Modifier.padding(top = espacements.xxl)) }
    }
}

internal data class Envie(
    @StringRes val libelle: Int,
    val categorie: String? = null,
    val regime: Regime? = null,
)

internal data class PaysEnVedette(val code: String, val origineCulinaire: String)

internal val envies = listOf(
    Envie(R.string.carte_envie_pates, categorie = "Pasta"),
    Envie(R.string.carte_envie_mer, categorie = "Seafood"),
    Envie(R.string.carte_envie_vegetarien, regime = Regime.Vegetarien),
    Envie(R.string.carte_envie_desserts, categorie = "Dessert"),
    Envie(R.string.carte_envie_poulet, categorie = "Chicken"),
    Envie(R.string.carte_envie_boeuf, categorie = "Beef"),
    Envie(R.string.carte_envie_petit_dejeuner, categorie = "Breakfast"),
    Envie(R.string.carte_envie_entrees, categorie = "Starter"),
    Envie(R.string.carte_envie_accompagnements, categorie = "Side"),
    Envie(R.string.carte_envie_vegetalien, categorie = "Vegan"),
)

internal val paysEnVedette = listOf(
    PaysEnVedette("FR", "French"),
    PaysEnVedette("IT", "Italian"),
    PaysEnVedette("MX", "Mexican"),
    PaysEnVedette("IN", "Indian"),
    PaysEnVedette("JP", "Japanese"),
    PaysEnVedette("CN", "Chinese"),
    PaysEnVedette("TH", "Thai"),
    PaysEnVedette("GR", "Greek"),
    PaysEnVedette("MA", "Moroccan"),
)

/** Deux accès directs aux filtres existants d’Explorer, après le repas du jour. */
@Composable
private fun RaccourcisCarte(
    onOuvrirExplorer: (Routes.Explorer) -> Unit,
    modifier: Modifier = Modifier,
) {
    val espacements = TableTheme.espacements
    Column(modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.carte_par_envie),
            style = TableTheme.typo.section,
            color = TableTheme.couleurs.texte,
        )
        LazyRow(
            modifier = Modifier.padding(top = espacements.m),
            horizontalArrangement = Arrangement.spacedBy(espacements.s),
        ) {
            items(envies, key = Envie::libelle) { envie ->
                Puce(stringResource(envie.libelle), onClick = {
                    onOuvrirExplorer(Routes.Explorer(categorie = envie.categorie, regime = envie.regime?.name))
                })
            }
        }
        Text(
            stringResource(R.string.carte_par_pays),
            modifier = Modifier.padding(top = espacements.xl),
            style = TableTheme.typo.section,
            color = TableTheme.couleurs.texte,
        )
        LazyRow(
            modifier = Modifier.padding(top = espacements.m),
            horizontalArrangement = Arrangement.spacedBy(espacements.s),
        ) {
            items(paysEnVedette, key = PaysEnVedette::code) { pays ->
                PucePays(
                    nom = nomPays(pays.code),
                    drapeau = Sources.drapeau(pays.code),
                    onClick = { onOuvrirExplorer(Routes.Explorer(pays = pays.origineCulinaire)) },
                )
            }
        }
    }
}

/** La photo grandit jusqu'à la fiche ; la durée et l'absence de four se lisent dessus */
@Composable
private fun PhotoPlat(plat: Recette, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val espacements = TableTheme.espacements
    val forme = TableTheme.formes.photo
    val temps = remember(plat) { lireTemps(plat.etapes) }
    val materiel = remember(plat) { lireMateriel(plat.etapes) }
    val duree = temps.preparationMinutes?.let { texteDuree(it) }
    val sansFour = stringResource(R.string.carte_sans_four).takeIf { materiel.isNotEmpty() && Equipement.Four !in materiel }
    val langue = langueDesTextes()
    val reperes = listOfNotNull(duree, sansFour).joinToString(" · ").ifEmpty { null }?.replaceFirstChar { it.titlecase(langue) }

    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(FormatPhoto)
            .shadow(OmbrePhoto, forme)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            Modifier
                .photoPartagee(plat.id)
                .fillMaxSize()
                .background(TableTheme.couleurs.teinteAccent),
        ) {
            AsyncImage(model = plat.photoUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Row(
            Modifier
                .align(Alignment.TopStart)
                .padding(espacements.l)
                .background(TableTheme.couleurs.surface, TableTheme.formes.badge)
                .padding(start = espacements.xs, end = espacements.m, top = espacements.xs, bottom = espacements.xs),
            horizontalArrangement = Arrangement.spacedBy(espacements.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PastilleNumero(1)
            Text(stringResource(R.string.carte_le_plat), style = TableTheme.typo.libelle, color = TableTheme.couleurs.texte)
        }
        if (reperes != null) BadgeInfo(reperes, Modifier.align(Alignment.BottomStart).padding(espacements.l))
    }
}

/** Le nom, puis d'où vient le plat et ce qu'il demande : « Italie · Plaques seulement » */
@Composable
private fun NomPlat(plat: Recette, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val langue = langueDesTextes()
    val materiel = remember(plat) { lireMateriel(plat.etapes).sorted() }
    val appareils = materiel.mapIndexed { rang, appareil ->
        stringResource(appareil.libelle()).let { if (rang == 0) it else it.lowercase(langue) }
    }
    val besoin = when (appareils.size) {
        0 -> null
        1 -> stringResource(R.string.carte_materiel_seul, appareils.first())
        else -> appareils.joinToString(", ")
    }
    val origine = plat.pays?.let(::nomPays) ?: plat.origineCulinaire
    val sousTitre = listOfNotNull(origine, besoin).joinToString(" · ").ifEmpty { null }

    Column(modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)) {
        Text(plat.nom, style = TableTheme.typo.titre, color = TableTheme.couleurs.texte)
        if (sousTitre != null) {
            Text(
                sousTitre,
                modifier = Modifier.padding(top = TableTheme.espacements.s),
                style = TableTheme.typo.corps,
                color = TableTheme.couleurs.texteSecondaire,
            )
        }
    }
}

/** Ce qui est servi s'ouvre ; une place vide dit pourquoi, et se réessaie si c'est le réseau */
@Composable
private fun <T : ElementCarte> LigneService(
    numero: Int,
    libelle: String,
    place: Place<T>,
    vide: String,
    onOuvrir: (T) -> Unit,
    onReessayer: () -> Unit,
) {
    when (place) {
        is Place.Servie -> LigneNumerotee(libelle, place.contenu.nom, numero = numero, onClick = { onOuvrir(place.contenu) })
        Place.Vide -> LigneNumerotee(libelle, "—", numero = numero, detail = vide)
        Place.EnCours -> LigneNumerotee(libelle, "…", numero = numero, detail = stringResource(R.string.table_en_cours))
        is Place.Indisponible -> LigneNumerotee(
            libelle,
            stringResource(R.string.reessayer),
            numero = numero,
            detail = stringResource(if (place.cause == AppError.HorsLigne) R.string.table_hors_ligne else R.string.table_indisponible),
            onClick = onReessayer,
        )
    }
}

private const val FormatPhoto = 6 / 5f
private val OmbrePhoto = 8.dp

@ThemePreviews
@Composable
private fun ApercuCarte() = TableTheme {
    CarteEcran(
        etat = UiState.Contenu(
            CarteDuJour(
                date = LocalDate.of(2026, 11, 5),
                plat = Recette(
                    "mealdb:52777",
                    "Mediterranean Pasta Salad",
                    emptyList(),
                    listOf("Bring a pan of salted water to the boil and cook the pasta for 10 minutes."),
                    pays = "IT",
                ),
                verre = Place.Servie(
                    Vin("vin:vermentino", "Vermentino", "Vermentino", CouleurVin.Blanc, "Sec, iodé", emptyList(), temperatureServiceCelsius = 10),
                ),
                dessert = Place.Indisponible(AppError.HorsLigne),
            ),
        ),
        onReessayer = {},
        onOuvrirFiche = {},
        onOuvrirBoisson = {},
    )
}

@ThemePreviews
@Composable
private fun ApercuCarteSansAlcool() = TableTheme {
    CarteEcran(
        etat = UiState.Contenu(
            CarteDuJour(
                date = LocalDate.of(2026, 11, 5),
                plat = Recette("mealdb:52772", "Teriyaki Chicken Casserole", emptyList(), listOf("Preheat oven to 180C."), pays = "JP"),
                verre = Place.Servie(Cocktail("cocktaildb:12862", "Lassi - Mango", false, emptyList(), listOf("Blend."))),
                dessert = Place.Vide,
            ),
        ),
        onReessayer = {},
        onOuvrirFiche = {},
        onOuvrirBoisson = {},
    )
}
