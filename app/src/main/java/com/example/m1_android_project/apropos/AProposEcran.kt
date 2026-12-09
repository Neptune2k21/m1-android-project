package com.example.m1_android_project.apropos

import android.content.ActivityNotFoundException
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.core.text.HtmlCompat
import com.example.m1_android_project.BuildConfig
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.BoutonRetour
import com.example.m1_android_project.core.designsystem.composant.MentionSanitaire
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.network.Sources
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AProposRoute(onRetour: () -> Unit) {
    val contexte = LocalContext.current
    val donnees by produceState<Pair<List<Notice>, String>?>(null, contexte) {
        value = withContext(Dispatchers.IO) {
            contexte.resources.openRawResource(R.raw.aboutlibraries).bufferedReader().use {
                lireNotices(it.readText())
            } to listOf("onest.txt", "schibsted.txt").joinToString("\n\n") { fichier ->
                contexte.assets.open("licences/$fichier").bufferedReader().use { it.readText() }
            }
        }
    }
    val uri = LocalUriHandler.current
    var erreurLien by remember { mutableStateOf(false) }
    AProposEcran(BuildConfig.VERSION_NAME, donnees?.first.orEmpty(), donnees?.second.orEmpty(),
        charge = donnees != null, erreurLien = erreurLien, onRetour = onRetour, onLien = {
            try { uri.openUri(it); erreurLien = false }
            catch (_: ActivityNotFoundException) { erreurLien = true }
            catch (_: IllegalArgumentException) { erreurLien = true }
        })
}

@Composable
internal fun AProposEcran(
    version: String,
    notices: List<Notice>,
    polices: String,
    charge: Boolean,
    erreurLien: Boolean = false,
    onRetour: () -> Unit,
    onLien: (String) -> Unit,
) {
    val espaces = TableTheme.espacements
    var notice by remember { mutableStateOf<Notice?>(null) }
    var textePolice by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(espaces.marge), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(espaces.m)) {
            BoutonRetour(onRetour)
            Text(stringResource(R.string.reglages_apropos), style = TableTheme.typo.titre)
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(espaces.marge),
            verticalArrangement = Arrangement.spacedBy(espaces.m)) {
            item {
                Text(stringResource(R.string.apropos_app), style = TableTheme.typo.section)
                Text(stringResource(R.string.apropos_version, version), style = TableTheme.typo.corps)
            }
            item { Section(stringResource(R.string.apropos_sources)) }
            item { Lien("TheMealDB", Sources.SITE_MEALDB, onLien) }
            item { Lien("TheCocktailDB", Sources.SITE_COCKTAILDB, onLien) }
            item { Lien("Rest Countries · drapeaux", Sources.SITE_DRAPEAUX, onLien) }
            item { Text(stringResource(R.string.apropos_donnees_locales), style = TableTheme.typo.corps) }
            item { Section(stringResource(R.string.apropos_mentions)) }
            item { Text(stringResource(R.string.apropos_allergenes), style = TableTheme.typo.corps) }
            item { MentionSanitaire() }
            item { Section(stringResource(R.string.apropos_credits)) }
            item { TextButton(onClick = { textePolice = true }) { Text("Onest · Schibsted Grotesk · SIL OFL 1.1") } }
            item { Lien("Vin rouge · MagdaBarascu · CC0 1.0", Sources.PHOTO_ROUGE, onLien) }
            item { Lien("Vin blanc · ongchinonn · CC0 1.0", Sources.PHOTO_BLANC, onLien) }
            item { Lien("Vin rosé · MagdaBarascu · CC0 1.0", Sources.PHOTO_ROSE, onLien) }
            item { Lien("Champagne · Berndt Fernow · domaine public", Sources.PHOTO_CHAMPAGNE, onLien) }
            item { Text(stringResource(R.string.apropos_photos), style = TableTheme.typo.secondaire) }
            item { Section(stringResource(R.string.apropos_licences)) }
            if (!charge) item { Text(stringResource(R.string.apropos_chargement)) }
            items(notices, key = Notice::id) { entree ->
                TextButton(onClick = { notice = entree }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth()) {
                        Text(entree.nom, style = TableTheme.typo.libelle)
                        Text(listOf(entree.version, entree.auteurs).filter(String::isNotBlank).joinToString(" · "),
                            style = TableTheme.typo.secondaire)
                    }
                }
            }
            if (erreurLien) item { Text(stringResource(R.string.apropos_lien_erreur)) }
        }
    }
    notice?.let { entree ->
        TexteNotice(entree.nom,
            entree.licences.joinToString("\n\n") {
                it.nom + "\n\n" + HtmlCompat.fromHtml(it.texte, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
            }.ifBlank { stringResource(R.string.apropos_licence_absente) },
            onFermer = { notice = null })
    }
    if (textePolice) TexteNotice("Onest · Schibsted Grotesk", polices, onFermer = { textePolice = false })
}

@Composable
private fun Section(titre: String) {
    HorizontalDivider()
    Text(titre, Modifier.padding(top = TableTheme.espacements.m), style = TableTheme.typo.section)
}

@Composable
private fun Lien(nom: String, url: String, onLien: (String) -> Unit) {
    TextButton(onClick = { onLien(url) }) { Text(nom) }
}

@Composable
private fun TexteNotice(titre: String, texte: String, onFermer: () -> Unit) {
    AlertDialog(onDismissRequest = onFermer, title = { Text(titre) },
        text = { SelectionContainer { Text(texte, Modifier.verticalScroll(rememberScrollState())) } },
        confirmButton = { TextButton(onClick = onFermer) { Text(stringResource(R.string.cuisine_fermer_liste)) } })
}
