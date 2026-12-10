package com.example.m1_android_project.cuisine

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.example.m1_android_project.core.designsystem.icone.Picto
import com.example.m1_android_project.core.designsystem.icone.Pictogramme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.*
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.state.UiState
import com.example.m1_android_project.core.ui.BandeauErreur
import com.example.m1_android_project.core.ui.texteQuantite
import java.util.Locale

@Composable
fun CuisineRoute(onRetour: () -> Unit, viewModel: CuisineViewModel = hiltViewModel()) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    val index by viewModel.index.collectAsStateWithLifecycle()
    val minuteur by viewModel.minuteur.collectAsStateWithLifecycle()
    val masque by viewModel.masque.collectAsStateWithLifecycle()
    val remplacement by viewModel.remplacement.collectAsStateWithLifecycle()
    var confirmerSortie by rememberSaveable { mutableStateOf(false) }
    val preparation = (etat as? UiState.Contenu)?.donnees
    fun sortir() {
        if ((minuteur?.restantes ?: 0) > 0) confirmerSortie = true
        else { viewModel.quitter(); onRetour() }
    }

    EcranAllume(preparation != null && !masque, viewModel::actualiser)
    BackHandler {
        if (preparation != null && index > 0) viewModel.precedent() else sortir()
    }
    when {
        masque -> EtatCuisine(stringResource(R.string.cocktail_masque), onRetour)
        etat is UiState.Chargement -> EtatCuisine(stringResource(R.string.cuisine_chargement), onRetour)
        etat is UiState.Erreur -> Column(Modifier.padding(TableTheme.espacements.marge)) {
            BandeauErreur((etat as UiState.Erreur).cause, viewModel::reessayer)
            BoutonSecondaire(stringResource(R.string.retour), onRetour)
        }
        preparation != null -> Column(Modifier.fillMaxSize()) {
            (etat as UiState.Contenu).erreur?.let { BandeauErreur(it, viewModel::reessayer) }
            CuisineEcran(preparation, index, minuteur,
                onPrecedent = viewModel::precedent,
                onSuivant = { if (preparation.etapes.isEmpty() || index == preparation.etapes.lastIndex) sortir()
                    else viewModel.suivant() },
                onFermer = ::sortir, onDemarrer = viewModel::demarrer, onPause = viewModel::pauseOuReprise,
                onArreter = viewModel::arreterMinuteur)
        }
    }
    if (confirmerSortie) ConfirmationCuisine(
        R.string.cuisine_quitter_titre, R.string.cuisine_quitter_message, R.string.cuisine_quitter,
        onAnnuler = { confirmerSortie = false },
        onConfirmer = { confirmerSortie = false; viewModel.quitter(); onRetour() })
    if (remplacement != null) ConfirmationCuisine(
        R.string.cuisine_remplacer_titre, R.string.cuisine_remplacer_message, R.string.cuisine_remplacer,
        viewModel::annulerRemplacement, viewModel::confirmerRemplacement)
}

@Composable
private fun EcranAllume(actif: Boolean, onReprise: () -> Unit) {
    val vue = LocalView.current
    val cycle = LocalLifecycleOwner.current.lifecycle
    val reprise by rememberUpdatedState(onReprise)
    DisposableEffect(vue, cycle, actif) {
        val precedent = vue.keepScreenOn
        fun actualiser() {
            vue.keepScreenOn = if (actif && cycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) true else precedent
        }
        val observateur = LifecycleEventObserver { _, evenement ->
            actualiser()
            if (evenement == Lifecycle.Event.ON_RESUME) reprise()
        }
        cycle.addObserver(observateur)
        actualiser()
        onDispose { cycle.removeObserver(observateur); vue.keepScreenOn = precedent }
    }
}

