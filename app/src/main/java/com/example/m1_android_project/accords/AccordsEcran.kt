package com.example.m1_android_project.accords

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.Text
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.BoutonPrincipal
import com.example.m1_android_project.core.designsystem.theme.TableTheme

/** Point d'entrée temporaire avant la table dressée. La fiche applique le profil. */
@Composable
fun AccordsEcran(modifier: Modifier = Modifier, onOuvrirCocktail: (String) -> Unit = {},
    onOuvrirVin: (String) -> Unit = {}) {
    Column(
        modifier.fillMaxSize().padding(TableTheme.espacements.marge),
        verticalArrangement = Arrangement.spacedBy(TableTheme.espacements.xl),
    ) {
        Text(stringResource(R.string.onglet_accords),
            style = TableTheme.typo.titre, color = TableTheme.couleurs.texte)
        BoutonPrincipal(stringResource(R.string.cocktail_exemple),
            onClick = { onOuvrirCocktail("cocktaildb:11007") })
        BoutonPrincipal(stringResource(R.string.vin_exemple),
            onClick = { onOuvrirVin("vin:merlot") })
    }
}
