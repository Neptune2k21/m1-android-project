package com.example.m1_android_project.core.designsystem.composant

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.m1_android_project.R
import com.example.m1_android_project.core.designsystem.icone.IconeFavoris
import com.example.m1_android_project.core.designsystem.icone.Picto
import com.example.m1_android_project.core.designsystem.icone.Pictogramme
import com.example.m1_android_project.core.designsystem.theme.Planche
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.designsystem.theme.ThemePreviews

/** Action principale pleine ->une seule par écran */
@Composable
fun BoutonPrincipal(
    texte: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compteur: Int? = null,
    fleche: Boolean = false,
    actif: Boolean = true,
) {
    val couleurs = TableTheme.couleurs
    val fin = compteur != null || fleche
    Bouton(
        onClick = onClick,
        modifier = modifier,
        actif = actif,
        fond = couleurs.action,
        contenu = couleurs.surAction,
        arrangement = if (fin) Arrangement.SpaceBetween else Arrangement.Center,
    ) { appui ->
        Text(texte, Modifier.weight(1f, fill = false), style = TableTheme.typo.action)
        when {
            compteur != null -> Compteur(compteur)
            // La flèche avance sous le doigt
            fleche -> Pictogramme(Picto.Fleche, Modifier.graphicsLayer { translationX = AvanceeFleche.toPx() * appui() })
        }
    }
}

/** Action secondaire en contour ->Cuisiner */
@Composable
fun BoutonSecondaire(
    texte: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    picto: Picto? = null,
    actif: Boolean = true,
) {
    Bouton(
        onClick = onClick,
        modifier = modifier,
        actif = actif,
        bord = TableTheme.couleurs.filetFort,
        arrangement = Arrangement.spacedBy(TableTheme.espacements.s, Alignment.CenterHorizontally),
    ) {
        if (picto != null) Pictogramme(picto)
        Text(texte, style = TableTheme.typo.action)
    }
}

/** Contour carré sans texte ->panier des accords */
@Composable
fun BoutonIcone(
    picto: Picto,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    actif: Boolean = true,
) {
    Bouton(
        onClick = onClick,
        modifier = modifier.size(Hauteur).semantics { contentDescription = description },
        actif = actif,
        bord = TableTheme.couleurs.filetFort,
        arrangement = Arrangement.Center,
        marge = PaddingValues(0.dp),
    ) {
        Pictogramme(picto)
    }
}

/** Action discrète sans fond ->Passer */
@Composable
fun BoutonTexte(
    texte: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    actif: Boolean = true,
) {
    Bouton(
        onClick = onClick,
        modifier = modifier,
        actif = actif,
        arrangement = Arrangement.Center,
        marge = PaddingValues(horizontal = TableTheme.espacements.m),
    ) {
        Text(texte, style = TableTheme.typo.action)
    }
}

/** Cœur de l'onglet Favoris ->tamponné d'agrume quand on l'ajoute */
@Composable
fun BoutonFavori(
    favori: Boolean,
    onFavoriChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    surPhoto: Boolean = false,
) {
    val interactions = remember { MutableInteractionSource() }
    val presse by interactions.collectIsPressedAsState()
    val echelle by animateFloatAsState(if (presse) 0.88f else 1f, label = "echelle")
    val nom = stringResource(R.string.favori)
    val etat = stringResource(if (favori) R.string.favori_oui else R.string.favori_non)

    Box(
        modifier = modifier
            .size(TableTheme.espacements.cibleTactile)
            .toggleable(
                value = favori,
                interactionSource = interactions,
                indication = null,
                role = Role.Checkbox,
                onValueChange = onFavoriChange,
            )
            .semantics {
                contentDescription = nom
                stateDescription = etat
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = echelle
                    scaleY = echelle
                }
                // Une tuile claire pour rester lisible sur la photo
                .then(
                    if (surPhoto) {
                        Modifier.size(TuileSurPhoto).background(TableTheme.couleurs.fond, TableTheme.formes.puce)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            IconeFavoris(favori)
        }
    }
}

/** Chevron posé sur une tuile claire pour rester lisible sur la photo d'une fiche */
@Composable
fun BoutonRetour(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactions = remember { MutableInteractionSource() }
    val presse by interactions.collectIsPressedAsState()
    val echelle by animateFloatAsState(if (presse) 0.88f else 1f, label = "echelle")
    val description = stringResource(R.string.retour)

    Box(
        modifier = modifier
            .size(TableTheme.espacements.cibleTactile)
            .clickable(interactionSource = interactions, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = echelle
                    scaleY = echelle
                }
                .size(TuileSurPhoto)
                .background(TableTheme.couleurs.fond, TableTheme.formes.puce),
            contentAlignment = Alignment.Center,
        ) {
            Pictogramme(Picto.Retour, couleur = TableTheme.couleurs.texte)
        }
    }
}

