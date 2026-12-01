package com.example.m1_android_project.core.testing

import com.example.m1_android_project.core.state.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** Premier contenu, chargement ignoré */
suspend fun <T : Any> Flow<UiState<T>>.contenu(): UiState.Contenu<T> =
    first { it is UiState.Contenu } as UiState.Contenu<T>
