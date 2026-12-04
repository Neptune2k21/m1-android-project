package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Accords
import com.example.m1_android_project.core.model.Profil
import com.example.m1_android_project.core.model.Recette

/** Règles locales ; aucune fiche ni image n'est chargée par ce contrat.
 * Une catégorie inconnue utilise le défaut. Une erreur de lecture est propagée pour permettre un réessai.
 */
interface AccordsRepository {
    suspend fun accords(recette: Recette, profil: Profil): Accords
}
