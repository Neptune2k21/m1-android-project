package com.example.m1_android_project.cuisine

import android.os.SystemClock
import javax.inject.Inject

fun interface HorlogeCuisine {
    fun maintenant(): Long
}

class HorlogeCuisineSysteme @Inject constructor() : HorlogeCuisine {
    override fun maintenant(): Long = SystemClock.elapsedRealtime()
}
