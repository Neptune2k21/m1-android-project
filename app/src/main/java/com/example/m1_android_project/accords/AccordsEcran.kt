package com.example.m1_android_project.accords

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.data.CATEGORIE_DESSERT
import com.example.m1_android_project.core.designsystem.composant.BadgeAlcool
import com.example.m1_android_project.core.designsystem.composant.BadgeSansAlcool
import com.example.m1_android_project.core.designsystem.composant.BoutonRetour
import com.example.m1_android_project.core.designsystem.composant.BoutonSecondaire
import com.example.m1_android_project.core.designsystem.composant.LignePointillee
import com.example.m1_android_project.core.designsystem.composant.MentionSanitaire
import com.example.m1_android_project.core.designsystem.composant.PastilleNumero
import com.example.m1_android_project.core.designsystem.composant.Selecteur
import com.example.m1_android_project.core.designsystem.composant.TitreAccentue
import com.example.m1_android_project.core.designsystem.composant.langueDesTextes
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.Boisson
import com.example.m1_android_project.core.model.Cocktail
import com.example.m1_android_project.core.model.CouleurVin
import com.example.m1_android_project.core.model.ElementCarte
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.lireTemps
import com.example.m1_android_project.core.model.nomPays
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.Place
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.state.servie
import com.example.m1_android_project.core.ui.StateScreen
import com.example.m1_android_project.core.ui.texteDuree

@Composable
fun AccordsRoute(
    onOuvrirFiche: (String) -> Unit,
    onOuvrirCocktail: (String) -> Unit,
    onOuvrirVin: (String) -> Unit,
    modifier: Modifier = Modifier,
    onRetour: (() -> Unit)? = null,
    onComposerMenu: (TableDressee) -> Unit = {},
    viewModel: AccordsViewModel = hiltViewModel(),
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()

    AccordsEcran(
        etat = etat,
        onReessayer = viewModel::reessayer,
        onChoixAlcool = viewModel::choisirAlcool,
        onOuvrirFiche = onOuvrirFiche,
        onOuvrirCocktail = onOuvrirCocktail,
        onOuvrirVin = onOuvrirVin,
        modifier = modifier,
        onRetour = onRetour,
        onComposerMenu = onComposerMenu,
    )
}

/** La table dressée d'un plat : dans l'onglet sans retour, depuis une fiche avec */
@Composable
fun AccordsEcran(
    etat: UiState<TableDressee>,
    onReessayer: () -> Unit,
    onChoixAlcool: (Boolean) -> Unit,
    onOuvrirFiche: (String) -> Unit,
    onOuvrirCocktail: (String) -> Unit,
    onOuvrirVin: (String) -> Unit,
    modifier: Modifier = Modifier,
    onRetour: (() -> Unit)? = null,
    onComposerMenu: (TableDressee) -> Unit = {},
) {
    val table = (etat as? UiState.Contenu)?.donnees

    Column(modifier.fillMaxSize().background(TableTheme.couleurs.fond)) {
        EnTete(onRetour, table, onChoixAlcool)
        StateScreen(etat, onReessayer, Modifier.weight(1f)) { servie ->
            Corps(
                table = servie,
                onReessayer = onReessayer,
                onBoisson = { boisson -> if (boisson is Vin) onOuvrirVin(boisson.id) else onOuvrirCocktail(boisson.id) },
                onRecette = { onOuvrirFiche(it.id) },
                onComposerMenu = { onComposerMenu(servie) },
            )
        }
    }
}

@Composable
private fun EnTete(onRetour: (() -> Unit)?, table: TableDressee?, onChoixAlcool: (Boolean) -> Unit) {
    val selecteur = table?.selecteur == true
    if (onRetour == null && !selecteur) return
    val espacements = TableTheme.espacements

    Row(
        Modifier.fillMaxWidth().padding(horizontal = espacements.s, vertical = espacements.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onRetour != null) BoutonRetour(onRetour) else Spacer(Modifier.width(espacements.cibleTactile))
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (selecteur) {
                Selecteur(
                    options = listOf(stringResource(R.string.table_avec_alcool), stringResource(R.string.table_sans_alcool)),
                    selection = if (table?.avecAlcool == true) 0 else 1,
                    onSelection = { onChoixAlcool(it == 0) },
                )
            }
        }
        Spacer(Modifier.width(espacements.cibleTactile))
    }
}

