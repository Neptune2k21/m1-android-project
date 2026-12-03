package com.example.m1_android_project.core.model

/** Une recette n'est jamais masquée par le profil, seulement marquée */
sealed interface Compatibilite {
    data object Compatible : Compatibilite
    data class Adaptable(val substitutions: List<Substitution>) : Compatibilite
    data class Signalee(val raisons: List<Raison>) : Compatibilite
}

/** ingredient null : la catégorie du plat suffit à l'écarter */
data class Raison(val regime: Regime, val ingredient: String?)

data class Substitution(val ingredient: String, val remplacement: Remplacement)

enum class Remplacement { PatesSansGluten, FarineSansGluten, LaitVegetal, BeurreVegetal }
