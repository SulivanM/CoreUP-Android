package com.cipecma.coreup.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class HomeViewModel : ViewModel() {

    private val _programs = MutableLiveData<List<String>>().apply {
        value = listOf(
            "Programme Musculation",
            "Programme Cardio",
            "Programme Yoga",
            "Programme Nutrition"
        )
    }

    val programs: LiveData<List<String>> = _programs
}
