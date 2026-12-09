package com.example.m1_android_project.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.MentionSanitaire
import com.example.m1_android_project.core.designsystem.composant.OptionIllustree
import com.example.m1_android_project.core.designsystem.composant.TitreAccentue
import com.example.m1_android_project.core.designsystem.composant.TuileChoix
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.PreferenceBoissons
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.ui.illustration
import com.example.m1_android_project.core.ui.libelle
import kotlinx.coroutines.delay

import com.example.m1_android_project.core.model.RegimesDeBase
import com.example.m1_android_project.core.model.Evictions
import com.example.m1_android_project.core.model.regimeDeBase
import com.example.m1_android_project.core.model.comprises

/** Page 1/2 ->un seul régime de base */
@Composable
internal fun EtapeRegime(regimes: Set<Regime>, onRegime: (Regime) -> Unit) {
    val base = regimes.regimeDeBase()
    Entete(R.string.regime_titre, R.string.regime_titre_accent, stringResource(R.string.regime_texte))
    Grille(RegimesDeBase, Modifier.padding(top = TableTheme.espacements.xl).selectableGroup()) { regime, modifier ->
        Tuile(regime.choix(), cochee = regime == base, onClick = { onRegime(regime) }, modifier, unique = true)
    }
    Note(stringResource(R.string.regime_note))
}

/** Page 2/2 ->ce que le régime exclut déjà se coche d'office, une tuile après l'autre */
@Composable
internal fun EtapeEvictions(regimes: Set<Regime>, onEviction: (Regime) -> Unit) {
    val comprises = regimes.comprises()
    val ordre = Evictions.filter { it in comprises }
    val exclu = regimes.regimeDeBase()?.exclu()
    val inspection = LocalInspectionMode.current
    // Les previews ne lancent pas les effets ->tout est déjà posé
    val tampons = remember { Animatable(if (inspection) ordre.size.toFloat() else 0f) }
    LaunchedEffect(ordre) {
        tampons.snapTo(if (inspection) ordre.size.toFloat() else 0f)
        delay(AttenteTampons)
        tampons.animateTo(ordre.size.toFloat(), tween(DureeTampon * ordre.size, easing = LinearEasing))
    }

    Entete(
        R.string.evictions_titre,
        R.string.evictions_titre_accent,
        stringResource(if (comprises.isEmpty()) R.string.evictions_texte else R.string.evictions_texte_compris),
    )
    Grille(Evictions, Modifier.padding(top = TableTheme.espacements.xl)) { regime, modifier ->
        val rang = ordre.indexOf(regime)
        val tamponnee by remember(rang) { derivedStateOf { rang >= 0 && tampons.value > rang } }
        Tuile(
            choix = regime.choix(),
            cochee = regime in regimes || tamponnee,
            onClick = { onEviction(regime) },
            modifier = modifier,
            precision = if (rang >= 0 && exclu != null) exclu else regime.choix().precision,
            actif = rang < 0,
        )
    }
    Note(stringResource(R.string.evictions_note))
}

@Composable
internal fun EtapeMateriel(equipements: Set<Equipement>, onEquipement: (Equipement) -> Unit) {
    Entete(R.string.materiel_titre, R.string.materiel_titre_accent, stringResource(R.string.materiel_texte))
    Grille(Equipement.entries, Modifier.padding(top = TableTheme.espacements.xl)) { equipement, modifier ->
        Tuile(equipement.choix(), cochee = equipement in equipements, onClick = { onEquipement(equipement) }, modifier)
    }
    Note(
        if (equipements.isEmpty()) {
            stringResource(R.string.materiel_note_aucun)
        } else {
            pluralStringResource(R.plurals.materiel_note, equipements.size, equipements.size)
        },
    )
}

/** Un mineur ne voit que le sans alcool */
@Composable
internal fun EtapeBoissons(boissons: PreferenceBoissons, mineur: Boolean, onBoissons: (PreferenceBoissons) -> Unit) {
    val espacements = TableTheme.espacements
    Entete(
        R.string.boissons_titre,
        R.string.boissons_titre_accent,
        stringResource(if (mineur) R.string.boissons_texte_mineur else R.string.boissons_texte),
    )
    Column(
        modifier = Modifier.padding(top = espacements.xl).selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(espacements.s),
    ) {
        if (!mineur) {
            OptionIllustree(
                illustration = painterResource(R.drawable.illustration_boissons_vins_et_cocktails),
                titre = stringResource(R.string.boissons_vins_et_cocktails),
                texte = stringResource(R.string.boissons_vins_et_cocktails_texte),
                choisie = boissons == PreferenceBoissons.VinsEtCocktails,
                onChoix = { onBoissons(PreferenceBoissons.VinsEtCocktails) },
            )
        }
        OptionIllustree(
            illustration = painterResource(R.drawable.illustration_boissons_sans_alcool),
            titre = stringResource(R.string.boissons_sans_alcool),
            texte = stringResource(R.string.boissons_sans_alcool_texte),
            choisie = mineur || boissons == PreferenceBoissons.SansAlcool,
            onChoix = { onBoissons(PreferenceBoissons.SansAlcool) },
        )
    }
    if (!mineur) MentionSanitaire(Modifier.padding(top = espacements.l))
}

