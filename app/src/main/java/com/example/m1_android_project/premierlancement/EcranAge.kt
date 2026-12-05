package com.example.m1_android_project.premierlancement

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.BoutonPrincipal
import com.example.m1_android_project.core.designsystem.composant.BoutonSecondaire
import com.example.m1_android_project.core.designsystem.composant.MentionSanitaire
import com.example.m1_android_project.core.designsystem.composant.Rubrique
import com.example.m1_android_project.core.designsystem.composant.TitreAccentue
import com.example.m1_android_project.core.designsystem.theme.TableTheme

/** Écran 7 ->les deux terrasses, avec ou sans alcool, et la réponse en deux boutons */
@Composable
internal fun EcranAge(onReponse: (majeur: Boolean) -> Unit, modifier: Modifier = Modifier) {
    val espacements = TableTheme.espacements

    Column(modifier.fillMaxSize().padding(horizontal = espacements.marge)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = espacements.xl),
        ) {
            Rubrique(stringResource(R.string.age_rubrique))
            Row(
                modifier = Modifier.padding(top = espacements.xl),
                horizontalArrangement = Arrangement.spacedBy(espacements.s),
            ) {
                Image(painterResource(R.drawable.illustration_boissons_vins_et_cocktails), null, Modifier.size(TailleIllustration))
                Image(painterResource(R.drawable.illustration_boissons_sans_alcool), null, Modifier.size(TailleIllustration))
            }
            TitreAccentue(
                texte = stringResource(R.string.age_titre),
                accent = stringResource(R.string.age_titre_accent),
                modifier = Modifier.padding(top = espacements.xl),
            )
            Text(
                text = stringResource(R.string.age_texte),
                modifier = Modifier.padding(top = espacements.m),
                style = TableTheme.typo.corps,
                color = TableTheme.couleurs.texteSecondaire,
            )
        }
        Column(
            modifier = Modifier.padding(vertical = espacements.l),
            verticalArrangement = Arrangement.spacedBy(espacements.s),
        ) {
            BoutonPrincipal(stringResource(R.string.age_oui), onClick = { onReponse(true) }, Modifier.fillMaxWidth(), fleche = true)
            BoutonSecondaire(stringResource(R.string.age_non), onClick = { onReponse(false) }, Modifier.fillMaxWidth())
            MentionSanitaire(Modifier.padding(top = espacements.s))
        }
    }
}

private val TailleIllustration = 88.dp
