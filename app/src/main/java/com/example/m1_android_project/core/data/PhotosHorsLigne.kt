package com.example.m1_android_project.core.data

/** Met des photos en cache disque pour qu'elles s'affichent hors ligne. */
fun interface PhotosHorsLigne {
    fun garder(urls: List<String>)

    /** Copie la photo d'une fiche favorite dans le stockage durable de l'application. */
    suspend fun garderFavori(id: String, url: String?): Boolean {
        url?.let { garder(listOf(it)) }
        return true
    }

    /** URI locale durable, s'il existe une copie favorite. */
    fun photoFavori(id: String): String? = null

    /** Supprime la copie durable quand la fiche sort des favoris. */
    fun oublierFavori(id: String) = Unit
}