@Composable
private fun Entete(@StringRes titre: Int, @StringRes accent: Int, texte: String) {
    TitreAccentue(stringResource(titre), stringResource(accent))
    Text(
        text = texte,
        modifier = Modifier.padding(top = TableTheme.espacements.s),
        style = TableTheme.typo.corps,
        color = TableTheme.couleurs.texteSecondaire,
    )
}

/** Deux tuiles par rangée de même hauteur ->elles arrivent l'une après l'autre en remontant un peu */
@Composable
private fun <T> Grille(elements: List<T>, modifier: Modifier = Modifier, tuile: @Composable (T, Modifier) -> Unit) {
    val espacements = TableTheme.espacements
    val inspection = LocalInspectionMode.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(espacements.s),
    ) {
        elements.chunked(2).forEachIndexed { ligne, paire ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(espacements.s)) {
                paire.forEachIndexed { colonne, element ->
                    key(element) {
                        val apparition = remember { Animatable(if (inspection) 1f else 0f) }
                        LaunchedEffect(Unit) {
                            delay(DecalageCascade * (ligne * 2 + colonne))
                            apparition.animateTo(1f, tween(320, easing = Decelere))
                        }
                        tuile(
                            element,
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    alpha = apparition.value
                                    translationY = (1f - apparition.value) * MonteeCascade.toPx()
                                },
                        )
                    }
                }
                if (paire.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Tuile(
    choix: Choix,
    cochee: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    @StringRes precision: Int = choix.precision,
    actif: Boolean = true,
    unique: Boolean = false,
) {
    val haptique = LocalHapticFeedback.current
    TuileChoix(
        illustration = painterResource(choix.illustration),
        titre = stringResource(choix.titre),
        precision = stringResource(precision),
        cochee = cochee,
        onCocheChange = { haptique.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() },
        modifier = modifier,
        actif = actif,
        unique = unique,
    )
}

@Composable
private fun Note(texte: String) {
    Text(
        text = texte,
        modifier = Modifier.padding(top = TableTheme.espacements.l),
        style = TableTheme.typo.secondaire,
        color = TableTheme.couleurs.texteSecondaire,
    )
}

private const val DecalageCascade = 40L
private const val AttenteTampons = 260L
private const val DureeTampon = 110
private val MonteeCascade = 12.dp
private val Decelere = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

private data class Choix(@DrawableRes val illustration: Int, @StringRes val titre: Int, @StringRes val precision: Int)

@StringRes
private fun Regime.exclu(): Int? = when (this) {
    Regime.Pescetarien -> R.string.regime_exclu_pescetarien
    Regime.Vegetarien -> R.string.regime_exclu_vegetarien
    Regime.Vegetalien -> R.string.regime_exclu_vegetalien
    else -> null
}

private fun Regime.choix() = when (this) {
    Regime.DeTout -> Choix(R.drawable.illustration_regime_de_tout, libelle(), R.string.regime_de_tout_precision)
    Regime.Vegetarien -> Choix(R.drawable.illustration_regime_vegetarien, libelle(), R.string.regime_vegetarien_precision)
    Regime.Vegetalien -> Choix(R.drawable.illustration_regime_vegetalien, libelle(), R.string.regime_vegetalien_precision)
    Regime.Pescetarien -> Choix(R.drawable.illustration_regime_pescetarien, libelle(), R.string.regime_pescetarien_precision)
    Regime.SansGluten -> Choix(R.drawable.illustration_regime_sans_gluten, libelle(), R.string.regime_sans_gluten_precision)
    Regime.SansLactose -> Choix(R.drawable.illustration_regime_sans_lactose, libelle(), R.string.regime_sans_lactose_precision)
    Regime.SansPorc -> Choix(R.drawable.illustration_regime_sans_porc, libelle(), R.string.regime_sans_porc_precision)
    Regime.SansOeufs -> Choix(R.drawable.illustration_regime_sans_oeufs, libelle(), R.string.regime_sans_oeufs_precision)
    Regime.SansPoisson -> Choix(R.drawable.illustration_regime_sans_poisson, libelle(), R.string.regime_sans_poisson_precision)
    Regime.SansFruitsDeMer -> Choix(R.drawable.illustration_regime_sans_fruits_de_mer, libelle(), R.string.regime_sans_fruits_de_mer_precision)
    Regime.SansFruitsACoque -> Choix(R.drawable.illustration_regime_sans_fruits_a_coque, libelle(), R.string.regime_sans_fruits_a_coque_precision)
    Regime.SansArachides -> Choix(R.drawable.illustration_regime_sans_arachides, libelle(), R.string.regime_sans_arachides_precision)
}

private fun Equipement.choix() = Choix(illustration(), libelle(), precision())

@StringRes
private fun Equipement.precision(): Int = when (this) {
    Equipement.Plaques -> R.string.materiel_plaques_precision
    Equipement.Four -> R.string.materiel_four_precision
    Equipement.MicroOndes -> R.string.materiel_micro_ondes_precision
    Equipement.AirFryer -> R.string.materiel_air_fryer_precision
    Equipement.Mixeur -> R.string.materiel_mixeur_precision
    Equipement.Grill -> R.string.materiel_grill_precision
}
