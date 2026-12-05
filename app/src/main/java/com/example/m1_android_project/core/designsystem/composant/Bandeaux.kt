package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.theme.Planche
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Encart d'information au-dessus du contenu ->hors ligne, rafraîchissement raté */
@Composable
fun Bandeau(
    titre: String,
    message: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: () -> Unit = {},
    fond: Color = TableTheme.couleurs.teinteAccent,
    pastille: Color = TableTheme.couleurs.accent,
) {
    val couleurs = TableTheme.couleurs
    val espacements = TableTheme.espacements

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(fond, TableTheme.formes.carte)
            .heightIn(min = espacements.cibleTactile)
            .padding(start = espacements.m, end = if (action != null) espacements.xs else espacements.m),
        horizontalArrangement = Arrangement.spacedBy(espacements.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = espacements.s)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(espacements.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(TaillePastille).background(pastille, CircleShape))
                Text(titre, style = TableTheme.typo.libelle, color = couleurs.texte)
            }
            Text(
                message,
                modifier = Modifier.padding(start = TaillePastille + espacements.s),
                style = TableTheme.typo.secondaire,
                color = couleurs.texteSecondaire,
            )
        }
        if (action != null) {
            Text(
                text = action,
                modifier = Modifier
                    .heightIn(min = espacements.cibleTactile)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = espacements.s, vertical = espacements.m),
                style = TableTheme.typo.action,
                color = couleurs.action,
            )
        }
    }
}

/** En-tête de la carte ->la date et la météo entre un filet épais et un filet fin */
@Composable
fun BandeauDate(
    date: LocalDate,
    modifier: Modifier = Modifier,
    meteo: String? = null,
) {
    val langue = langueDesTextes()
    val jour = remember(date, langue) { date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", langue)) }
    Rubrique(stringResource(R.string.carte_du_jour, jour), modifier, droite = meteo)
}

/** Intitulé en capitales entre un filet épais et un filet fin */
@Composable
internal fun Rubrique(
    texte: String,
    modifier: Modifier = Modifier,
    droite: String? = null,
    fin: (@Composable () -> Unit)? = null,
) {
    val couleurs = TableTheme.couleurs
    val espacements = TableTheme.espacements
    val langue = langueDesTextes()

    Column(modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = espacements.filetFort, color = couleurs.filetFort)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = espacements.m),
            horizontalArrangement = Arrangement.spacedBy(espacements.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // En capitales à l'écran mais lu normalement par TalkBack
            Text(
                text = texte.uppercase(langue),
                modifier = Modifier.weight(1f).semantics {
                    contentDescription = texte
                    heading()
                },
                style = TableTheme.typo.rubrique,
                color = couleurs.texte,
            )
            if (droite != null) {
                Text(
                    text = droite.uppercase(langue),
                    modifier = Modifier.semantics { contentDescription = droite },
                    style = TableTheme.typo.rubrique,
                    color = couleurs.texte,
                )
            }
            fin?.invoke()
        }
        HorizontalDivider(thickness = espacements.filet, color = couleurs.filet)
    }
}

/** La langue des textes de l'app et non celle du téléphone */
@Composable
internal fun langueDesTextes(): Locale = Locale.forLanguageTag(stringResource(R.string.langue))

private val TaillePastille = 8.dp

@ThemePreviews
@Composable
private fun ApercuBandeaux() = Planche {
    BandeauDate(LocalDate.of(2026, 11, 5), meteo = "13° éclaircies")
    Bandeau("Hors ligne", "Vous voyez la dernière version enregistrée.", action = "Réessayer")
    Bandeau("Hors ligne", "Vous voyez la dernière version enregistrée.")
}
