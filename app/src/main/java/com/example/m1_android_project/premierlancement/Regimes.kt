package com.example.m1_android_project.premierlancement

import com.example.m1_android_project.core.model.Regime

/** Ce que l'on mange ->un seul à la fois, du moins au plus strict */
val RegimesDeBase = listOf(Regime.DeTout, Regime.Pescetarien, Regime.Vegetarien, Regime.Vegetalien)

/** Ce que l'on évite ->se cumule avec n'importe quel régime de base */
val Evictions = listOf(
    Regime.SansGluten,
    Regime.SansLactose,
    Regime.SansPorc,
    Regime.SansOeufs,
    Regime.SansPoisson,
    Regime.SansFruitsDeMer,
    Regime.SansFruitsACoque,
    Regime.SansArachides,
)

/** Évictions que chaque régime de base exclut déjà */
private val ExclusParRegime = mapOf(
    Regime.Pescetarien to setOf(Regime.SansPorc),
    Regime.Vegetarien to setOf(Regime.SansPorc, Regime.SansPoisson, Regime.SansFruitsDeMer),
    Regime.Vegetalien to setOf(Regime.SansPorc, Regime.SansPoisson, Regime.SansFruitsDeMer, Regime.SansOeufs, Regime.SansLactose),
)

fun Set<Regime>.regimeDeBase(): Regime? = firstOrNull { it in RegimesDeBase }

/** Évictions cochées d'office ->le végétarien exclut déjà le porc */
fun Set<Regime>.comprises(): Set<Regime> = ExclusParRegime[regimeDeBase()].orEmpty()

/** Remplace le régime de base et garde les évictions choisies */
fun Set<Regime>.avecRegimeDeBase(regime: Regime): Set<Regime> = this - RegimesDeBase.toSet() + regime

/** Coche ou décoche une éviction sauf si le régime l'exclut déjà */
fun Set<Regime>.basculerEviction(regime: Regime): Set<Regime> = when (regime) {
    in comprises() -> this
    in this -> this - regime
    else -> this + regime
}

/** Ce qui est enregistré ->toujours un régime de base, De tout si rien n'est choisi */
fun Set<Regime>.normaliser(): Set<Regime> = if (regimeDeBase() == null) this + Regime.DeTout else this
