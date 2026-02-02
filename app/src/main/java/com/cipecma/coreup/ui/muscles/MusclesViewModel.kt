package com.cipecma.coreup.ui.muscles

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MusclesViewModel : ViewModel() {

    private val _muscles = MutableLiveData<List<String>>().apply {
        value = listOf(
            "Biceps",
            "Triceps",
            "Quadriceps",
            "Pectorals"
        )
    }
    val muscles: LiveData<List<String>> = _muscles
}
