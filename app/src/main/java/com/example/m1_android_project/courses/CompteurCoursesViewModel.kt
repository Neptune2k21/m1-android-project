package com.example.m1_android_project.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.m1_android_project.core.data.CoursesRepository
import com.example.m1_android_project.core.model.lignes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Le nombre sur l'onglet Courses : les lignes encore à acheter, plats additionnés */
@HiltViewModel
class CompteurCoursesViewModel @Inject constructor(courses: CoursesRepository) : ViewModel() {
    val aAcheter: StateFlow<Int> = courses.plats
        .map { plats -> plats.lignes().count { !it.coche } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
}
