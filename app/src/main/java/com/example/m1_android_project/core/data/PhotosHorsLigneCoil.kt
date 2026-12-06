package com.example.m1_android_project.core.data

import android.content.Context
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Télécharge en arrière-plan ce qui manque au cache disque de Coil, sans le garder en mémoire */
class PhotosHorsLigneCoil @Inject constructor(@ApplicationContext private val contexte: Context) : PhotosHorsLigne {

    override fun garder(urls: List<String>) {
        val chargeur = SingletonImageLoader.get(contexte)
        for (url in urls) {
            if (chargeur.diskCache?.openSnapshot(url)?.use { true } == true) continue
            chargeur.enqueue(ImageRequest.Builder(contexte).data(url).memoryCachePolicy(CachePolicy.DISABLED).build())
        }
    }
}
