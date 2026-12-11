package com.example.m1_android_project.menu

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.Bandeau
import com.example.m1_android_project.core.designsystem.composant.BoutonFavori
import com.example.m1_android_project.core.designsystem.composant.BoutonPrincipal
import com.example.m1_android_project.core.designsystem.composant.BoutonRetour
import com.example.m1_android_project.core.designsystem.composant.BoutonSecondaire
import com.example.m1_android_project.core.designsystem.composant.CompteurPortions
import com.example.m1_android_project.core.designsystem.composant.MentionSanitaire
import com.example.m1_android_project.core.designsystem.composant.langueDesTextes
import com.example.m1_android_project.core.designsystem.icone.Picto
import com.example.m1_android_project.core.designsystem.icone.Pictogramme
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.ElementMenu
import com.example.m1_android_project.core.model.Menu
import com.example.m1_android_project.core.model.PlaceMenu
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.ui.StateScreen

/** choix ->rendu par Explorer, traité une fois */
@Composable
fun ComposerMenuRoute(
    choix: String?,
    onChoixTraite: () -> Unit,
    onRetour: () -> Unit,
    onChoisir: (PlaceMenu) -> Unit,
    onOuvrirFiche: (String) -> Unit,
    onOuvrirCourses: () -> Unit,
    viewModel: ComposerMenuViewModel = hiltViewModel(),
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val avis by viewModel.avis.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val titrePartage = stringResource(R.string.menu_partager)

    LaunchedEffect(choix) {
        choix?.let(::decoderChoix)?.let { (place, id) -> viewModel.choisir(place, id) }
        if (choix != null) onChoixTraite()
    }

    ComposerMenuEcran(
        etat = etat,
        avis = avis,
        onRetour = onRetour,
        onChoisir = onChoisir,
        onRetirer = viewModel::retirer,
        onOuvrirFiche = onOuvrirFiche,
        onChanger = viewModel::changer,
        onBasculerFavori = viewModel::basculerFavori,
        onEnvoyer = viewModel::envoyerAuxCourses,
        onOuvrirCourses = onOuvrirCourses,
        onPartager = { texte ->
            val envoi = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texte)
            try {
                context.startActivity(Intent.createChooser(envoi, titrePartage))
            } catch (_: ActivityNotFoundException) {
                // Aucune application de partage
            }
        },
    )
}

@Composable
fun ComposerMenuEcran(
    etat: UiState<MenuCompose>,
    avis: AvisMenu?,
    onRetour: () -> Unit,
    onChoisir: (PlaceMenu) -> Unit,
    onRetirer: (PlaceMenu) -> Unit,
    onOuvrirFiche: (String) -> Unit,
    onChanger: (String?, Int) -> Unit,
    onBasculerFavori: () -> Unit,
    onEnvoyer: () -> Unit,
    onOuvrirCourses: () -> Unit,
    onPartager: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val compose = (etat as? UiState.Contenu)?.donnees
    var occasionOuverte by rememberSaveable { mutableStateOf(false) }
    val partage = compose?.let { texteDuMenu(it) }

    Column(modifier.fillMaxSize().background(TableTheme.couleurs.fond)) {
        EnTete(compose?.favori, onRetour, onBasculerFavori)
        Box(Modifier.weight(1f)) {
            StateScreen(etat, onReessayer = {}) { contenu ->
                Corps(contenu, { occasionOuverte = true }, onChoisir, onRetirer, onOuvrirFiche)
            }
            Avis(avis, onOuvrirCourses, Modifier.align(Alignment.BottomCenter))
        }
        Barre(actif = compose?.vide == false, onEnvoyer = onEnvoyer, onPartager = { partage?.let(onPartager) })
    }
    if (occasionOuverte && compose != null) {
        FeuilleOccasion(compose.menu, { occasionOuverte = false }) { occasion, convives ->
            onChanger(occasion, convives)
            occasionOuverte = false
        }
    }
}

