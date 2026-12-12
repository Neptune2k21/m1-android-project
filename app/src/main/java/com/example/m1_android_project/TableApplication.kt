package com.example.m1_android_project

import android.app.Application
import com.example.m1_android_project.core.data.NettoyageCache
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class TableApplication : Application() {

    @Inject lateinit var cache: NettoyageCache

    override fun onCreate() {
        super.onCreate()
        // Une fois par lancement, sans retarder le premier écran
        CoroutineScope(SupervisorJob()).launch { cache.nettoyer() }
    }
}
