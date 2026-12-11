package com.example.m1_android_project.favoris

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.m1_android_project.R
import com.example.m1_android_project.core.data.TypeFavori
import com.example.m1_android_project.core.designsystem.composant.BoutonFavori
import com.example.m1_android_project.core.designsystem.composant.BoutonSecondaire
import com.example.m1_android_project.core.designsystem.icone.Picto
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.menu.libelleOccasion

@Composable
fun FavorisRoute(
    onOuvrirPlat: (String) -> Unit,
    onOuvrirCocktail: (String) -> Unit,
    onOuvrirVin: (String) -> Unit,
    onOuvrirMenu: (Long) -> Unit = {},
    onComposerMenu: () -> Unit = {},
    viewModel: FavorisViewModel = hiltViewModel(),
) {
    val idsPlats by viewModel.idsPlats.collectAsStateWithLifecycle()
    val idsBoissons by viewModel.idsBoissons.collectAsStateWithLifecycle()
    val plats by viewModel.favorisPlats.collectAsStateWithLifecycle()
    val boissons by viewModel.favorisBoissons.collectAsStateWithLifecycle()
    val menus by viewModel.favorisMenus.collectAsStateWithLifecycle()

    FavorisEcran(
        plats = plats,
        boissons = boissons,
        idsPlats = idsPlats,
        idsBoissons = idsBoissons,
        onOuvrirPlat = onOuvrirPlat,
        onOuvrirCocktail = onOuvrirCocktail,
        onOuvrirVin = onOuvrirVin,
        onBasculerPlat = { viewModel.basculer(TypeFavori.Plat, it) },
        onBasculerBoisson = { viewModel.basculer(TypeFavori.Boisson, it) },
        photoLocale = viewModel::photoLocale,
        menus = menus,
        onOuvrirMenu = onOuvrirMenu,
        onComposerMenu = onComposerMenu,
        onBasculerMenu = { viewModel.basculer(TypeFavori.Menu, it) },
    )
}

@Composable
fun FavorisEcran(
    plats: List<Recette>,
    boissons: List<Boisson>,
    idsPlats: Set<String>,
    idsBoissons: Set<String>,
    onOuvrirPlat: (String) -> Unit,
    onOuvrirCocktail: (String) -> Unit,
    onOuvrirVin: (String) -> Unit,
    onBasculerPlat: (String) -> Unit,
    onBasculerBoisson: (String) -> Unit,
    photoLocale: (String) -> String? = { null },
    modifier: Modifier = Modifier,
    menus: List<Menu> = emptyList(),
    onOuvrirMenu: (Long) -> Unit = {},
    onComposerMenu: () -> Unit = {},
    onBasculerMenu: (String) -> Unit = {},
) {
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    val titres = listOf(R.string.favoris_plats, R.string.favoris_boissons, R.string.favoris_menus)
    val espaces = TableTheme.espacements

    Column(
        modifier.fillMaxSize()
            .background(TableTheme.couleurs.fond)
            .padding(horizontal = espaces.marge),
    ) {
        Text(
            stringResource(R.string.onglet_favoris),
            Modifier.padding(vertical = espaces.l).semantics { heading() },
            style = TableTheme.typo.titre,
            color = TableTheme.couleurs.texte,
        )
        PrimaryTabRow(
            selectedTabIndex = onglet,
            containerColor = TableTheme.couleurs.fond,
            contentColor = TableTheme.couleurs.action,
        ) {
            titres.forEachIndexed { index, titre ->
                Tab(
                    selected = onglet == index,
                    onClick = { onglet = index },
                    text = { Text(stringResource(titre), style = TableTheme.typo.action) },
                )
            }
        }
        when (onglet) {
            0 -> if (plats.isEmpty()) {
                FavorisVides(R.string.favoris_vides_plats)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(espaces.m),
                    verticalArrangement = Arrangement.spacedBy(espaces.l),
                    contentPadding = PaddingValues(vertical = espaces.m),
                ) {
                    items(plats, key = Recette::id) { recette ->
                        CarteFavori(
                            nom = recette.nom,
                            photo = photoLocale(recette.id) ?: recette.photoUrl,
                            favori = recette.id in idsPlats,
                            onOuvrir = { onOuvrirPlat(recette.id) },
                            onFavori = { onBasculerPlat(recette.id) },
                        )
                    }
                }
            }
            1 -> if (boissons.isEmpty()) {
                FavorisVides(R.string.favoris_vides_boissons)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(espaces.m),
                    verticalArrangement = Arrangement.spacedBy(espaces.l),
                    contentPadding = PaddingValues(vertical = espaces.m),
                ) {
                    items(boissons, key = Boisson::id) { boisson ->
                        CarteFavori(
                            nom = boisson.nom,
                            photo = photoLocale(boisson.id) ?: boisson.photoUrl,
                            favori = boisson.id in idsBoissons,
                            onOuvrir = {
                                when (boisson) {
                                    is Cocktail -> onOuvrirCocktail(boisson.id)
                                    is Vin -> onOuvrirVin(boisson.id)
                                }
                            },
                            onFavori = { onBasculerBoisson(boisson.id) },
                        )
                    }
                }
            }
            else -> Menus(menus, onOuvrirMenu, onComposerMenu, onBasculerMenu, Modifier.weight(1f))
        }
    }
}

