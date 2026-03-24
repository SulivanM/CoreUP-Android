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
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getExercises()
                if (response.isSuccessful) {
                    _exercises.postValue(response.body()?.data ?: emptyList())
                } else {
                    Log.e("ExercisesViewModel", "API Error: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("ExercisesViewModel", "Error fetching data", e)
            }
        }
    }
}
