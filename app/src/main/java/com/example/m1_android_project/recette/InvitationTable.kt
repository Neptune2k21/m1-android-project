package com.example.m1_android_project.recette

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.icone.IconeAccords
import com.example.m1_android_project.core.designsystem.icone.Picto
import com.example.m1_android_project.core.designsystem.icone.Pictogramme
import com.example.m1_android_project.core.designsystem.theme.Planche
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import kotlinx.coroutines.delay

/** Ouvre la table dressée du plat ; le verre et la fourchette trinquent à l'arrivée */
@Composable
internal fun InvitationTable(avecAlcool: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val couleurs = TableTheme.couleurs
    val espacements = TableTheme.espacements
    val apercu = LocalInspectionMode.current
    var trinque by remember { mutableStateOf(apercu) }
    LaunchedEffect(Unit) {
        delay(DelaiTrinque)
        trinque = true
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TableTheme.formes.tuile)
            .border(espacements.filet, couleurs.filetFort, TableTheme.formes.tuile)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .padding(espacements.l),
        horizontalArrangement = Arrangement.spacedBy(espacements.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(TailleIcone).background(couleurs.teinteAction, TableTheme.formes.badge), contentAlignment = Alignment.Center) {
            IconeAccords(trinque)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(espacements.xs)) {
            Text(stringResource(R.string.table_dresser), style = TableTheme.typo.action, color = couleurs.texte)
            Text(
                stringResource(if (avecAlcool) R.string.table_dresser_texte else R.string.table_dresser_texte_sans_alcool),
                style = TableTheme.typo.secondaire,
                color = couleurs.texteSecondaire,
            )
        }
        Pictogramme(Picto.Fleche, couleur = couleurs.action)
    }
}

private const val DelaiTrinque = 450L
private val TailleIcone = 44.dp

@ThemePreviews
@Composable
private fun ApercuInvitationTable() = Planche {
    InvitationTable(avecAlcool = true, onClick = {})
    InvitationTable(avecAlcool = false, onClick = {})
}