@Composable
fun CuisineEcran(
    preparation: Preparation,
    index: Int,
    minuteur: EtatMinuteur?,
    onPrecedent: () -> Unit,
    onSuivant: () -> Unit,
    onFermer: () -> Unit,
    onDemarrer: (Int) -> Unit,
    onPause: () -> Unit,
    modifier: Modifier = Modifier,
    onArreter: () -> Unit = {},
) {
    val espaces = TableTheme.espacements
    val couleurs = TableTheme.couleurs
    val etape = preparation.etapes.getOrNull(index)
    val defilement = rememberScrollState()
    LaunchedEffect(index) { defilement.scrollTo(0) }
    Column(modifier.fillMaxSize().background(couleurs.fond).padding(espaces.marge)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val fermer = stringResource(R.string.cuisine_fermer)
            TextButton(onClick = onFermer, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .semantics { contentDescription = fermer }) {
                Pictogramme(Picto.Fermer, couleur = couleurs.texte)
            }
            Text(stringResource(R.string.cuisine_etape, if (etape == null) 0 else index + 1, preparation.etapes.size),
                Modifier.weight(1f), style = TableTheme.typo.action, textAlign = TextAlign.Center)
            Row(Modifier.background(couleurs.teinteAction, TableTheme.formes.puce)
                .padding(horizontal = espaces.m, vertical = espaces.s),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(espaces.xs)) {
                Pictogramme(Picto.Soleil, Modifier.size(16.dp).clearAndSetSemantics {}, couleurs.action)
                Text(stringResource(R.string.cuisine_ecran_allume), style = TableTheme.typo.badge, color = couleurs.action)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            preparation.etapes.forEachIndexed { numero, _ ->
                Box(Modifier.weight(1f).height(4.dp).background(if (numero <= index) couleurs.action else couleurs.filet, TableTheme.formes.badge))
            }
        }
        BoxWithConstraints(Modifier.weight(1f)) {
            val compact = maxHeight < 300.dp
            Column(Modifier.verticalScroll(defilement).heightIn(min = maxHeight),
                verticalArrangement = Arrangement.spacedBy(espaces.l)) {
                if (etape == null) Text(stringResource(R.string.cuisine_sans_etapes), Modifier.padding(top = espaces.xl),
                    style = TableTheme.typo.corps)
                else {
                    Text((index + 1).toString(), Modifier.padding(top = if (compact) espaces.s else espaces.xl),
                        fontSize = if (compact) 48.sp else 72.sp, lineHeight = if (compact) 54.sp else 80.sp,
                        color = couleurs.action, style = TableTheme.typo.titre)
                    Text(etape.texte, Modifier.semantics { heading() },
                        style = TableTheme.typo.corps.copy(fontSize = 24.sp, lineHeight = 34.sp), color = couleurs.texte)
                }
                val ingredientsEtape = preparation.ingredientsEtape(index)
                if (ingredientsEtape.isNotEmpty()) FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(espaces.s),
                    verticalArrangement = Arrangement.spacedBy(espaces.s),
                ) {
                    ingredientsEtape.forEach { ingredient ->
                        Row(Modifier.background(couleurs.teinteAction, TableTheme.formes.puce)
                            .padding(horizontal = espaces.m, vertical = espaces.s),
                            horizontalArrangement = Arrangement.spacedBy(espaces.xs)) {
                            Text("• ${ingredient.nom}", style = TableTheme.typo.badge, color = couleurs.texte)
                            Text(texteQuantite(ingredient.quantite), style = TableTheme.typo.badge, color = couleurs.action)
                        }
                    }
                }
                etape?.durees?.forEachIndexed { numero, duree ->
                    if (!duree.nuit && duree.secondes.last > 0) BoutonSecondaire(
                        stringResource(R.string.cuisine_minuteur_demarrer, etape.texte.substring(duree.debut, duree.fin)),
                        { onDemarrer(numero) })
                }
                if (preparation.contientAlcool) MentionSanitaire()
            }
        }
        if (minuteur != null) {
            BlocMinuteur(preparation.nom, minuteur, onPause, onArreter)
            Spacer(Modifier.height(espaces.s))
        }
        Row(Modifier.fillMaxWidth().padding(top = espaces.l), horizontalArrangement = Arrangement.spacedBy(espaces.m)) {
            BoutonIcone(Picto.Retour, stringResource(R.string.cuisine_precedent), onPrecedent, actif = index > 0)
            BoutonPrincipal(stringResource(if (etape == null || index == preparation.etapes.lastIndex)
                R.string.cuisine_terminer else R.string.cuisine_suivant), onSuivant, Modifier.weight(1f),
                fleche = etape != null && index < preparation.etapes.lastIndex)
        }
    }
}