@Composable
private fun EnTete(favori: Boolean?, onRetour: () -> Unit, onBasculerFavori: () -> Unit) {
    val espacements = TableTheme.espacements
    val titre = stringResource(R.string.menu_titre)

    Row(
        Modifier.fillMaxWidth().padding(horizontal = espacements.s, vertical = espacements.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoutonRetour(onRetour)
        Text(
            titre.uppercase(langueDesTextes()),
            Modifier.weight(1f).semantics {
                contentDescription = titre
                heading()
            },
            style = TableTheme.typo.rubrique,
            color = TableTheme.couleurs.texte,
            textAlign = TextAlign.Center,
        )
        if (favori != null) BoutonFavori(favori, { onBasculerFavori() }) else Spacer(Modifier.width(espacements.cibleTactile))
    }
}

@Composable
private fun Corps(
    compose: MenuCompose,
    onOccasion: () -> Unit,
    onChoisir: (PlaceMenu) -> Unit,
    onRetirer: (PlaceMenu) -> Unit,
    onOuvrirFiche: (String) -> Unit,
) {
    val espacements = TableTheme.espacements

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = espacements.marge)
            .padding(top = espacements.s, bottom = espacements.xxl),
    ) {
        Occasion(compose.menu, onOccasion)
        CarteDuMenu(compose, onChoisir, onRetirer, onOuvrirFiche, Modifier.padding(top = espacements.l))
        AnimatedVisibility(compose.details.alcool, enter = fadeIn(), exit = fadeOut()) {
            MentionSanitaire(Modifier.padding(top = espacements.l))
        }
    }
}

@Composable
private fun Occasion(menu: Menu, onModifier: () -> Unit) {
    val espacements = TableTheme.espacements
    val forme = TableTheme.formes.carte

    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = espacements.cibleTactile)
            .border(espacements.filet, TableTheme.couleurs.filet, forme)
            .clickable(role = Role.Button, onClick = onModifier)
            .padding(horizontal = espacements.l, vertical = espacements.m),
        horizontalArrangement = Arrangement.spacedBy(espacements.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Pictogramme(Picto.Calendrier, couleur = TableTheme.couleurs.texte)
        Text(occasionEtConvives(menu), Modifier.weight(1f), style = TableTheme.typo.libelle, color = TableTheme.couleurs.texte)
        Text(stringResource(R.string.menu_modifier), style = TableTheme.typo.action, color = TableTheme.couleurs.texteSecondaire)
    }
}

@Composable
private fun CarteDuMenu(
    compose: MenuCompose,
    onChoisir: (PlaceMenu) -> Unit,
    onRetirer: (PlaceMenu) -> Unit,
    onOuvrirFiche: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val couleurs = TableTheme.couleurs
    val espacements = TableTheme.espacements
    val forme = TableTheme.formes.tuile

    Column(
        modifier
            .fillMaxWidth()
            .background(couleurs.surface, forme)
            .border(espacements.filet, couleurs.accent, forme)
            .padding(horizontal = espacements.l, vertical = espacements.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.menu_carte),
            Modifier.semantics { heading() },
            style = TableTheme.typo.titre.copy(fontStyle = FontStyle.Italic),
            color = couleurs.texte,
        )
        Row(Modifier.padding(top = espacements.xs), horizontalArrangement = Arrangement.spacedBy(espacements.s)) {
            repeat(3) { Box(Modifier.size(TaillePoint).background(couleurs.accent, CircleShape)) }
        }
        PlaceMenu.entries.forEach { place ->
            PlaceDuMenu(
                place = place,
                element = compose.menu.elements[place],
                detail = detail(compose, place),
                enCours = place in compose.enCours,
                onChoisir = { onChoisir(place) },
                onRetirer = { onRetirer(place) },
                onOuvrir = onOuvrirFiche,
                modifier = Modifier.padding(top = espacements.xl),
            )
        }
    }
}

@Composable
private fun detail(compose: MenuCompose, place: PlaceMenu): String? {
    if (place == PlaceMenu.Boisson) return compose.details.sansAlcool?.let { stringResource(R.string.menu_sans_alcool, it) }
    val langue = langueDesTextes()
    return compose.details.ingredients[place]?.take(INGREDIENTS_AFFICHES)?.joinToString(", ") { it.lowercase(langue) }
}