/** Nombre de personnes entre deux touches moins et plus */
@Composable
fun CompteurPortions(
    portions: Int,
    onPortionsChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 12,
) {
    Compteur(
        portions, onPortionsChange, stringResource(R.string.portions_unite),
        pluralStringResource(R.plurals.portions, portions, portions),
        stringResource(R.string.portions_moins), stringResource(R.string.portions_plus),
        modifier, min, max,
    )
}

/** Le même compteur pour les doses d'un cocktail, exprimées en verres */
@Composable
fun CompteurVerres(
    verres: Int,
    onVerresChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 12,
) {
    Compteur(
        verres, onVerresChange, stringResource(if (verres == 1) R.string.verres_unite_singulier else R.string.verres_unite_pluriel),
        pluralStringResource(R.plurals.verres, verres, verres),
        stringResource(R.string.cuisine_verres_moins), stringResource(R.string.cuisine_verres_plus),
        modifier, min, max,
    )
}

@Composable
private fun Compteur(
    valeur: Int,
    onChange: (Int) -> Unit,
    unite: String,
    annonce: String,
    moins: String,
    plus: String,
    modifier: Modifier,
    min: Int,
    max: Int,
) {
    val forme = TableTheme.formes.bouton

    Row(
        modifier = modifier
            .clip(forme)
            .border(TableTheme.espacements.filetFort, TableTheme.couleurs.filetFort, forme)
            .padding(horizontal = TableTheme.espacements.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Touche(Picto.Moins, moins, valeur > min) { onChange(valeur - 1) }
        Row(
            modifier = Modifier
                .padding(horizontal = TableTheme.espacements.s)
                .clearAndSetSemantics {
                    contentDescription = annonce
                    liveRegion = LiveRegionMode.Polite
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Defile(valeur)
            Text(" $unite", style = TableTheme.typo.action)
        }
        Touche(Picto.Plus, plus, valeur < max) { onChange(valeur + 1) }
    }
}

@Composable
private fun Bouton(
    onClick: () -> Unit,
    modifier: Modifier,
    actif: Boolean,
    arrangement: Arrangement.Horizontal,
    fond: Color = Color.Transparent,
    contenu: Color = TableTheme.couleurs.texte,
    bord: Color? = null,
    marge: PaddingValues = PaddingValues(horizontal = MargeBouton),
    interieur: @Composable RowScope.(appui: () -> Float) -> Unit,
) {
    val forme = TableTheme.formes.bouton
    val interactions = remember { MutableInteractionSource() }
    val presse by interactions.collectIsPressedAsState()
    val appui by animateFloatAsState(if (presse) 1f else 0f, label = "appui")

    CompositionLocalProvider(LocalContentColor provides contenu) {
        Row(
            modifier = modifier
                .graphicsLayer {
                    scaleX = 1f - 0.03f * appui
                    scaleY = 1f - 0.03f * appui
                    alpha = if (actif) 1f else OpaciteInactif
                }
                .clip(forme)
                .background(fond)
                .then(if (bord != null) Modifier.border(TableTheme.espacements.filetFort, bord, forme) else Modifier)
                .clickable(
                    interactionSource = interactions,
                    indication = null,
                    enabled = actif,
                    role = Role.Button,
                    onClick = onClick,
                )
                .heightIn(min = Hauteur)
                .padding(marge),
            horizontalArrangement = arrangement,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            interieur { appui }
        }
    }
}

/** Pastille du bouton principal ->ce que l'action va ajouter */
@Composable
private fun Compteur(valeur: Int) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = TailleCompteur, minHeight = TailleCompteur)
            .background(LocalContentColor.current.copy(alpha = 0.2f), TableTheme.formes.case)
            .padding(horizontal = TableTheme.espacements.xs),
        contentAlignment = Alignment.Center,
    ) {
        Defile(valeur)
    }
}

