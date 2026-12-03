package com.example.m1_android_project.core.data

import com.example.m1_android_project.core.model.Vin

/** Catalogue embarqué : une erreur de lecture est propagée, un id absent renvoie null. */
interface VinRepository {
    suspend fun catalogue(): List<Vin>
    suspend fun vin(id: String): Vin? = catalogue().firstOrNull { it.id == id }
}
