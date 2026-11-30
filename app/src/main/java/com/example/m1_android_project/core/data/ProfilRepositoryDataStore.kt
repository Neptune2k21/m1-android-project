package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.preferences.StockagePreferences
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Profil conservé entre deux lancements ->DataStore de la #6 */
@Singleton
class ProfilRepositoryDataStore @Inject constructor(
    private val stockage: StockagePreferences,
) : ProfilRepository {

    // Le thème ou l'haptique changent sans toucher au profil
    override val profil: Flow<Profil> = stockage.preferences.map { it.profil }.distinctUntilChanged()

    override val premierLancementTermine: Flow<Boolean> = stockage.premierLancementTermine.distinctUntilChanged()

    override suspend fun terminerPremierLancement(profil: Profil) = stockage.terminerPremierLancement(profil)
}
