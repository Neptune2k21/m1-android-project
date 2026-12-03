package com.example.m1_android_project.vin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.ProfilRepository
import com.example.m1_android_project.core.data.VinRepository
import com.example.m1_android_project.core.model.Vin
import com.example.m1_android_project.core.model.peutVoirAlcool
import com.example.m1_android_project.core.state.AppError
import com.example.m1_android_project.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

sealed interface FicheVin {
    data class Visible(val vin: Vin) : FicheVin
    data object Masque : FicheVin
    data object EchecLecture : FicheVin
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FicheVinViewModel @Inject constructor(
    navigation: SavedStateHandle,
    private val vins: VinRepository,
    profils: ProfilRepository,
) : ViewModel() {
    val id: String = checkNotNull(navigation["id"])
    private val essais = MutableStateFlow(0)

    val etat: StateFlow<UiState<FicheVin>> = combine(
        profils.profil.map { it.peutVoirAlcool() }.distinctUntilChanged(), essais,
    ) { autorise, _ -> autorise }.flatMapLatest { autorise ->
        if (!autorise) flowOf(UiState.Contenu(FicheVin.Masque))
        else flow<UiState<FicheVin>> {
            emit(UiState.Chargement)
            try {
                val vin = vins.vin(id)
                emit(if (vin == null) UiState.Erreur(AppError.Introuvable)
                    else UiState.Contenu(FicheVin.Visible(vin)))
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (_: java.io.IOException) {
                emit(UiState.Contenu(FicheVin.EchecLecture))
            } catch (_: IllegalArgumentException) {
                emit(UiState.Contenu(FicheVin.EchecLecture))
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Chargement)

    fun reessayer() = essais.update { it + 1 }
}