@Composable
private fun Corps(
    table: TableDressee,
    onReessayer: () -> Unit,
    onBoisson: (Boisson) -> Unit,
    onRecette: (Recette) -> Unit,
    onComposerMenu: () -> Unit,
) {
    val espacements = TableTheme.espacements
    val marge = Modifier.padding(horizontal = espacements.marge)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = espacements.s, bottom = espacements.xxl)) {
        TitreAccentue(stringResource(R.string.table_titre), stringResource(R.string.table_titre_accent), marge)
        TableIllustree(
            table = table,
            onPlat = { onRecette(table.plat) },
            onVerre = { table.verre.servie()?.let(onBoisson) },
            onCocktail = { table.cocktail.servie()?.let(onBoisson) },
            onDessert = { table.dessert.servie()?.let(onRecette) },
            modifier = marge.padding(top = espacements.xl),
        )
        Column(marge.padding(top = espacements.xl)) {
            HorizontalDivider(thickness = espacements.filetFort, color = TableTheme.couleurs.filetFort)
            Ligne(1, table.plat.nom, origine(table.plat), principal = true, onClick = { onRecette(table.plat) }) {
                Text(stringResource(R.string.table_le_plat), style = TableTheme.typo.secondaire, color = TableTheme.couleurs.texteSecondaire)
            }
            LignePlace(
                numero = 2,
                place = table.verre,
                role = stringResource(if (table.avecAlcool) R.string.table_role_vin else R.string.table_role_boisson),
                vide = stringResource(R.string.table_boisson_vide),
                onOuvrir = onBoisson,
                onReessayer = onReessayer,
                detail = { detailBoisson(it) },
                fin = { BadgeBoisson(it) },
            )
            LignePlace(
                numero = 3,
                place = table.cocktail,
                role = stringResource(if (table.avecAlcool) R.string.table_role_cocktail else R.string.table_role_boisson),
                vide = stringResource(R.string.table_boisson_vide),
                onOuvrir = onBoisson,
                onReessayer = onReessayer,
                detail = { detailBoisson(it) },
                fin = { BadgeBoisson(it) },
            )
            LignePlace(
                numero = 4,
                place = table.dessert,
                role = stringResource(R.string.table_role_dessert),
                vide = stringResource(
                    if (table.plat.categorie == CATEGORIE_DESSERT) R.string.table_deja_dessert else R.string.table_dessert_vide,
                ),
                onOuvrir = onRecette,
                onReessayer = onReessayer,
                detail = { origine(it) },
                fin = { dessert ->
                    val duree = lireTemps(dessert.etapes).preparationMinutes
                    Text(
                        duree?.let { texteDuree(it) } ?: stringResource(R.string.table_le_dessert),
                        style = TableTheme.typo.secondaire,
                        color = if (duree != null) TableTheme.couleurs.texte else TableTheme.couleurs.texteSecondaire,
                    )
                },
            )
        }
        BoutonSecondaire(stringResource(R.string.menu_faire_menu), onComposerMenu, marge.fillMaxWidth().padding(top = espacements.xl))
        AnimatedVisibility(table.alcoolServi, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            MentionSanitaire(marge.padding(top = espacements.xl))
        }
    }
}

