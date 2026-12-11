package com.example.m1_android_project

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.m1_android_project.accords.AccordsRoute
import com.example.m1_android_project.accords.TableDressee
import com.example.m1_android_project.carte.CarteRoute
import com.example.m1_android_project.core.designsystem.composant.BarreNavigation
import com.example.m1_android_project.core.designsystem.composant.ElementBarre
import com.example.m1_android_project.core.designsystem.icone.IconeAccords
import com.example.m1_android_project.core.designsystem.icone.IconeCarte
import com.example.m1_android_project.core.designsystem.icone.IconeCourses
import com.example.m1_android_project.core.designsystem.icone.IconeExplorer
import com.example.m1_android_project.core.designsystem.icone.IconeFavoris
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.PlaceMenu
import com.example.m1_android_project.core.navigation.LocalPorteeEcran
import com.example.m1_android_project.core.navigation.LocalRetoucheOnglet
import com.example.m1_android_project.core.navigation.LocalTransitionPartagee
import com.example.m1_android_project.core.navigation.Onglet
import com.example.m1_android_project.core.navigation.Routes
import com.example.m1_android_project.core.navigation.allerA
import com.example.m1_android_project.core.navigation.onglet
import com.example.m1_android_project.core.navigation.ouvrirExplorerAvecFiltre
import com.example.m1_android_project.core.state.servie
import com.example.m1_android_project.courses.CompteurCoursesViewModel
import com.example.m1_android_project.courses.CoursesRoute
import com.example.m1_android_project.explorer.ExplorerRoute
import com.example.m1_android_project.explorer.CarteMondeRoute
import com.example.m1_android_project.explorer.ChoixExplorer
import com.example.m1_android_project.favoris.FavorisRoute
import com.example.m1_android_project.menu.CLE_CHOIX_MENU
import com.example.m1_android_project.menu.ComposerMenuRoute
import com.example.m1_android_project.menu.categorie
import com.example.m1_android_project.menu.choisir
import com.example.m1_android_project.menu.encoderChoix
import com.example.m1_android_project.premierlancement.premierLancement
import com.example.m1_android_project.recette.FicheRecetteRoute
import kotlinx.coroutines.flow.MutableSharedFlow

