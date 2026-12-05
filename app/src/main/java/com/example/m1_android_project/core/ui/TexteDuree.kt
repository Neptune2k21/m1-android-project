package com.example.m1_android_project.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.m1_android_project.R

/** « 25 min », « 1 h 30 », « 2 jours » */
@Composable
fun texteDuree(minutes: Int): String = when {
    minutes < 60 -> stringResource(R.string.duree_minutes, minutes)
    minutes < MINUTES_PAR_JOUR && minutes % 60 == 0 -> stringResource(R.string.duree_heures, minutes / 60)
    minutes < MINUTES_PAR_JOUR -> stringResource(R.string.duree_heures_minutes, minutes / 60, minutes % 60)
    else -> ((minutes + MINUTES_PAR_JOUR / 2) / MINUTES_PAR_JOUR).let { pluralStringResource(R.plurals.duree_jours, it, it) }
}

private const val MINUTES_PAR_JOUR = 24 * 60
