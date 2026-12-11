package com.example.m1_android_project.courses

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.Bandeau
import com.example.m1_android_project.core.designsystem.composant.BoutonSecondaire
import com.example.m1_android_project.core.designsystem.composant.CompteurPortions
import com.example.m1_android_project.core.designsystem.composant.EtatVide
import com.example.m1_android_project.core.designsystem.composant.LigneIngredient
import com.example.m1_android_project.core.designsystem.composant.Puce
import com.example.m1_android_project.core.designsystem.composant.Rubrique
import com.example.m1_android_project.core.designsystem.composant.TitreAccentue
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.ArticleCourses
import com.example.m1_android_project.core.model.LigneCourses
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlatCourses
import com.example.m1_android_project.core.model.Rayon
import com.example.m1_android_project.core.model.lignes
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.navigation.RemonterAuRetouche
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.ui.StateScreen
import com.example.m1_android_project.core.ui.texteQuantite
import com.example.m1_android_project.menu.libelleOccasion

@Composable
fun CoursesRoute(
    onOuvrirCarte: () -> Unit,
    onOuvrirFiche: (String) -> Unit,
    modifier: Modifier = Modifier,
    onOuvrirMenu: (Long) -> Unit = {},
    viewModel: CoursesViewModel = hiltViewModel(),
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val retrait by viewModel.retrait.collectAsStateWithLifecycle()

    CoursesEcran(
        etat = etat,
        retrait = retrait,
        actions = ActionsCourses(
            choisir = viewModel::choisir,
            cocher = viewModel::cocher,
            changerPortions = viewModel::changerPortions,
            retirerCoches = viewModel::retirerCoches,
            retirerPlat = viewModel::retirerPlat,
            annulerRetrait = viewModel::annulerRetrait,
            ouvrirCarte = onOuvrirCarte,
            ouvrirFiche = onOuvrirFiche,
            ouvrirMenu = onOuvrirMenu,
        ),
        modifier = modifier,
    )
}

/** Ce que l'écran peut demander, regroupé pour ne pas aligner dix paramètres */
data class ActionsCourses(
    val choisir: (cle: String?) -> Unit = {},
    val cocher: (LigneCourses, Boolean) -> Unit = { _, _ -> },
    val changerPortions: (Int) -> Unit = {},
    val retirerCoches: () -> Unit = {},
    val retirerPlat: () -> Unit = {},
    val annulerRetrait: () -> Unit = {},
    val ouvrirCarte: () -> Unit = {},
    val ouvrirFiche: (String) -> Unit = {},
    val ouvrirMenu: (Long) -> Unit = {},
)