/** Composer reprend le brouillon, puis les menus au cœur */
@Composable
private fun Menus(
    menus: List<Menu>,
    onOuvrir: (Long) -> Unit,
    onComposer: () -> Unit,
    onFavori: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val espaces = TableTheme.espacements

    LazyColumn(
        modifier,
        verticalArrangement = Arrangement.spacedBy(espaces.m),
        contentPadding = PaddingValues(vertical = espaces.m),
    ) {
        item(key = "composer") {
            BoutonSecondaire(stringResource(R.string.favoris_composer_menu), onComposer, Modifier.fillMaxWidth(), picto = Picto.Plus)
        }
        if (menus.isEmpty()) item(key = "vide") { FavorisVides(R.string.favoris_vides_menus) }
        items(menus, key = Menu::id) { menu -> CarteMenu(menu, { onOuvrir(menu.id) }, { onFavori(menu.idFavori) }) }
    }
}

@Composable
private fun CarteMenu(menu: Menu, onOuvrir: () -> Unit, onFavori: () -> Unit) {
    val couleurs = TableTheme.couleurs
    val espaces = TableTheme.espacements
    val forme = TableTheme.formes.carte

    Row(
        Modifier
            .fillMaxWidth()
            .clip(forme)
            .border(espaces.filet, couleurs.filet, forme)
            .clickable(onClick = onOuvrir)
            .padding(start = espaces.l, top = espaces.m, bottom = espaces.m, end = espaces.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(libelleOccasion(menu), style = TableTheme.typo.valeur, color = couleurs.texte)
            Text(
                pluralStringResource(R.plurals.menu_convives, menu.convives, menu.convives),
                style = TableTheme.typo.secondaire,
                color = couleurs.texteSecondaire,
            )
            val noms = PlaceMenu.entries.mapNotNull { menu.elements[it]?.nom }
            if (noms.isNotEmpty()) {
                Text(
                    noms.joinToString(" · "),
                    Modifier.padding(top = espaces.s),
                    style = TableTheme.typo.corps,
                    color = couleurs.texte,
                )
            }
        }
        BoutonFavori(favori = true, onFavoriChange = { onFavori() })
    }
}

@Composable
private fun CarteFavori(
    nom: String,
    photo: String?,
    favori: Boolean,
    onOuvrir: () -> Unit,
    onFavori: () -> Unit,
) {
    val espaces = TableTheme.espacements
    Column(
        Modifier.fillMaxWidth()
            .clip(TableTheme.formes.photo)
            .clickable(onClick = onOuvrir),
    ) {
        Box {
            AsyncImage(
                model = photo,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth()
                    .aspectRatio(1.15f)
                    .background(TableTheme.couleurs.teinteAccent),
                contentScale = ContentScale.Crop,
            )
            BoutonFavori(
                favori = favori,
                onFavoriChange = { onFavori() },
                modifier = Modifier.align(Alignment.TopEnd).padding(espaces.xs),
                surPhoto = true,
            )
        }
        Text(
            nom,
            Modifier.padding(top = espaces.s),
            style = TableTheme.typo.action,
            color = TableTheme.couleurs.texte,
        )
    }
}

@Composable
private fun FavorisVides(message: Int) {
    Text(
        stringResource(message),
        Modifier.fillMaxWidth().padding(vertical = TableTheme.espacements.xl),
        style = TableTheme.typo.corps,
        color = TableTheme.couleurs.texteSecondaire,
    )
}