@Composable
private fun PlaceDuMenu(
    place: PlaceMenu,
    element: ElementMenu?,
    detail: String?,
    enCours: Boolean,
    onChoisir: () -> Unit,
    onRetirer: () -> Unit,
    onOuvrir: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val couleurs = TableTheme.couleurs
    val espacements = TableTheme.espacements
    val libelle = stringResource(place.libelle)

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            libelle.uppercase(langueDesTextes()),
            Modifier.semantics { contentDescription = libelle },
            style = TableTheme.typo.rubrique,
            color = couleurs.action,
        )
        when {
            enCours -> Text(
                stringResource(R.string.menu_en_cours),
                Modifier.padding(top = espacements.s).heightIn(min = espacements.cibleTactile),
                style = TableTheme.typo.secondaire,
                color = couleurs.texteSecondaire,
            )
            element == null -> CaseVide(stringResource(place.choisir), onChoisir, Modifier.padding(top = espacements.s))
            else -> Servie(element, detail, place == PlaceMenu.Boisson, onChoisir, onRetirer, { onOuvrir(element.id) })
        }
    }
}

/** Un toucher ->changer, voir la fiche ou retirer */
@Composable
private fun Servie(
    element: ElementMenu,
    detail: String?,
    boisson: Boolean,
    onChanger: () -> Unit,
    onRetirer: () -> Unit,
    onOuvrir: () -> Unit,
) {
    val couleurs = TableTheme.couleurs
    val espacements = TableTheme.espacements
    var actions by remember { mutableStateOf(false) }

    Box {
        Column(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { actions = true }
                .padding(vertical = espacements.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(element.nom, style = TableTheme.typo.section, color = couleurs.texte, textAlign = TextAlign.Center)
            if (detail != null) {
                Text(
                    detail,
                    Modifier.padding(top = espacements.xs),
                    style = if (boisson) TableTheme.typo.corps.copy(fontStyle = FontStyle.Italic) else TableTheme.typo.secondaire,
                    color = couleurs.texteSecondaire,
                    textAlign = TextAlign.Center,
                )
            }
        }
        DropdownMenu(expanded = actions, onDismissRequest = { actions = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.menu_changer)) }, onClick = { actions = false; onChanger() })
            DropdownMenuItem(text = { Text(stringResource(R.string.menu_voir_fiche)) }, onClick = { actions = false; onOuvrir() })
            DropdownMenuItem(text = { Text(stringResource(R.string.menu_retirer)) }, onClick = { actions = false; onRetirer() })
        }
    }
}

/** Cadre pointillé ->+ Choisir une entrée */
@Composable
private fun CaseVide(texte: String, onChoisir: () -> Unit, modifier: Modifier = Modifier) {
    val couleurs = TableTheme.couleurs
    val espacements = TableTheme.espacements
    val forme = TableTheme.formes.carte
    val filet = couleurs.filetFort

    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = HauteurCase)
            .drawBehind {
                val rayon = CornerRadius(RayonCase.toPx())
                drawRoundRect(filet, cornerRadius = rayon, style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
            }
            .clip(forme)
            .clickable(role = Role.Button, onClick = onChoisir)
            .padding(horizontal = espacements.l),
        horizontalArrangement = Arrangement.spacedBy(espacements.s, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Pictogramme(Picto.Plus, couleur = couleurs.texteSecondaire)
        Text(texte, style = TableTheme.typo.action, color = couleurs.texteSecondaire)
    }
}

/** Sort de derrière les boutons */
@Composable
private fun Avis(avis: AvisMenu?, onOuvrirCourses: () -> Unit, modifier: Modifier = Modifier) {
    // Garde le texte pendant que le bandeau s'en va
    var affiche by remember { mutableStateOf(avis) }
    if (avis != null) affiche = avis

    AnimatedVisibility(
        visible = avis != null,
        modifier = modifier.padding(horizontal = TableTheme.espacements.marge, vertical = TableTheme.espacements.s),
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        when (val dernier = affiche) {
            is AvisMenu.Envoye -> Bandeau(
                titre = stringResource(if (dernier.misAJour) R.string.fiche_liste_mise_a_jour else R.string.fiche_ajoute_liste),
                message = pluralStringResource(
                    R.plurals.menu_envoye, dernier.elements, dernier.elements,
                    pluralStringResource(R.plurals.menu_convives, dernier.convives, dernier.convives),
                ),
                action = stringResource(R.string.fiche_voir_liste),
                onAction = onOuvrirCourses,
            )
            is AvisMenu.Indisponible -> Bandeau(
                titre = stringResource(R.string.menu_indisponible),
                message = stringResource(R.string.menu_indisponible_message),
            )
            null -> Unit
        }
    }
}

