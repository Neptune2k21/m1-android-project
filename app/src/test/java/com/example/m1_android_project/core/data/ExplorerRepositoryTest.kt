package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.*
import com.example.m1_android_project.core.network.*
import com.example.m1_android_project.core.network.mealdb.MealDbDataSource
import com.example.m1_android_project.core.state.AppError
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class ExplorerRepositoryTest {
    private val source = mockk<MealDbDataSource>()
    private val depot = ExplorerRepositoryMealDb(source)

    @Test fun fusionneLesSourcesEtConserveUneErreurPartielle() = runTest {
        val plat = Recette("mealdb:1", "Chicken", emptyList(), emptyList())
        coEvery { source.chercher("chicken") } returns ResultatApi.Succes(listOf(plat))
        coEvery { source.parIngredient("chicken") } returns ResultatApi.Succes(listOf(Apercu(plat.id, plat.nom)))
        coEvery { source.parPays("chicken") } returns ResultatApi.Echec(AppError.HorsLigne)
        val resultat = (depot.rechercher("chicken", null, null) as ResultatApi.Succes).valeur
        assertEquals(listOf(plat.id), resultat.candidats.map { it.id })
        assertEquals(listOf(plat), resultat.fiches)
        assertEquals(AppError.HorsLigne, resultat.erreur)
    }

    @Test fun reconnaitUneSaisiePartielleDuPaysEtUnPaysSansMetadonnees() = runTest {
        coEvery { source.pays() } returns ResultatApi.Succes(listOf(
            Pays("IT", "Italie", "Italian"), Pays("FR", "France", "French")))
        depot.pays()
        coEvery { source.chercher(any()) } returns ResultatApi.Succes(emptyList())
        coEvery { source.parIngredient(any()) } returns ResultatApi.Succes(emptyList())
        coEvery { source.parPays(any()) } returns ResultatApi.Succes(emptyList())
        depot.rechercher("  ital ", null, null)
        coVerify(exactly = 1) { source.parPays("Italy") }
        depot.rechercher("fran", null, null)
        coVerify(exactly = 1) { source.parPays("France") }
        val sansOptions = ExplorerRepositoryMealDb(source)
        sansOptions.rechercher("Italie", null, null)
        coVerify(exactly = 2) { source.parPays("Italy") }
    }

    @Test fun envoieLeNomDuPaysPourLaRechercheEtLeFiltre() = runTest {
        coEvery { source.pays() } returns ResultatApi.Succes(listOf(Pays("FR", "France", "French")))
        depot.pays()
        coEvery { source.chercher("France") } returns ResultatApi.Succes(emptyList())
        coEvery { source.parIngredient("France") } returns ResultatApi.Succes(emptyList())
        coEvery { source.parPays("France") } returns ResultatApi.Succes(listOf(Apercu("mealdb:1", "Tarte")))
        val recherche = (depot.rechercher("France", null, null) as ResultatApi.Succes).valeur
        assertEquals(listOf("mealdb:1"), recherche.candidats.map { it.id })
        val filtre = (depot.rechercher("", null, "French") as ResultatApi.Succes).valeur
        assertEquals(listOf("mealdb:1"), filtre.candidats.map { it.id })
        coVerify(exactly = 2) { source.parPays("France") }
    }

    @Test fun distingueHorsLigneEtAucunResultat() = runTest {
        coEvery { source.chercher(any()) } returns ResultatApi.Echec(AppError.HorsLigne)
        coEvery { source.parIngredient(any()) } returns ResultatApi.Echec(AppError.HorsLigne)
        coEvery { source.parPays(any()) } returns ResultatApi.Echec(AppError.HorsLigne)
        assertEquals(ResultatApi.Echec(AppError.HorsLigne), depot.rechercher("pasta", null, null))
    }

    @Test fun traduitLePaysFrancaisEtNeCherchePasToutLeCatalogueAuRepos() = runTest {
        coEvery { source.pays() } returns ResultatApi.Succes(listOf(Pays("IT", "Italy", "Italian")))
        depot.pays()
        coEvery { source.chercher("Italie") } returns ResultatApi.Succes(emptyList())
        coEvery { source.parIngredient("Italie") } returns ResultatApi.Succes(emptyList())
        coEvery { source.parPays("Italy") } returns ResultatApi.Succes(emptyList())
        depot.rechercher("Italie", null, null)
        coVerify(exactly = 1) { source.parPays("Italy") }
        coEvery { source.parCategorie("Vegetarian") } returns ResultatApi.Succes(emptyList())
        depot.rechercher("", null, null)
        coVerify(exactly = 0) { source.chercher("") }
    }
}