/** Ce qui est servi s'ouvre ; une place vide dit pourquoi, et se réessaie si c'est le réseau */
@Composable
private fun <T : ElementCarte> LignePlace(
    numero: Int,
    place: Place<T>,
    role: String,
    vide: String,
    onOuvrir: (T) -> Unit,
    onReessayer: () -> Unit,
    detail: @Composable (T) -> String?,
    fin: @Composable (T) -> Unit,
) {
    when (place) {
        is Place.Servie -> Ligne(numero, place.contenu.nom, detail(place.contenu), principal = true, role = role, onClick = { onOuvrir(place.contenu) }) {
            fin(place.contenu)
        }
        Place.EnCours -> Ligne(numero, role, stringResource(R.string.table_en_cours))
        Place.Vide -> Ligne(numero, role, vide)
        is Place.Indisponible -> Ligne(
            numero,
            role,
            stringResource(if (place.cause == AppError.HorsLigne) R.string.table_hors_ligne else R.string.table_indisponible),
            onClick = onReessayer,
        ) {
            Text(stringResource(R.string.reessayer), style = TableTheme.typo.action, color = TableTheme.couleurs.action)
        }
    }
}

@Composable
private fun Ligne(
    numero: Int,
    libelle: String,
    detail: String?,
    principal: Boolean = false,
    role: String? = null,
    onClick: (() -> Unit)? = null,
    fin: @Composable () -> Unit = {},
) {
    val couleurs = TableTheme.couleurs
    val annonce = Modifier.semantics { if (role != null) contentDescription = role }

    LignePointillee(
        libelle = libelle,
        modifier = (if (onClick != null) annonce.clickable(onClick = onClick) else annonce).heightIn(min = TableTheme.espacements.cibleTactile),
        couleurLibelle = if (principal) couleurs.texte else couleurs.texteSecondaire,
        styleLibelle = if (principal) TableTheme.typo.valeur else TableTheme.typo.libelle,
        detail = detail,
        debut = { PastilleNumero(numero) },
        fin = fin,
    )
}

@Composable
private fun BadgeBoisson(boisson: Boisson) {
    val langue = langueDesTextes()
    when {
        boisson is Vin -> BadgeAlcool(stringResource(R.string.table_badge_vin, stringResource(boisson.couleur.libelle()).lowercase(langue)))
        boisson.contientAlcool -> BadgeAlcool(stringResource(R.string.table_badge_cocktail))
        else -> BadgeSansAlcool(stringResource(R.string.table_badge_sans_alcool))
    }
}

// Le profil du vin et sa température ; les premiers ingrédients d'un cocktail, tels que l'API les donne
@Composable
private fun detailBoisson(boisson: Boisson): String? = when (boisson) {
    is Vin -> stringResource(R.string.table_vin_detail, boisson.profilGustatif, boisson.temperatureServiceCelsius)
    is Cocktail -> boisson.ingredients.take(3).joinToString { it.nom }.ifEmpty { null }
}

internal fun origine(recette: Recette): String? =
    listOfNotNull(recette.pays?.let(::nomPays) ?: recette.origineCulinaire, recette.categorie).joinToString(" · ").ifEmpty { null }

internal fun CouleurVin.libelle(): Int = when (this) {
    CouleurVin.Rouge -> R.string.vin_rouge
    CouleurVin.Blanc -> R.string.vin_blanc
    CouleurVin.Rose -> R.string.vin_rose
    CouleurVin.Effervescent -> R.string.vin_effervescent
}


@ThemePreviews
@Composable
private fun ApercuTableDressee() = TableTheme {
    AccordsEcran(
        etat = UiState.Contenu(
            TableDressee(
                plat = Recette("mealdb:52777", "Mediterranean Pasta Salad", emptyList(), emptyList(), pays = "IT", categorie = "Seafood"),
                selecteur = true,
                avecAlcool = true,
                verre = Place.Servie(
                    Vin("vin:vermentino", "Vermentino", "Vermentino", CouleurVin.Blanc, "Sec, iodé", emptyList(), temperatureServiceCelsius = 10),
                ),
                cocktail = Place.EnCours,
                dessert = Place.Indisponible(AppError.HorsLigne),
            ),
        ),
        onReessayer = {},
        onChoixAlcool = {},
        onOuvrirFiche = {},
        onOuvrirCocktail = {},
        onOuvrirVin = {},
        onRetour = {},
    )
}
