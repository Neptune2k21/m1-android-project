package com.example.m1_android_project.explorer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.*
import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class PlatExplorer(val recette: Recette, val compatibilite: Compatibilite, val materiel: Set<Equipement>)
data class EtatExplorer(
    val texte: String = "",
    val categorie: String? = null,
    val pays: String? = null,
    val paysCode: String? = null,
    val regimes: Set<Regime> = emptySet(),
    val materiel: Set<Equipement>? = null,
    val categories: List<Categorie> = emptyList(),
    val paysDisponibles: List<Pays> = emptyList(),
    val erreurOptions: AppError? = null,
    val resultats: UiState<List<PlatExplorer>> = UiState.Chargement,
    val suite: Boolean = false,
    val chargeSuite: Boolean = false,
)

@HiltViewModel
class ExplorerViewModel @Inject constructor(
    private val navigation: SavedStateHandle,
    private val depot: ExplorerRepository,
    profils: ProfilRepository,
    private val regles: ReglesRegimes,
) : ViewModel() {
    private val filtreInitialRegime = navigation.get<String>("regime")?.let { runCatching { Regime.valueOf(it) }.getOrNull() }
    private val idEmblematique = navigation.get<String>("emblematique")
    private val paysInitial = navigation.get<String>("pays")
    private val _etat = MutableStateFlow(
        EtatExplorer(
            texte = navigation["recherche"] ?: "",
            categorie = navigation["categorie"],
            pays = navigation["pays"],
            paysCode = navigation["paysCode"],
            regimes = setOfNotNull(filtreInitialRegime),
        ),
    )
    val etat = _etat.asStateFlow()
    private var profil = Profil()
    private var initial = true
    private var travail: Job? = null
    private var candidats = emptyList<Apercu>()
    private var position = 0
    private var erreurRecherche: AppError? = null
    private val fiches = mutableMapOf<String, Recette>()
    private var affiches = emptyList<PlatExplorer>()

    init {
        val options = viewModelScope.launch { chargerOptions() }
        viewModelScope.launch {
            // Sans code pays, les métadonnées sont nécessaires pour comparer les fiches.
            if (paysInitial != null && navigation.get<String>("paysCode") == null) options.join()
            profils.profil.collect {
                val changement = profil != it
                profil = it
                if (initial || changement) {
                    _etat.update { e -> e.copy(
                        regimes = (it.regimes - Regime.DeTout) + setOfNotNull(filtreInitialRegime),
                        materiel = it.equipements.takeIf(Set<Equipement>::isNotEmpty),
                    ) }
                    initial = false
                    relancer()
                }
            }
        }
    }

    private suspend fun chargerOptions() = coroutineScope {
        val categories = async { depot.categories() }
        val pays = async { depot.pays() }
        val c = categories.await()
        val p = pays.await()
        _etat.update { it.copy(
            categories = (c as? ResultatApi.Succes)?.valeur.orEmpty(),
            paysDisponibles = (p as? ResultatApi.Succes)?.valeur.orEmpty(),
            erreurOptions = (c as? ResultatApi.Echec)?.erreur ?: (p as? ResultatApi.Echec)?.erreur,
        ) }
    }

    fun chercher(texte: String) {
        if (texte == etat.value.texte) return
        navigation["recherche"] = texte
        _etat.update { it.copy(texte = texte) }
        relancer(500)
    }
    fun categorie(nom: String?) { _etat.update { it.copy(categorie = nom) }; changerSourceOuFiltre() }
    fun pays(nom: String?) { _etat.update { it.copy(pays = nom, paysCode = null) }; changerSourceOuFiltre() }
    private fun changerSourceOuFiltre() {
        if (etat.value.texte.isBlank()) relancer() else refiltrer()
    }
    fun regime(regime: Regime) {
        _etat.update { it.copy(regimes = if (regime in it.regimes) it.regimes - regime else it.regimes + regime) }
        refiltrer()
    }
    fun materiel(equipement: Equipement) {
        _etat.update { it.copy(materiel = it.materiel.orEmpty().let { set -> if (equipement in set) set - equipement else set + equipement }.ifEmpty { null }) }
        refiltrer()
    }
    fun reessayer() = relancer()
    fun reessayerOptions() { viewModelScope.launch { chargerOptions() } }

    private fun relancer(attente: Long = 0) {
        travail?.cancel()
        _etat.update { it.copy(resultats = UiState.Chargement, suite = false, chargeSuite = false) }
        travail = viewModelScope.launch {
            delay(attente)
            val e = etat.value
            when (val reponse = depot.rechercher(e.texte.trim(), e.categorie, e.pays)) {
                is ResultatApi.Echec -> _etat.update { it.copy(resultats = UiState.Erreur(reponse.erreur)) }
                is ResultatApi.Succes -> {
                    reponse.valeur.fiches.forEach { fiches[it.id] = it }
                    val prioritaire = platPrioritaire(e)
                    candidats = if (prioritaire == null) reponse.valeur.candidats
                        else reponse.valeur.candidats.sortedBy { it.id != prioritaire }
                    erreurRecherche = reponse.valeur.erreur
                    position = 0
                    affiches = emptyList()
                    lot()
                }
            }
        }
    }

    private fun refiltrer() {
        // Une saisie en attente doit garder sa recherche, pas reprendre d'anciens candidats.
        if (etat.value.resultats == UiState.Chargement || etat.value.resultats is UiState.Erreur) { relancer(500); return }
        travail?.cancel()
        travail = viewModelScope.launch {
            position = 0
            affiches = emptyList()
            _etat.update { it.copy(resultats = UiState.Chargement) }
            lot()
        }
    }

    fun voirPlus() {
        if (!etat.value.suite || etat.value.chargeSuite) return
        travail = viewModelScope.launch { lot() }
    }

    private suspend fun lot() {
        _etat.update { it.copy(chargeSuite = true) }
        val nouveaux = mutableListOf<PlatExplorer>()
        var requetes = 0
        var erreur = erreurRecherche
        fun ajouter(recette: Recette) {
            accepter(recette)?.let { plat ->
                nouveaux += plat
                affiches = affiches + plat
                _etat.update { it.copy(
                    resultats = UiState.Contenu(affiches, erreur),
                    suite = position < candidats.size,
                    chargeSuite = true,
                ) }
            }
        }
        while (position < candidats.size && nouveaux.size < 20) {
            currentCoroutineContext().ensureActive()
            val prochain = candidats[position]
            if (prochain.id in fiches) {
                position++
                ajouter(fiches.getValue(prochain.id))
                continue
            }
            if (requetes >= 20) break
            val ids = candidats.drop(position).take(minOf(2, 20 - requetes, 20 - nouveaux.size))
            requetes += ids.size
            position += ids.size
            coroutineScope {
                val reponses = ids.map { async { depot.fiche(it.id) } }
                reponses.forEach { reponse ->
                    when (val resultat = reponse.await()) {
                        is ResultatApi.Succes -> resultat.valeur?.let { fiches[it.id] = it; ajouter(it) }
                        is ResultatApi.Echec -> erreur = resultat.erreur
                    }
                }
            }
        }
        _etat.update { it.copy(
            resultats = if (affiches.isEmpty() && erreur != null) UiState.Erreur(requireNotNull(erreur)) else UiState.Contenu(affiches, erreur),
            suite = position < candidats.size,
            chargeSuite = false,
        ) }
    }

    private fun platPrioritaire(e: EtatExplorer): String? =
        idEmblematique?.takeIf { e.pays != null && e.pays == paysInitial && e.categorie == null && e.texte.isBlank() }

    private fun accepter(recette: Recette): PlatExplorer? {
        val e = etat.value
        if (e.categorie != null && recette.categorie != e.categorie) return null
        val emblematique = recette.id == platPrioritaire(e)
        if (e.pays != null && !emblematique) {
            val code = e.paysCode ?: e.paysDisponibles.firstOrNull { it.origineCulinaire == e.pays }?.code
            if (recette.origineCulinaire != e.pays && (code == null || recette.pays != code)) return null
        }
        val compatibilite = regles.evaluer(recette, profil.copy(regimes = e.regimes))
        if (!emblematique && compatibilite is Compatibilite.Signalee) return null
        val materiel = lireMateriel(recette.etapes)
        if (!emblematique && e.materiel != null && !e.materiel.containsAll(materiel)) return null
        return PlatExplorer(recette, compatibilite, materiel)
    }
}
