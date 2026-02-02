package com.cipecma.coreup.ui.categories

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CategoriesViewModel : ViewModel() {

    private val _categories = MutableLiveData<List<String>>().apply {
        value = listOf(
            "Musculation",
            "Cardio",
            "Yoga",
            "Crossfit"
        )
    }
    val categories: LiveData<List<String>> = _categories
}
