package com.example.m1_android_project.explorer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.data.PaysCarte
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.network.Sources

@Composable
fun CarteMondeRoute(
    onRetour: () -> Unit,
    onPays: (PaysCarte) -> Unit,
    viewModel: CarteMondeViewModel = hiltViewModel(),
) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    CarteMondeEcran(etat, onRetour, onPays, viewModel::charger)
}

@Composable
fun CarteMondeEcran(
    etat: EtatCarteMonde,
    onRetour: () -> Unit,
    onPays: (PaysCarte) -> Unit,
    onReessayer: () -> Unit,
) {
    val espaces = TableTheme.espacements
    Column(Modifier.fillMaxSize().padding(horizontal = espaces.marge)) {
        TextButton(onRetour) { Text(stringResource(R.string.retour)) }
        Text(stringResource(R.string.carte_monde_titre), Modifier.padding(vertical = espaces.m).semantics { heading() },
            style = TableTheme.typo.titre, color = TableTheme.couleurs.texte)
        when (etat) {
            EtatCarteMonde.Chargement -> CircularProgressIndicator()
            EtatCarteMonde.Erreur -> TextButton(onReessayer) { Text(stringResource(R.string.reessayer)) }
            is EtatCarteMonde.Contenu -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(espaces.s),
                contentPadding = PaddingValues(bottom = espaces.xl),
            ) {
                listOf("Europe", "Asie", "Afrique", "Amérique", "Océanie").forEach { region ->
                    val pays = etat.pays.filter { it.region == region }
                    if (pays.isNotEmpty()) {
                        item(key = region) {
                            Text(region, Modifier.padding(top = espaces.l).semantics { heading() },
                                style = TableTheme.typo.section, color = TableTheme.couleurs.action)
                        }
                        items(pays, key = PaysCarte::code) { entree ->
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                    .clickable { onPays(entree) }
                                    .padding(vertical = espaces.s),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(espaces.m),
                            ) {
                                AsyncImage(
                                    Sources.drapeau(entree.code),
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp),
                                    contentScale = ContentScale.Fit,
                                )
                                Text(entree.nom, Modifier.weight(1f), style = TableTheme.typo.action,
                                    color = TableTheme.couleurs.texte)
                                Text("›", style = TableTheme.typo.section, color = TableTheme.couleurs.action)
                            }
                            HorizontalDivider(color = TableTheme.couleurs.filet)
                        }
                    }
                }
            }
        }
    }
}
