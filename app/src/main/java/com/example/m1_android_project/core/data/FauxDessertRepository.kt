package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Ingredient
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette
import com.example.m1_android_project.core.model.lireQuantite
import com.example.m1_android_project.core.network.ResultatApi

/** Faux déterministe pour coder la table dressée et la carte du jour sans réseau */
class FauxDessertRepository(
    private val reponse: ResultatApi<Recette?> = ResultatApi.Succes(Exemple),
) : DessertRepository {

    override suspend fun dessertPour(recette: Recette, profil: Profil): ResultatApi<Recette?> =
        if (recette.categorie == CATEGORIE_DESSERT) ResultatApi.Succes(null) else reponse

    companion object {
        val Exemple = Recette(
            id = "mealdb:52791",
            nom = "Eton Mess",
            ingredients = listOf(
                Ingredient("strawberries", lireQuantite("500g")),
                Ingredient("double cream", lireQuantite("400ml")),
                Ingredient("meringue nests", lireQuantite("3 x 7.5cm")),
                Ingredient("Mint", lireQuantite("sprigs of fresh")),
            ),
            etapes = listOf(
                "Purée half the strawberries in a blender. Chop the remaining strawberries.",
                "Whip the double cream until stiff peaks form, then fold in the purée and crushed meringue.",
            ),
            pays = "GB",
            origineCulinaire = "British",
            categorie = CATEGORIE_DESSERT,
        )
    }
}
