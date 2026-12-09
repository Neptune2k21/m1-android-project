package com.example.m1_android_project.reglages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.BoutonRetour
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.preferences.*
import com.example.m1_android_project.core.model.normaliser
import com.example.m1_android_project.core.ui.EtapeRegime
import com.example.m1_android_project.core.ui.EtapeEvictions
import com.example.m1_android_project.core.ui.EtapeMateriel

@Composable
fun ReglagesRoute(onRetour: () -> Unit, onAPropos: () -> Unit = {}, viewModel: ReglagesViewModel = hiltViewModel()) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    ReglagesEcran(etat, onRetour, viewModel::choisirRegime, viewModel::basculerEviction,
        viewModel::basculerEquipement, viewModel::choisirAlcool, viewModel::choisirTheme,
        viewModel::choisirHaptique, viewModel::relire, onAPropos)
}

@Composable
internal fun ReglagesEcran(
    etat: EtatReglages,
    onRetour: () -> Unit,
    onRegime: (Regime) -> Unit,
    onEviction: (Regime) -> Unit,
    onEquipement: (Equipement) -> Unit,
    onAlcool: (Boolean) -> Unit,
    onTheme: (Theme) -> Unit,
    onHaptique: (Boolean) -> Unit,
    onReessayer: () -> Unit,
    onAPropos: () -> Unit = {},
) {
    val espace = TableTheme.espacements
    val haptique = LocalHapticFeedback.current
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(espace.marge), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(espace.m)) {
            BoutonRetour(onRetour)
            Text(stringResource(R.string.reglages_titre), style = TableTheme.typo.titre)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = espace.marge),
            verticalArrangement = Arrangement.spacedBy(espace.xl)) {
            if (etat.erreur) {
                Text(stringResource(R.string.reglages_erreur))
                TextButton(onClick = onReessayer) { Text(stringResource(R.string.reessayer)) }
            }
            val preferences = etat.preferences
            if (preferences == null) {
                Text(stringResource(R.string.reglages_chargement))
            } else {
                val profil = preferences.profil
                Column { EtapeRegime(profil.regimes.normaliser(), onRegime) }
                Column { EtapeEvictions(profil.regimes, onEviction) }
                Column { EtapeMateriel(profil.equipements, onEquipement) }
                Column {
                    Text(stringResource(R.string.etape_boissons), style = TableTheme.typo.section)
                    Interrupteur(stringResource(R.string.boissons_sans_alcool),
                        profil.majorite != Majorite.Majeur || profil.preferenceBoissons == PreferenceBoissons.SansAlcool,
                        { onAlcool(!it) }, actif = profil.majorite == Majorite.Majeur)
                    if (profil.majorite != Majorite.Majeur) Text(stringResource(R.string.boissons_texte_mineur),
                        style = TableTheme.typo.secondaire, color = TableTheme.couleurs.texteSecondaire)
                }
                Column(Modifier.selectableGroup()) {
                    Text(stringResource(R.string.reglages_theme), style = TableTheme.typo.section)
                    Theme.entries.forEach { theme ->
                        val libelle = when (theme) {
                            Theme.Systeme -> R.string.reglages_systeme
                            Theme.Clair -> R.string.reglages_jour
                            Theme.Sombre -> R.string.reglages_nuit
                        }
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(preferences.theme == theme,
                            role = Role.RadioButton, onClick = {
                                haptique.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTheme(theme)
                            }).padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = preferences.theme == theme, onClick = null)
                            Text(stringResource(libelle), Modifier.padding(start = espace.s), style = TableTheme.typo.corps)
                        }
                    }
                }
                Interrupteur(stringResource(R.string.reglages_haptique), preferences.haptiqueActive, onHaptique)
                TextButton(onClick = onAPropos) { Text(stringResource(R.string.reglages_apropos)) }
                Spacer(Modifier.height(espace.l))
            }
        }
    }
}

@Composable
private fun Interrupteur(texte: String, coche: Boolean, onChoix: (Boolean) -> Unit, actif: Boolean = true) {
    val haptique = LocalHapticFeedback.current
    Row(Modifier.fillMaxWidth().toggleable(coche, enabled = actif, role = Role.Switch, onValueChange = {
        haptique.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onChoix(it)
    })
        .padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(texte, Modifier.weight(1f), style = TableTheme.typo.corps)
        Switch(checked = coche, onCheckedChange = null, enabled = actif)
    }
}

@ThemePreviews
@Composable
private fun ApercuReglages() = TableTheme {
    ReglagesEcran(EtatReglages(PreferencesUtilisateur(Profil(majorite = Majorite.Majeur))),
        {}, {}, {}, {}, {}, {}, {}, {})
}
