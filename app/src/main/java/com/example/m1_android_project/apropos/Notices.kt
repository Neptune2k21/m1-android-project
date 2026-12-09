package com.example.m1_android_project.apropos

import kotlinx.serialization.json.*

data class Licence(val nom: String, val texte: String, val url: String?)
data class Notice(val id: String, val nom: String, val version: String, val auteurs: String, val licences: List<Licence>)

/** Format exporté par AboutLibraries au build, sans dépendance réseau à l'exécution. */
fun lireNotices(contenu: String): List<Notice> {
    val racine = Json.parseToJsonElement(contenu).jsonObject
    val licences = racine["licenses"]?.jsonObject.orEmpty()
    return racine["libraries"]!!.jsonArray.map { element ->
        val lib = element.jsonObject
        val id = lib.texte("uniqueId")
        Notice(id, lib.texte("name").ifBlank { id }, lib.texte("artifactVersion"),
            lib["developers"]?.jsonArray.orEmpty().map { it.jsonObject.texte("name") }.joinToString(", "),
            lib["licenses"]?.jsonArray.orEmpty().mapNotNull { cle ->
                licences[cle.jsonPrimitive.content]?.jsonObject?.let {
                    Licence(it.texte("name"), it.texte("content"), it.texte("url").ifBlank { null })
                }
            })
    }.sortedBy { it.nom.lowercase() }
}

private fun JsonObject.texte(cle: String): String = this[cle]?.jsonPrimitive?.contentOrNull.orEmpty()