/** Chiffre qui monte quand il grandit et descend quand il diminue */
@Composable
private fun Defile(valeur: Int) {
    AnimatedContent(
        targetState = valeur,
        modifier = Modifier.clipToBounds(),
        transitionSpec = {
            val sens = if (targetState > initialState) 1 else -1
            (slideInVertically { it * sens } + fadeIn()) togetherWith
                (slideOutVertically { -it * sens } + fadeOut()) using SizeTransform(clip = false)
        },
        label = "defile",
    ) {
        Text("$it", style = TableTheme.typo.action.copy(fontFeatureSettings = "tnum"))
    }
}

@Composable
private fun Touche(picto: Picto, description: String, actif: Boolean, onClick: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val presse by interactions.collectIsPressedAsState()
    val echelle by animateFloatAsState(if (presse) 0.8f else 1f, label = "echelle")

    Box(
        modifier = Modifier
            .size(TableTheme.espacements.cibleTactile)
            .clickable(
                interactionSource = interactions,
                indication = null,
                enabled = actif,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Pictogramme(
            picto,
            Modifier.graphicsLayer {
                scaleX = echelle
                scaleY = echelle
                alpha = if (actif) 1f else OpaciteInactif
            },
        )
    }
}

private val Hauteur = 56.dp
private val MargeBouton = 20.dp
private val TailleCompteur = 28.dp
private val AvanceeFleche = 3.dp
private val TuileSurPhoto = 36.dp
private const val OpaciteInactif = 0.4f

@ThemePreviews
@Composable
private fun ApercuBoutons() = Planche {
    var portions by remember { mutableIntStateOf(4) }
    var articles by remember { mutableIntStateOf(8) }
    val espacements = TableTheme.espacements

    BoutonPrincipal("Oui, j'ai 18 ans ou plus", onClick = {}, Modifier.fillMaxWidth(), fleche = true)
    BoutonSecondaire("Non, continuer sans alcool", onClick = {}, Modifier.fillMaxWidth())
    Row(horizontalArrangement = Arrangement.spacedBy(espacements.s)) {
        BoutonSecondaire("Cuisiner", onClick = {}, Modifier.weight(0.8f), picto = Picto.Minuteur)
        BoutonPrincipal("Ajouter à la liste", onClick = { articles++ }, Modifier.weight(1.2f), compteur = articles)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(espacements.s), verticalAlignment = Alignment.CenterVertically) {
        BoutonTexte("Passer", onClick = {})
        BoutonPrincipal("Continuer", onClick = {}, Modifier.weight(1f), fleche = true)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(espacements.s), verticalAlignment = Alignment.CenterVertically) {
        BoutonIcone(Picto.Panier, "Ajouter aux courses", onClick = {})
        CompteurPortions(portions, onPortionsChange = { portions = it })
    }
    BoutonPrincipal("Continuer", onClick = {}, Modifier.fillMaxWidth(), actif = false)
    var favori by remember { mutableStateOf(true) }
    Row(horizontalArrangement = Arrangement.spacedBy(espacements.s), verticalAlignment = Alignment.CenterVertically) {
        BoutonFavori(favori, onFavoriChange = { favori = it })
        Box(Modifier.size(96.dp).background(TableTheme.couleurs.accent, TableTheme.formes.photo)) {
            BoutonFavori(favori, onFavoriChange = { favori = it }, Modifier.align(Alignment.TopEnd), surPhoto = true)
        }
    }
}