/** Maquette 16 ->courses en contour, partage en plein */
@Composable
private fun Barre(actif: Boolean, onEnvoyer: () -> Unit, onPartager: () -> Unit) {
    val espacements = TableTheme.espacements

    Row(
        Modifier
            .fillMaxWidth()
            .background(TableTheme.couleurs.fond)
            .padding(start = espacements.marge, end = espacements.marge, bottom = espacements.l),
        horizontalArrangement = Arrangement.spacedBy(espacements.s),
    ) {
        BoutonSecondaire(stringResource(R.string.menu_courses), onEnvoyer, Modifier.weight(0.8f), picto = Picto.Panier, actif = actif)
        BoutonPrincipal(stringResource(R.string.menu_partager), onPartager, Modifier.weight(1.2f), actif = actif)
    }
}

/** Occasion et convives validés ensemble */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeuilleOccasion(menu: Menu, onFermer: () -> Unit, onValider: (String?, Int) -> Unit) {
    val espacements = TableTheme.espacements
    var occasion by rememberSaveable { mutableStateOf(menu.occasion.orEmpty()) }
    var convives by rememberSaveable { mutableIntStateOf(menu.convives) }
    val parDefaut = libelleOccasion(menu.copy(occasion = null))

    ModalBottomSheet(
        onDismissRequest = onFermer,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = TableTheme.couleurs.fond,
        contentColor = TableTheme.couleurs.texte,
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().padding(horizontal = espacements.marge).padding(bottom = espacements.xl),
            verticalArrangement = Arrangement.spacedBy(espacements.m),
        ) {
            Text(stringResource(R.string.menu_occasion), style = TableTheme.typo.section)
            OutlinedTextField(
                occasion, { occasion = it }, Modifier.fillMaxWidth(),
                placeholder = { Text(parDefaut) },
                singleLine = true,
                shape = TableTheme.formes.bouton,
            )
            Text(stringResource(R.string.menu_convives_titre), Modifier.padding(top = espacements.s), style = TableTheme.typo.section)
            CompteurPortions(convives, { convives = it }, min = Menu.CONVIVES.first, max = Menu.CONVIVES.last)
            BoutonPrincipal(stringResource(R.string.menu_valider), { onValider(occasion, convives) }, Modifier.fillMaxWidth().padding(top = espacements.s))
        }
    }
}

/** Une ligne par place */
@Composable
private fun texteDuMenu(compose: MenuCompose): String {
    val lignes = buildList {
        add(occasionEtConvives(compose.menu))
        PlaceMenu.entries.forEach { place ->
            val element = compose.menu.elements[place] ?: return@forEach
            val nom = if (place == PlaceMenu.Boisson && compose.details.sansAlcool != null) {
                element.nom + ", " + stringResource(R.string.menu_sans_alcool, compose.details.sansAlcool)
            } else {
                element.nom
            }
            add(stringResource(R.string.menu_partage_ligne, stringResource(place.libelle), nom))
        }
        if (compose.details.alcool) add(stringResource(R.string.mention_sanitaire))
    }
    return lignes.joinToString("\n")
}

private val TaillePoint = 5.dp
private val HauteurCase = 56.dp
private val RayonCase = 14.dp
private const val INGREDIENTS_AFFICHES = 4

@ThemePreviews
@Composable
private fun ApercuMenu() = TableTheme {
    val menu = Menu(
        1, "Samedi soir", 6,
        mapOf(
            PlaceMenu.Plat to ElementMenu("mealdb:1", "Mediterranean Pasta Salad"),
            PlaceMenu.Dessert to ElementMenu("mealdb:2", "Affogato"),
            PlaceMenu.Boisson to ElementMenu("vin:vermentino", "Vermentino", parAccord = true),
        ),
        creeLe = 0,
    )
    val details = DetailsMenu(
        ingredients = mapOf(PlaceMenu.Plat to listOf("Mozzarella", "Tuna", "Olives", "Basil"), PlaceMenu.Dessert to listOf("Vanilla ice cream", "Espresso")),
        alcool = true,
        sansAlcool = "Basil lemonade",
    )
    ComposerMenuEcran(UiState.Contenu(MenuCompose(menu, favori = true, details = details)), null, {}, {}, {}, {}, { _, _ -> }, {}, {}, {}, {})
}
