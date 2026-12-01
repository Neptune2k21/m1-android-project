package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.network.ResultatApi
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** Le cache s'affiche tout de suite et le réseau le met à jour ->un échec garde le cache avec son erreur */
fun <T : Any> cachedResource(
    cache: Flow<T?>,
    telecharger: suspend () -> ResultatApi<T?>,
    enregistrer: suspend (T) -> Unit,
): Flow<UiState<T>> = channelFlow {
    val echec = MutableStateFlow<AppError?>(null)
    launch {
        when (val reponse = telecharger()) {
            // Le cache réémet la fiche enregistrée
            is ResultatApi.Succes -> reponse.valeur?.let { enregistrer(it) } ?: run { echec.value = AppError.Introuvable }
            is ResultatApi.Echec -> echec.value = reponse.erreur
        }
    }
    combine(cache, echec) { fiche, erreur ->
        when {
            // Une fiche retirée de la source reste lisible sans alerte
            fiche != null -> UiState.Contenu(fiche, erreur.takeUnless { it == AppError.Introuvable })
            erreur != null -> UiState.Erreur(erreur)
            else -> UiState.Chargement
        }
    }.collect { send(it) }
}.distinctUntilChanged()
