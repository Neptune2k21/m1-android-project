package com.example.m1_android_project

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import com.example.m1_android_project.core.data.NettoyageCache
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class TableApplication : Application(), SingletonImageLoader.Factory {

    @Inject lateinit var cache: NettoyageCache

    override fun onCreate() {
        super.onCreate()
        // Une fois par lancement, sans retarder le premier écran
        CoroutineScope(SupervisorJob()).launch { cache.nettoyer() }
    }

    /** Par défaut Coil prend 2 % du disque libre ->une taille fixe garde le même cache d'un téléphone à l'autre */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve(DOSSIER_PHOTOS))
                    .maxSizeBytes(TAILLE_PHOTOS)
                    .build()
            }
            .build()

    companion object {
        /** Le dossier par défaut de Coil ->les photos déjà gardées restent valables */
        const val DOSSIER_PHOTOS = "image_cache"
        const val TAILLE_PHOTOS = 100L * 1024 * 1024
    }
}
