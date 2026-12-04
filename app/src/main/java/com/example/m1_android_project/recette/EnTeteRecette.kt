package com.example.m1_android_project.recette

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.composant.Bandeau
import com.example.m1_android_project.core.designsystem.composant.langueDesTextes
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.Compatibilite
import com.example.m1_android_project.core.model.Equipement
import com.example.m1_android_project.core.model.Regime
import com.example.m1_android_project.core.model.Temps
import com.example.m1_android_project.core.ui.illustration
import com.example.m1_android_project.core.ui.libelle
import com.example.m1_android_project.core.ui.texteDuree

/** Préparation et repos côte à côte, chacun seulement s'il est écrit dans les étapes */
@Composable
internal fun TempsRecette(temps: Temps, modifier: Modifier = Modifier) {
    val cases = buildList {
        temps.preparationMinutes?.let { add(stringResource(R.string.fiche_temps_preparation) to texteDuree(it)) }
        when {
            temps.uneNuit -> add(stringResource(R.string.fiche_temps_repos) to stringResource(R.string.fiche_temps_nuit))
            temps.reposMinutes != null -> add(stringResource(R.string.fiche_temps_repos) to texteDuree(temps.reposMinutes))
        }
    }
    if (cases.isEmpty()) return
    val espacements = TableTheme.espacements
    val couleurs = TableTheme.couleurs

    Column(modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = espacements.filetFort, color = couleurs.filetFort)
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            cases.forEachIndexed { index, (titre, valeur) ->
                if (index > 0) VerticalDivider(thickness = espacements.filet, color = couleurs.filet)
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = if (index > 0) espacements.l else 0.dp, top = espacements.m, bottom = espacements.m)
                        .semantics(mergeDescendants = true) {},
                    verticalArrangement = Arrangement.spacedBy(espacements.xs),
                ) {
                    Intitule(titre)
                    Text(valeur, style = TableTheme.typo.valeur, color = couleurs.texte)
                }
            }
        }
        HorizontalDivider(thickness = espacements.filet, color = couleurs.filet)
    }
}

/** Les tuiles du premier lancement, estompées pour un appareil qu'on n'a pas */
@Composable
internal fun MaterielRecette(materiel: Set<Equipement>, manquant: Set<Equipement>, modifier: Modifier = Modifier) {
    if (materiel.isEmpty()) return
    val espacements = TableTheme.espacements
    val langue = langueDesTextes()

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(espacements.s)) {
        Intitule(stringResource(R.string.fiche_materiel), Modifier.semantics { heading() })
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(espacements.l),
            verticalArrangement = Arrangement.spacedBy(espacements.s),
        ) {
            materiel.sorted().forEach { Appareil(it, absent = it in manquant) }
        }
        if (manquant.isNotEmpty()) {
            val noms = manquant.sorted().map { stringResource(it.libelle()).lowercase(langue) }
            Text(
                stringResource(R.string.fiche_materiel_manquant, noms.joinToString()),
                style = TableTheme.typo.secondaire,
                color = TableTheme.couleurs.action,
            )
        }
    }
}

@Composable
private fun Appareil(equipement: Equipement, absent: Boolean) {
    Column(
        Modifier.alpha(if (absent) OpaciteAbsent else 1f).semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TableTheme.espacements.xs),
    ) {
        Image(painterResource(equipement.illustration()), contentDescription = null, modifier = Modifier.size(TailleTuile))
        Text(stringResource(equipement.libelle()), style = TableTheme.typo.secondaire, color = TableTheme.couleurs.texte)
    }
}

/** Ce que le régime du profil dit de la recette */
@Composable
internal fun EncartProfil(
    compatibilite: Compatibilite?,
    regimes: Set<Regime>,
    categorie: String?,
    modifier: Modifier = Modifier,
) {
    val couleurs = TableTheme.couleurs

    when (compatibilite) {
        null -> Unit
        Compatibilite.Compatible -> Bandeau(
            titre = stringResource(R.string.profil_convient),
            message = regimes.filter { it != Regime.DeTout }.sorted().map { stringResource(it.libelle()) }.joinToString(" · "),
            modifier = modifier,
            fond = couleurs.teinteAdapte,
            pastille = couleurs.adapte,
        )
        is Compatibilite.Adaptable -> Bandeau(
            titre = stringResource(R.string.profil_adapte),
            message = compatibilite.substitutions
                .map { stringResource(R.string.profil_substitution, it.ingredient, stringResource(it.remplacement.libelle())) }
                .joinToString("\n"),
            modifier = modifier,
            fond = couleurs.teinteAdapte,
            pastille = couleurs.adapte,
        )
        // La catégorie seule suffit parfois : un plat de bœuf pour un végétarien
        is Compatibilite.Signalee -> Bandeau(
            titre = stringResource(R.string.profil_signale),
            message = compatibilite.raisons.groupBy { it.regime }
                .map { (regime, raisons) ->
                    val causes = raisons.map { it.ingredient ?: stringResource(R.string.profil_raison_categorie, categorie.orEmpty()) }
                    stringResource(R.string.profil_raison, stringResource(regime.libelle()), causes.distinct().joinToString())
                }
                .joinToString("\n"),
            modifier = modifier,
        )
    }
}

// En capitales à l'écran mais lu normalement par TalkBack
@Composable
private fun Intitule(texte: String, modifier: Modifier = Modifier) {
    Text(
        texte.uppercase(langueDesTextes()),
        modifier = modifier.semantics { contentDescription = texte },
        style = TableTheme.typo.rubrique,
        color = TableTheme.couleurs.texteSecondaire,
    )
}

private const val OpaciteAbsent = 0.4f
private val TailleTuile = 56.dp
