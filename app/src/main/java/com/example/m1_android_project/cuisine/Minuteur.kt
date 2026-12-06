package com.example.m1_android_project.cuisine

data class EtatMinuteur(val etape: Int, val total: Int, val restantes: Int, val enCours: Boolean)

/** L'échéance monotone est la référence ; les ticks ne font que lire l'état. */
class Minuteur(private val maintenant: () -> Long) {
    private var origine = 0
    private var total = 0
    private var resteMillis = 0L
    private var echeance: Long? = null

    fun demarrer(etape: Int, secondes: Int) {
        require(secondes > 0)
        origine = etape
        total = secondes
        resteMillis = secondes * 1000L
        echeance = maintenant() + resteMillis
    }

    fun etat(): EtatMinuteur? {
        if (total == 0) return null
        val reste = (echeance?.minus(maintenant()) ?: resteMillis).coerceAtLeast(0)
        return EtatMinuteur(origine, total, ((reste + 999) / 1000).toInt(), echeance != null && reste > 0)
    }

    fun pauseOuReprise() {
        if (total == 0 || etat()?.restantes == 0) return
        val fin = echeance
        if (fin == null) echeance = maintenant() + resteMillis
        else {
            resteMillis = (fin - maintenant()).coerceAtLeast(0)
            echeance = null
        }
    }

    fun annuler() {
        total = 0
        resteMillis = 0
        echeance = null
    }
}