/** Tous les plats additionnés pour le magasin, ou un seul avec son nombre de personnes */
@Composable
fun CoursesEcran(
    etat: UiState<ListeCourses>,
    retrait: Retrait?,
    actions: ActionsCourses,
    modifier: Modifier = Modifier,
) {
    val espacements = TableTheme.espacements

    Column(modifier.fillMaxSize().background(TableTheme.couleurs.fond)) {
        TitreAccentue(
            stringResource(R.string.courses_titre),
            stringResource(R.string.courses_titre_accent),
            Modifier.padding(horizontal = espacements.marge, vertical = espacements.l),
            style = TableTheme.typo.section,
        )
        Box(Modifier.weight(1f)) {
            // La liste est sur le téléphone : jamais d'erreur à réessayer
            StateScreen(etat, onReessayer = {}, Modifier.fillMaxSize()) { liste -> Liste(liste, actions) }
            Annulation(retrait, actions.annulerRetrait, Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun Liste(liste: ListeCourses, actions: ActionsCourses) {
    val espacements = TableTheme.espacements
    val defilement = rememberLazyListState()
    RemonterAuRetouche(defilement)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = defilement,
        contentPadding = PaddingValues(start = espacements.marge, end = espacements.marge, bottom = espacements.xxl),
    ) {
        if (liste.plats.isEmpty()) {
            item(key = "vide") {
                EtatVide(
                    rubrique = stringResource(R.string.courses_vide_rubrique),
                    titre = stringResource(R.string.courses_vide_titre),
                    texte = stringResource(R.string.courses_vide_texte),
                    modifier = Modifier.animateItem(),
                    action = stringResource(R.string.courses_vide_action),
                    onAction = actions.ouvrirCarte,
                )
            }
            return@LazyColumn
        }
        item(key = "plats") { Plats(liste, actions.choisir) }
        item(key = "entete") { Entete(liste, actions.changerPortions, Modifier.padding(top = espacements.l)) }
        liste.rayons.forEach { rayon ->
            item(key = "rayon-${rayon.rayon}") {
                EnteteRayon(rayon, Modifier.animateItem().padding(top = espacements.l))
            }
            items(rayon.lignes, key = { it.ids.first() }) { ligne ->
                LigneIngredient(
                    nom = ligne.nom,
                    quantite = texteQuantite(ligne.quantite),
                    coche = ligne.coche,
                    onCocheChange = { actions.cocher(ligne, it) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
        item(key = "actions") { Actions(liste, actions, Modifier.animateItem().padding(top = espacements.l)) }
    }
}

/** « Tout » puis un plat ou un menu par puce, dans l'ordre d'ajout */
@Composable
private fun Plats(liste: ListeCourses, onChoisir: (String?) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(TableTheme.espacements.s),
    ) {
        Puce(stringResource(R.string.courses_tout), { onChoisir(null) }, selectionne = liste.selection == null)
        liste.groupes.forEach { groupe ->
            val nom = when (groupe) {
                is GroupeCourses.Plat -> groupe.plat.nom
                is GroupeCourses.DuMenu -> stringResource(R.string.courses_puce_menu, nomMenu(groupe.menu))
            }
            Puce(nom, { onChoisir(groupe.cle) }, selectionne = groupe.cle == liste.selection?.cle)
        }
    }
}

@Composable
private fun nomMenu(menu: Menu?): String = menu?.let { libelleOccasion(it) } ?: stringResource(R.string.menu_carte)

/** Pour qui on achète, et combien il en reste à prendre */
@Composable
private fun Entete(liste: ListeCourses, onPortionsChange: (Int) -> Unit, modifier: Modifier) {
    val selection = liste.selection
    val avancement = if (liste.aAcheter == 0) {
        stringResource(R.string.courses_tout_pris)
    } else {
        pluralStringResource(R.plurals.courses_a_prendre, liste.aAcheter, liste.aAcheter)
    }

    Column(modifier) {
        if (selection != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when (selection) {
                        is GroupeCourses.Plat -> stringResource(R.string.courses_pour, selection.plat.nom)
                        is GroupeCourses.DuMenu -> stringResource(R.string.courses_pour_menu, nomMenu(selection.menu))
                    },
                    Modifier.weight(1f).padding(end = TableTheme.espacements.m).semantics { heading() },
                    style = TableTheme.typo.libelle,
                    color = TableTheme.couleurs.texte,
                )
                CompteurPortions(selection.portions, onPortionsChange)
            }
            if (selection is GroupeCourses.DuMenu) {
                Text(
                    selection.plats.joinToString(" · ") { it.nom },
                    Modifier.padding(top = TableTheme.espacements.xs),
                    style = TableTheme.typo.secondaire,
                    color = TableTheme.couleurs.texteSecondaire,
                )
            }
        }
        Text(
            text = if (selection != null) {
                avancement
            } else {
                pluralStringResource(R.plurals.courses_plats, liste.plats.size, liste.plats.size) + " · " + avancement
            },
            modifier = Modifier.padding(top = TableTheme.espacements.s),
            style = TableTheme.typo.secondaire,
            color = TableTheme.couleurs.texteSecondaire,
        )
    }
}

/** Le nom du rayon et son avancement, 2/3 : deux lignes prises sur trois */
@Composable
private fun EnteteRayon(rayon: RayonCourses, modifier: Modifier) {
    val avancement = pluralStringResource(R.plurals.courses_avancement, rayon.lignes.size, rayon.pris, rayon.lignes.size)
    Rubrique(libelle(rayon.rayon), modifier) {
        Text(
            "${rayon.pris}/${rayon.lignes.size}",
            Modifier.semantics { contentDescription = avancement },
            style = TableTheme.typo.chiffre,
            color = TableTheme.couleurs.texteSecondaire,
        )
    }
}

@Composable
private fun Actions(liste: ListeCourses, actions: ActionsCourses, modifier: Modifier) {
    val selection = liste.selection
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(TableTheme.espacements.s),
        verticalArrangement = Arrangement.spacedBy(TableTheme.espacements.s),
    ) {
        if (liste.coches > 0) BoutonSecondaire(stringResource(R.string.courses_retirer_coches), actions.retirerCoches)
        when (selection) {
            is GroupeCourses.Plat -> {
                BoutonSecondaire(stringResource(R.string.courses_voir_recette), { actions.ouvrirFiche(selection.plat.recetteId) })
                BoutonSecondaire(stringResource(R.string.courses_retirer_plat), actions.retirerPlat)
            }
            is GroupeCourses.DuMenu -> {
                BoutonSecondaire(stringResource(R.string.courses_voir_menu), { actions.ouvrirMenu(selection.menuId) })
                BoutonSecondaire(stringResource(R.string.courses_retirer_menu), actions.retirerPlat)
            }
            null -> Unit
        }
    }
}

@Composable
private fun libelle(rayon: Rayon): String = stringResource(
    when (rayon) {
        Rayon.FruitsLegumes -> R.string.rayon_fruits_legumes
        Rayon.Boucherie -> R.string.rayon_boucherie
        Rayon.Poissonnerie -> R.string.rayon_poissonnerie
        Rayon.Cremerie -> R.string.rayon_cremerie
        Rayon.Boulangerie -> R.string.rayon_boulangerie
        Rayon.Epicerie -> R.string.rayon_epicerie
        Rayon.Surgeles -> R.string.rayon_surgeles
        Rayon.Boissons -> R.string.rayon_boissons
        Rayon.Autres -> R.string.rayon_autres
    },
)

/** Posé en bas, là où se trouvent les boutons qui retirent */
@Composable
private fun Annulation(retrait: Retrait?, onAnnuler: () -> Unit, modifier: Modifier) {
    // Garde le texte pendant que le bandeau s'en va
    val affiche = remember { mutableStateOf<Retrait?>(null) }
    if (retrait != null) affiche.value = retrait

    AnimatedVisibility(
        visible = retrait != null,
        modifier = modifier,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        val titre = when (val dernier = affiche.value) {
            is Retrait.Articles -> pluralStringResource(R.plurals.courses_retires, dernier.nombre, dernier.nombre)
            is Retrait.Plat -> stringResource(R.string.courses_plat_retire, dernier.nom)
            is Retrait.DuMenu -> stringResource(R.string.courses_menu_retire, nomMenu(dernier.menu))
            null -> ""
        }
        Bandeau(
            titre = titre,
            message = stringResource(
                if (affiche.value is Retrait.Articles) R.string.courses_retires_message else R.string.courses_plat_retire_message,
            ),
            modifier = Modifier.fillMaxWidth().padding(TableTheme.espacements.marge),
            action = stringResource(R.string.courses_annuler),
            onAction = onAnnuler,
        )
    }
}

private val Exemple = listOf(
    PlatCourses(
        "mealdb:1", "Salade de pâtes", 4, 6,
        listOf(
            ArticleCourses("Cherry Tomatoes", lireQuantite("250 g"), coche = true, id = 1),
            ArticleCourses("Basil", lireQuantite("1 bunch"), id = 2),
            ArticleCourses("Farfalle", lireQuantite("350 g"), id = 3),
        ),
    ),
    PlatCourses(
        "mealdb:2", "Lamb Tagine", 4, 4,
        listOf(ArticleCourses("Onions", lireQuantite("2"), id = 4), ArticleCourses("Lamb Shoulder", lireQuantite("800 g"), id = 5)),
    ),
)

@ThemePreviews
@Composable
private fun ApercuCourses() = TableTheme {
    val lignes = Exemple.lignes()
    CoursesEcran(
        UiState.Contenu(ListeCourses(Exemple, null, listOf(RayonCourses(Rayon.FruitsLegumes, lignes)))),
        Retrait.Articles(2, Exemple),
        ActionsCourses(),
    )
}

@ThemePreviews
@Composable
private fun ApercuCoursesPlat() = TableTheme {
    CoursesEcran(
        UiState.Contenu(ListeCourses(Exemple, GroupeCourses.Plat(Exemple.first()), listOf(RayonCourses(Rayon.Epicerie, listOf(Exemple.first()).lignes())))),
        null,
        ActionsCourses(),
    )
}
