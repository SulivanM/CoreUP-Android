package com.cipecma.coreup.ui.exercises

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ExercisesViewModel : ViewModel() {

    private val _exercises = MutableLiveData<List<String>>().apply {
        value = listOf(
            "Push Up",
            "Squat",
            "Plank",
            "Lunges"
        )
    }
    val exercises: LiveData<List<String>> = _exercises
}
