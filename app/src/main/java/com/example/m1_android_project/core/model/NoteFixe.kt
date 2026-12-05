package com.example.m1_android_project.core.model

/** Note fixe d'un couple : le mieux noté le reste dans n'importe quel sous-ensemble, le cache hors ligne compris */
fun noteFixe(plat: String, choix: String): Int {
    var h = "$plat|$choix".hashCode()
    h = (h xor (h ushr 16)) * 0x85ebca6b.toInt()
    h = (h xor (h ushr 13)) * 0xc2b2ae35.toInt()
    return h xor (h ushr 16)
}