@Composable
private fun BlocMinuteur(nom: String, etat: EtatMinuteur, onPause: () -> Unit, onArreter: () -> Unit) {
    val couleurs = TableTheme.couleurs
    Column(Modifier.fillMaxWidth().background(couleurs.texte, TableTheme.formes.carte)
        .padding(TableTheme.espacements.l)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TableTheme.espacements.m)) {
            CircularProgressIndicator(progress = { 1f - etat.restantes.toFloat() / etat.total.coerceAtLeast(1) },
                modifier = Modifier.size(48.dp), color = MaterialTheme.colorScheme.inversePrimary, trackColor = couleurs.fond.copy(alpha = .2f))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.cuisine_minuteur_origine, nom, etat.etape + 1),
                    style = TableTheme.typo.secondaire, color = couleurs.fond)
                Text(tempsMinuteur(etat.restantes), style = TableTheme.typo.chiffre, fontSize = 32.sp,
                    lineHeight = 38.sp, color = couleurs.fond)
                if (etat.restantes == 0) Text(stringResource(R.string.cuisine_termine),
                    style = TableTheme.typo.action, color = couleurs.fond)
            }
            val description = stringResource(if (etat.enCours) R.string.cuisine_pause else R.string.cuisine_reprendre)
            TextButton(onPause, enabled = etat.restantes > 0, modifier = Modifier.size(48.dp)
                .background(couleurs.fond.copy(alpha = .15f), TableTheme.formes.puce)
                .semantics { contentDescription = description }) {
                Pictogramme(if (etat.enCours) Picto.Pause else Picto.Lecture, couleur = couleurs.fond)
            }
        }
        TextButton(onArreter, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) {
            Text(stringResource(R.string.cuisine_arreter), color = couleurs.fond, style = TableTheme.typo.action)
        }
    }
}

internal fun tempsMinuteur(secondes: Int): String =
    if (secondes >= 3600) String.format(Locale.ROOT, "%02d:%02d:%02d", secondes / 3600, secondes / 60 % 60, secondes % 60)
    else String.format(Locale.ROOT, "%02d:%02d", secondes / 60, secondes % 60)

@Composable
private fun EtatCuisine(texte: String, onRetour: () -> Unit) {
    Column(Modifier.padding(TableTheme.espacements.marge), verticalArrangement = Arrangement.spacedBy(TableTheme.espacements.l)) {
        Text(texte, style = TableTheme.typo.corps)
        BoutonSecondaire(stringResource(R.string.retour), onRetour)
    }
}

@Composable
private fun ConfirmationCuisine(titre: Int, message: Int, confirmer: Int, onAnnuler: () -> Unit, onConfirmer: () -> Unit) {
    AlertDialog(onDismissRequest = onAnnuler, title = { Text(stringResource(titre)) },
        text = { Text(stringResource(message)) },
        confirmButton = { TextButton(onConfirmer) { Text(stringResource(confirmer)) } },
        dismissButton = { TextButton(onAnnuler) { Text(stringResource(R.string.cuisine_annuler)) } })
}

@androidx.compose.ui.tooling.preview.Preview(name = "Paysage · grande police", widthDp = 740, heightDp = 360, fontScale = 1.5f)
@Composable
private fun ApercuCuisinePaysage() = ApercuCuisine()

@ThemePreviews
@Composable
private fun ApercuCuisine() = TableTheme {
    CuisineEcran(Preparation("Farfalle", emptyList(), listOf(EtapePreparation("Boil for 10 minutes."),
        EtapePreparation("Toss everything together."))), 1, EtatMinuteur(0, 600, 402, true), {}, {}, {}, {}, {})
}
