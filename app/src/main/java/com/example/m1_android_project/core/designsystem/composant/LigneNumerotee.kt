package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.core.designsystem.theme.Planche
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews

/** Plat, verre ou dessert de la carte, avec son numéro de service */
@Composable
fun LigneNumerotee(
    libelle: String,
    valeur: String,
    modifier: Modifier = Modifier,
    numero: Int? = null,
    detail: String? = null,
    onClick: (() -> Unit)? = null,
) {
    LignePointillee(
        libelle = libelle,
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
        detail = detail,
        debut = numero?.let { { PastilleNumero(it) } },
        // Un nom long passe à la ligne sans écraser le libellé
        fin = {
            Text(
                valeur,
                modifier = Modifier.widthIn(max = LargeurValeur),
                color = TableTheme.couleurs.texte,
                style = TableTheme.typo.valeur,
                textAlign = TextAlign.End,
            )
        },
    )
}

/** Numéro de service, repris sur la table dressée */
@Composable
internal fun PastilleNumero(numero: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .sizeIn(minWidth = TaillePastille, minHeight = TaillePastille)
            .background(TableTheme.couleurs.action, TableTheme.formes.badge),
        contentAlignment = Alignment.Center,
    ) {
        Text("$numero", color = TableTheme.couleurs.surAction, style = TableTheme.typo.badge)
    }
}

private val TaillePastille = 24.dp
private val LargeurValeur = 180.dp

@ThemePreviews
@Composable
private fun ApercuLigneNumerotee() = Planche {
    Column {
        LigneNumerotee("Le verre", "Vermentino", numero = 2)
        LigneNumerotee("Le dessert", "Affogato", numero = 3)
        LigneNumerotee("Le dessert", "Sticky Toffee Pudding Ultimate", numero = 3)
        LigneNumerotee("Vermentino", "12,5 % vol.", numero = 4, detail = "Blanc sec, iodé, servi à 10 °C")
        LigneNumerotee("Italie", "Penne all'arrabbiata", onClick = {})
        LigneNumerotee("Huile d'olive vierge extra de Toscane, première pression", "3 c. à s.")
    }
}
