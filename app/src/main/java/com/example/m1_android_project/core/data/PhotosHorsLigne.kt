package com.example.m1_android_project.core.data

/** Met des photos en cache disque pour qu'elles s'affichent hors ligne */
fun interface PhotosHorsLigne {
    fun garder(urls: List<String>)
}
