package com.cipecma.coreup.ui.exercises

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cipecma.coreup.network.Exercise
import com.cipecma.coreup.network.RetrofitClient
import kotlinx.coroutines.launch

class ExercisesViewModel : ViewModel() {

    private val _exercises = MutableLiveData<List<Exercise>>()
    val exercises: LiveData<List<Exercise>> = _exercises

    init {
        fetchExercises()
    }

    fun fetchExercises() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getExercises()
                _exercises.value = response
            } catch (e: Exception) {
                Log.e("ExercisesViewModel", "Error fetching exercises", e)
            }
        }
    }
}
