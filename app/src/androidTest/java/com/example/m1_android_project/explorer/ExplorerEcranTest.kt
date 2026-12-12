package com.example.m1_android_project.explorer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.m1_android_project.core.designsystem.theme.TableTheme
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.state.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ExplorerEcranTest {
    @get:Rule val compose = createComposeRule()
    private val recette = Recette("mealdb:1", "Shakshuka", emptyList(), emptyList())

    @Test fun rechercheRetraitDuFiltreEtOuvertureEnClair() {
        var texte = ""
        var ouvert = ""
        var retire: Regime? = null
        compose.setContent {
            TableTheme {
                ExplorerEcran(EtatExplorer(regimes = setOf(Regime.SansGluten), resultats = UiState.Contenu(
                    listOf(PlatExplorer(recette, Compatibilite.Compatible, emptySet())))),
                    { texte = it }, { ouvert = it }, {}, {}, {}, {}, { retire = it }, {}, {})
            }
        }
        compose.onNode(hasSetTextAction()).performTextInput("chicken")
        assertEquals("chicken", texte)
        compose.onNodeWithText("Sans gluten").performClick()
        assertEquals(Regime.SansGluten, retire)
        compose.onNodeWithText("Shakshuka").performClick()
        assertEquals(recette.id, ouvert)
    }

    @Test fun platEmblematiqueAfficheBadgeEtPaysDansUneCarteEtroite() {
        val ukraine = com.example.m1_android_project.core.data.PaysCarte(
            "Europe", "UA", "Ukraine", "Ukraine", "Ukrainian", "mealdb:1", "Shakshuka")
        compose.setContent {
            TableTheme(sombre = true) {
                Box(Modifier.width(180.dp)) {
                    ExplorerEcran(
                        etat = EtatExplorer(resultats = UiState.Contenu(
                            listOf(PlatExplorer(recette, Compatibilite.Compatible, emptySet())))),
                        onRecherche = {}, onOuvrirFiche = {}, onVoirPlus = {}, onReessayer = {},
                        onCategorie = {}, onPays = {}, onRegime = {}, onMateriel = {}, onOptions = {},
                        paysEmblematiques = listOf(ukraine),
                    )
                }
            }
        }
        compose.onNodeWithText("Emblématique").assertExists()
        compose.onNodeWithText("Ukraine").assertExists()
        compose.onNodeWithText("Shakshuka").assertExists()
    }

    @Test fun horsLigneAvecReessaiEnSombre() {
        var essais = 0
        afficher(EtatExplorer(resultats = UiState.Erreur(AppError.HorsLigne)), true) { essais++ }
        compose.onNodeWithText("La recherche a besoin du réseau.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Pas de réseau, pas de service.").assertDoesNotExist()
        compose.onNodeWithText("Réessayer").performScrollTo().performClick()
        assertEquals(1, essais)
        compose.onNodeWithText("Aucun plat", substring = true).assertDoesNotExist()
    }

    @Test fun rechercheDeCocktailsHorsLigneAfficheLeMessageDeRecherche() {
        var essais = 0
        compose.setContent {
            TableTheme {
                ExplorerEcran(
                    etat = EtatExplorer(resultats = UiState.Contenu(emptyList())),
                    onRecherche = {}, onOuvrirFiche = {}, onVoirPlus = {}, onReessayer = {},
                    onCategorie = {}, onPays = {}, onRegime = {}, onMateriel = {}, onOptions = {},
                    etatCocktails = EtatCocktailsExplorer(resultat = UiState.Erreur(AppError.HorsLigne)),
                    onReessayerCocktails = { essais++ },
                )
            }
        }
        compose.onNodeWithText("Cocktails").performClick()
        compose.onNodeWithText("La recherche a besoin du réseau.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Réessayer").performScrollTo().performClick()
        assertEquals(1, essais)
    }

    @Test fun uneAutreErreurDeRechercheGardeLArdoiseCommune() {
        afficher(EtatExplorer(resultats = UiState.Erreur(AppError.Serveur)), false)
        compose.onNodeWithText("La recherche a besoin du réseau.").assertDoesNotExist()
        compose.onNodeWithText("Réessayer").performScrollTo().assertIsDisplayed()
    }

    @Test fun ongletsBoissonsAffichentLesResultatsEtOuvrentLesFiches() {
        var cocktailOuvert = ""
        var vinOuvert = ""
        var alcoolIncluApresClic: Boolean? = null
        compose.setContent {
            TableTheme {
                ExplorerEcran(
                    etat = EtatExplorer(resultats = UiState.Contenu(emptyList())),
                    onRecherche = {}, onOuvrirFiche = {}, onVoirPlus = {}, onReessayer = {},
                    onCategorie = {}, onPays = {}, onRegime = {}, onMateriel = {}, onOptions = {},
                    etatCocktails = EtatCocktailsExplorer(
                        peutVoirAlcool = true,
                        types = TypeCocktailExplorer.entries.toSet(),
                        resultat = UiState.Contenu(listOf(CocktailCarteExplorer(Apercu("cocktaildb:11007", "Mojito"), true))),
                    ),
                    onTypeCocktail = { _, actif -> alcoolIncluApresClic = actif },
                    onOuvrirCocktail = { cocktailOuvert = it },
                    etatVins = EtatVinsExplorer(
                        peutVoirAlcool = true,
                        resultat = UiState.Contenu(listOf(Vin("vin:merlot", "Merlot", "Merlot", CouleurVin.Rouge,
                            "Souple", emptyList(), temperatureServiceCelsius = 16))),
                    ),
                    onOuvrirVin = { vinOuvert = it },
                )
            }
        }
        compose.onNodeWithText("Cocktails").performClick()
        compose.onAllNodesWithText("Avec alcool").assertCountEquals(2)
        compose.onAllNodesWithText("Avec alcool").onFirst().performClick()
        assertEquals(false, alcoolIncluApresClic)
        compose.onNodeWithText("Sans alcool").assertDoesNotExist()
        compose.onNodeWithText("Mojito").performClick()
        assertEquals("cocktaildb:11007", cocktailOuvert)
        compose.onNodeWithText("Vins").performClick()
        compose.onNodeWithText("Rouge").assertIsDisplayed()
        compose.onNodeWithText("Merlot").performClick()
        assertEquals("vin:merlot", vinOuvert)
    }

    @Test fun cocktailsEtVinsRestentLisiblesEnSombrePourUnMajeur() {
        compose.setContent {
            TableTheme(sombre = true) {
                ExplorerEcran(
                    etat = EtatExplorer(resultats = UiState.Contenu(emptyList())),
                    onRecherche = {}, onOuvrirFiche = {}, onVoirPlus = {}, onReessayer = {},
                    onCategorie = {}, onPays = {}, onRegime = {}, onMateriel = {}, onOptions = {},
                    etatCocktails = EtatCocktailsExplorer(
                        peutVoirAlcool = true,
                        types = TypeCocktailExplorer.entries.toSet(),
                        resultat = UiState.Contenu(listOf(CocktailCarteExplorer(Apercu("cocktaildb:11007", "Mojito"), true))),
                    ),
                    etatVins = EtatVinsExplorer(
                        peutVoirAlcool = true,
                        resultat = UiState.Contenu(listOf(Vin("vin:merlot", "Merlot", "Merlot", CouleurVin.Rouge,
                            "Souple", emptyList(), temperatureServiceCelsius = 16))),
                    ),
                )
            }
        }
        compose.onNodeWithText("Cocktails").performClick()
        compose.onNodeWithText("Mojito").assertIsDisplayed()
        compose.onNodeWithText("Vins").performClick()
        compose.onNodeWithText("Rouge").assertIsDisplayed()
        compose.onNodeWithText("Merlot").assertIsDisplayed()
    }

    @Test fun profilRestreintMasqueLesVinsEtLeFiltreAlcool() {
        compose.setContent {
            TableTheme(sombre = true) {
                ExplorerEcran(
                    etat = EtatExplorer(resultats = UiState.Contenu(emptyList())),
                    onRecherche = {}, onOuvrirFiche = {}, onVoirPlus = {}, onReessayer = {},
                    onCategorie = {}, onPays = {}, onRegime = {}, onMateriel = {}, onOptions = {},
                    etatCocktails = EtatCocktailsExplorer(
                        resultat = UiState.Contenu(listOf(CocktailCarteExplorer(Apercu("cocktaildb:178332", "Virgin Mojito"), false))),
                    ),
                )
            }
        }
        compose.onNodeWithText("Cocktails").performClick()
        compose.onNodeWithText("Virgin Mojito").assertIsDisplayed()
        compose.onNodeWithText("Avec alcool").assertDoesNotExist()
        compose.onNodeWithText("Vins").assertDoesNotExist()
    }

    @Test fun laCarteDuMondeAfficheLesPaysEtOuvreLeFiltre() {
        var selection: String? = null
        val pays = listOf(com.example.m1_android_project.core.data.PaysCarte(
            "Europe", "IT", "Italie", "Italy", "Italian", "mealdb:52844", "Lasagne"))
        compose.setContent {
            TableTheme(sombre = true) {
                CarteMondeEcran(EtatCarteMonde.Contenu(pays), {}, { selection = it.origine }, {})
            }
        }
        compose.onNodeWithText("Europe").assertIsDisplayed()
        compose.onNodeWithText("Italie").performClick()
        assertEquals("Italian", selection)
    }

    @Test fun laCarteDuMondeResteLisibleEnThemeClair() {
        val pays = listOf(com.example.m1_android_project.core.data.PaysCarte(
            "Europe", "FR", "France", "France", "French", "mealdb:52904", "Beef Bourguignon"))
        compose.setContent {
            TableTheme(sombre = false) {
                CarteMondeEcran(EtatCarteMonde.Contenu(pays), {}, {}, {})
            }
        }
        compose.onNodeWithText("Carte du monde").assertIsDisplayed()
        compose.onNodeWithText("France").assertIsDisplayed()
        compose.onNodeWithText("Beef Bourguignon").assertDoesNotExist()
    }

    @Test fun lesFiltresNeDupliquentPlusLaCarteDuMonde() {
        compose.setContent {
            TableTheme {
                FiltresExplorer(EtatExplorer(), {}, {}, {}, {}, {})
            }
        }
        compose.onNodeWithText("Pays").assertDoesNotExist()
        compose.onNodeWithText("Régime").performScrollTo().performClick()
        compose.onNodeWithText("Sans gluten").assertExists()
    }

    @Test fun lesFiltresActifsRestentVisiblesEtLeVideNePrometPasVoirPlus() {
        compose.setContent {
            TableTheme {
                Box(Modifier.width(390.dp)) {
                    ExplorerEcran(EtatExplorer(
                        materiel = setOf(Equipement.Plaques, Equipement.Four, Equipement.MicroOndes, Equipement.Mixeur),
                        resultats = UiState.Contenu(emptyList())),
                        {}, {}, {}, {}, {}, {}, {}, {}, {})
                }
            }
        }
        compose.onNodeWithText("Mixeur").assertIsDisplayed()
        compose.onNodeWithText("Aucun plat trouvé. Essayez un autre terme ou retirez un filtre.").assertIsDisplayed()
        compose.onNodeWithText("Voir plus").assertDoesNotExist()
    }

    private fun afficher(etat: EtatExplorer, sombre: Boolean, reessayer: () -> Unit = {}) {
        compose.setContent {
            TableTheme(sombre = sombre) { ExplorerEcran(etat, {}, {}, {}, reessayer, {}, {}, {}, {}, {}) }
        }
    }
}