/** Les cinq onglets et ce qui s'ouvre par-dessus. La barre n'existe que sur un onglet */
@Composable
fun TableApp(
    modifier: Modifier = Modifier,
    premierLancement: Boolean = false,
    splashTermine: () -> Boolean = { true },
    navController: NavHostController = rememberNavController(),
    compteurCourses: CompteurCoursesViewModel = hiltViewModel(),
) {
    val entree by navController.currentBackStackEntryAsState()
    val onglet = entree?.destination.onglet()
    // La barre garde son onglet pendant qu'elle descend
    val dernierOnglet = remember { mutableStateOf(Onglet.Carte) }
    if (onglet != null) dernierOnglet.value = onglet
    val aAcheter by compteurCourses.aAcheter.collectAsStateWithLifecycle()
    val elements = Onglet.entries.map { cible ->
        ElementBarre(stringResource(cible.libelle), cible.icone(), badge = if (cible == Onglet.Courses) aAcheter else null)
    }
    val retouches = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }

    Scaffold(
        modifier = modifier,
        containerColor = TableTheme.couleurs.fond,
        bottomBar = {
            AnimatedVisibility(
                visible = onglet != null,
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
            ) {
                BarreNavigation(
                    elements = elements,
                    selection = dernierOnglet.value.ordinal,
                    onSelection = { index ->
                        val choisi = Onglet.entries[index]
                        if (choisi == onglet) retouches.tryEmit(Unit) else navController.allerA(choisi)
                    },
                )
            }
        },
    ) { marges ->
        SharedTransitionLayout(Modifier.padding(marges)) {
            CompositionLocalProvider(
                LocalTransitionPartagee provides this,
                LocalRetoucheOnglet provides retouches,
            ) {
                NavHost(
                    navController = navController,
                    startDestination = if (premierLancement) Routes.Nappe else Routes.Carte,
                    enterTransition = { Fondu.entree },
                    exitTransition = { Fondu.sortie },
                    popEnterTransition = { Fondu.entree },
                    popExitTransition = { Fondu.sortie },
                ) {
                    ecran<Routes.Carte> {
                        CarteRoute(
                            onOuvrirFiche = { navController.navigate(Routes.Fiche(it)) },
                            onOuvrirCocktail = { navController.navigate(Routes.Cocktail(it)) },
                            onOuvrirVin = { navController.navigate(Routes.Vin(it)) },
                            onOuvrirExplorer = { navController.ouvrirExplorerAvecFiltre(it) },
                            onOuvrirReglages = { navController.navigate(Routes.Reglages) },
                            onOuvrirAPropos = { navController.navigate(Routes.APropos) },
                        )
                    }
                    ecran<Routes.APropos> {
                        com.example.m1_android_project.apropos.AProposRoute(onRetour = { navController.popBackStack() })
                    }
                    ecran<Routes.Reglages> {
                        com.example.m1_android_project.reglages.ReglagesRoute(onRetour = { navController.popBackStack() }, onAPropos = { navController.navigate(Routes.APropos) })
                    }
                    ecran<Routes.Explorer> {
                        ExplorerRoute(
                            onOuvrirFiche = { navController.navigate(Routes.Fiche(it)) },
                            onOuvrirCocktail = { navController.navigate(Routes.Cocktail(it)) },
                            onOuvrirVin = { navController.navigate(Routes.Vin(it)) },
                            onOuvrirCarteMonde = { navController.navigate(Routes.CarteMonde) },
                        )
                    }
                    ecran<Routes.CarteMonde> {
                        CarteMondeRoute(
                            onRetour = { navController.popBackStack() },
                            onPays = { navController.navigate(Routes.Explorer(pays = it.paysApi, emblematique = it.platId, paysCode = it.code)) },
                        )
                    }
                    ecran<Routes.Accords> {
                        AccordsRoute(
                            onOuvrirFiche = { navController.navigate(Routes.Fiche(it)) },
                            onOuvrirCocktail = { navController.navigate(Routes.Cocktail(it)) },
                            onOuvrirVin = { navController.navigate(Routes.Vin(it)) },
                            onComposerMenu = { navController.composerMenu(it) },
                        )
                    }
                    ecran<Routes.Courses> {
                        CoursesRoute(
                            onOuvrirCarte = { navController.allerA(Onglet.Carte) },
                            onOuvrirFiche = { navController.ouvrirFicheDe(it) },
                            onOuvrirMenu = { navController.navigate(Routes.ComposerMenu(it)) },
                        )
                    }
                    ecran<Routes.Favoris> {
                        FavorisRoute(
                            onOuvrirPlat = { navController.navigate(Routes.Fiche(it)) },
                            onOuvrirCocktail = { navController.navigate(Routes.Cocktail(it)) },
                            onOuvrirVin = { navController.navigate(Routes.Vin(it)) },
                            onOuvrirMenu = { navController.navigate(Routes.ComposerMenu(it)) },
                            onComposerMenu = { navController.navigate(Routes.ComposerMenu()) },
                        )
                    }
                    premierLancement(
                        splashTermine = splashTermine,
                        onNappeFinie = {
                            navController.navigate(Routes.PremierLancement) { popUpTo<Routes.Nappe> { inclusive = true } }
                        },
                        onTermine = {
                            navController.navigate(Routes.Carte) { popUpTo<Routes.PremierLancement> { inclusive = true } }
                        },
                    )
                    // La photo vole jusqu'à l'en-tête pendant que le reste apparaît autour
                    ecran<Routes.Fiche>(
                        entree = { fadeIn(tween(260, delayMillis = 120)) },
                        // Suivie au doigt pendant le retour prédictif
                        sortieRetour = { fadeOut(tween(260)) + scaleOut(targetScale = .9f) },
                    ) {
                        FicheRecetteRoute(
                            onRetour = { navController.popBackStack() },
                            onDresserTable = { navController.navigate(Routes.Table(it)) },
                            onCuisiner = { id, portions -> navController.navigate(Routes.Cuisine(id, portions)) },
                            onOuvrirCourses = { navController.allerA(Onglet.Courses) },
                        )
                    }
                    ecran<Routes.Table>(
                        entree = { fadeIn(tween(260, delayMillis = 120)) },
                        sortieRetour = { fadeOut(tween(260)) + scaleOut(targetScale = .9f) },
                    ) {
                        AccordsRoute(
                            onOuvrirFiche = { navController.ouvrirFiche(it) },
                            onOuvrirCocktail = { navController.navigate(Routes.Cocktail(it)) },
                            onOuvrirVin = { navController.navigate(Routes.Vin(it)) },
                            onRetour = { navController.popBackStack() },
                            onComposerMenu = { navController.composerMenu(it) },
                        )
                    }
                    ecran<Routes.ComposerMenu> { entreePile ->
                        val choix by entreePile.savedStateHandle.getStateFlow<String?>(CLE_CHOIX_MENU, null).collectAsStateWithLifecycle()
                        ComposerMenuRoute(
                            choix = choix,
                            onChoixTraite = { entreePile.savedStateHandle[CLE_CHOIX_MENU] = null },
                            onRetour = { navController.popBackStack() },
                            onChoisir = { place -> navController.navigate(Routes.ChoixMenu(place.name, place.categorie)) },
                            onOuvrirFiche = { navController.ouvrirFicheDe(it) },
                            onOuvrirCourses = { navController.allerA(Onglet.Courses) },
                        )
                    }
                    ecran<Routes.ChoixMenu> { entreePile ->
                        val place = PlaceMenu.valueOf(entreePile.toRoute<Routes.ChoixMenu>().place)
                        // La fiche touchée revient au menu au lieu de s'ouvrir
                        val rendre: (String) -> Unit = { id ->
                            navController.previousBackStackEntry?.savedStateHandle?.set(CLE_CHOIX_MENU, encoderChoix(place, id))
                            navController.popBackStack()
                        }
                        ExplorerRoute(
                            onOuvrirFiche = rendre,
                            onOuvrirCocktail = rendre,
                            onOuvrirVin = rendre,
                            choix = ChoixExplorer(stringResource(place.choisir), boissons = place == PlaceMenu.Boisson),
                            onRetour = { navController.popBackStack() },
                        )
                    }
                    ecran<Routes.Vin>(
                        entree = { fadeIn(tween(260, delayMillis = 120)) },
                        sortieRetour = { fadeOut(tween(260)) + scaleOut(targetScale = .9f) },
                    ) {
                        com.example.m1_android_project.vin.FicheVinRoute(
                            onRetour = { navController.popBackStack() },
                        )
                    }
                    ecran<Routes.Cuisine> {
                        com.example.m1_android_project.cuisine.CuisineRoute(onRetour = { navController.popBackStack() })
                    }
                    ecran<Routes.Cocktail>(
                        entree = { fadeIn(tween(260, delayMillis = 120)) },
                        sortieRetour = { fadeOut(tween(260)) + scaleOut(targetScale = .9f) },
                    ) {
                        com.example.m1_android_project.cocktail.FicheCocktailRoute(
                            onRetour = { navController.popBackStack() },
                            onPreparer = { id, verres -> navController.navigate(Routes.Cuisine(id, verres)) },
                        )
                    }
                }
            }
        }
    }
}

