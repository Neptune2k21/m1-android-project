package com.example.m1_android_project.carte

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.Majorite
import com.example.m1_android_project.reglages.PreferencesAppViewModel

@Composable
internal fun MenuProfil(onReglages: () -> Unit, onAPropos: () -> Unit, viewModel: PreferencesAppViewModel = hiltViewModel()) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    var ouvert by remember { mutableStateOf(false) }
    val description = stringResource(R.string.reglages_profil)
    val statut = when (preferences.profil.majorite) {
        Majorite.Majeur -> R.string.reglages_majeur
        Majorite.Mineur -> R.string.reglages_mineur
        Majorite.NonRenseignee -> R.string.reglages_age_inconnu
    }
    Box {
        IconButton(onClick = { ouvert = true }, modifier = Modifier.semantics { contentDescription = description }) {
            AvatarProfil(Modifier.size(32.dp))
        }
        DropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AvatarProfil(Modifier.size(48.dp))
                Column {
                    Text(stringResource(R.string.reglages_utilisateur), style = TableTheme.typo.libelle)
                    Text(stringResource(statut), style = TableTheme.typo.secondaire, color = TableTheme.couleurs.texteSecondaire)
                }
            }
            HorizontalDivider()
            DropdownMenuItem(text = { Text(stringResource(R.string.reglages_titre)) },
                onClick = { ouvert = false; onReglages() })
            DropdownMenuItem(text = { Text(stringResource(R.string.reglages_apropos)) }, onClick = { ouvert = false; onAPropos() })
        }
    }
}

@Composable
private fun AvatarProfil(modifier: Modifier) {
    val couleur = TableTheme.couleurs.action
    Canvas(modifier.background(TableTheme.couleurs.teinteAction, CircleShape)) {
        drawCircle(couleur, radius = size.width * .15f, center = Offset(size.width / 2, size.height * .34f))
        drawArc(couleur, 180f, 180f, useCenter = true,
            topLeft = Offset(size.width * .22f, size.height * .55f), size = Size(size.width * .56f, size.height * .43f))
    }
}