private fun NavHostController.ouvrirFicheDe(id: String) = when {
    id.startsWith("vin:") -> navigate(Routes.Vin(id))
    id.startsWith("cocktaildb:") -> navigate(Routes.Cocktail(id))
    else -> navigate(Routes.Fiche(id))
}

// Le premier verre de la table devient la boisson du menu
private fun NavHostController.composerMenu(table: TableDressee) = navigate(
    Routes.ComposerMenu(plat = table.plat.id, dessert = table.dessert.servie()?.id, boisson = table.verre.servie()?.id),
)

// Le plat de la table est souvent la fiche d'où l'on vient : on y retourne
private fun NavHostController.ouvrirFiche(id: String) {
    val precedente = previousBackStackEntry
    if (precedente?.destination?.hasRoute<Routes.Fiche>() == true && precedente.toRoute<Routes.Fiche>().id == id) {
        popBackStack()
    } else {
        navigate(Routes.Fiche(id))
    }
}

/** Destination qui donne sa portée d'animation à la photo partagée */
private inline fun <reified T : Any> NavGraphBuilder.ecran(
    noinline entree: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition)? = null,
    noinline sortieRetour: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition)? = null,
    crossinline contenu: @Composable (NavBackStackEntry) -> Unit,
) = composable<T>(enterTransition = entree, popExitTransition = sortieRetour) { entreePile ->
    CompositionLocalProvider(LocalPorteeEcran provides this) { contenu(entreePile) }
}

private fun Onglet.icone(): @Composable (Boolean) -> Unit = when (this) {
    Onglet.Carte -> { actif -> IconeCarte(actif) }
    Onglet.Explorer -> { actif -> IconeExplorer(actif) }
    Onglet.Accords -> { actif -> IconeAccords(actif) }
    Onglet.Courses -> { actif -> IconeCourses(actif) }
    Onglet.Favoris -> { actif -> IconeFavoris(actif) }
}

/** L'écran sortant s'efface, puis l'entrant se pose : aucun ordre suggéré entre les onglets */
private object Fondu {
    val entree = fadeIn(tween(220, delayMillis = 90)) + scaleIn(tween(220, delayMillis = 90), initialScale = 0.97f)
    val sortie = fadeOut(tween(90))
}
