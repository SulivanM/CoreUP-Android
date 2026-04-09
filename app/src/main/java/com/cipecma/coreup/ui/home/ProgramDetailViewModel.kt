package com.cipecma.coreup.ui.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cipecma.coreup.network.*
import kotlinx.coroutines.launch

class ProgramDetailViewModel : ViewModel() {

    private val _program = MutableLiveData<Program>()
    val program: LiveData<Program> = _program

    private val _exercises = MutableLiveData<List<Exercise>>()
    val exercises: LiveData<List<Exercise>> = _exercises

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _exerciseAdded = MutableLiveData<Boolean>()
    val exerciseAdded: LiveData<Boolean> = _exerciseAdded

    fun fetchProgramDetails(programId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val programResponse = RetrofitClient.api.getProgram(programId)
                
                val workoutsResponse = try {
                    val response = RetrofitClient.api.getProgramExercises(programId)
                    if (response.isSuccessful) {
                        response.body()?.data ?: emptyList()
                    } else {
                        Log.e("ProgramDetailVM", "API error: ${response.code()}")
                        emptyList()
                    }
                } catch (e: Exception) {
                    Log.e("ProgramDetailVM", "Network error", e)
                    emptyList()
                }
                
                val exercises = workoutsResponse.map { workout ->
                    Exercise(
                        id = workout.exerciseId,
                        name = workout.exerciseName ?: "Exercice #${workout.exerciseId}",
                        description = workout.description,
                        restTime = workout.restTime ?: 0,
                        reps = workout.reps ?: 0,
                        seriesCount = workout.seriesCount ?: 0,
                        timeSeries = null,
                        categoryId = 0,
                        muscleId = 0,
                        categoryName = null,
                        muscleName = null,
                        workoutId = workout.id,
                        weight = workout.weight
                    )
                }
                
                _program.postValue(programResponse.copy(exercises = exercises))
            } catch (e: Exception) {
                Log.e("ProgramDetailViewModel", "Error fetching program details", e)
                _error.postValue("Erreur : ${e.localizedMessage ?: "Problème de connexion"}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun fetchAllExercises() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getExercises()
                if (response.isSuccessful) {
                    _exercises.postValue(response.body()?.data ?: emptyList())
                } else {
                    Log.e("ProgramDetailViewModel", "API Error: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("ProgramDetailViewModel", "Error fetching exercises", e)
            }
        }
    }

    fun addExerciseToProgram(programId: Int, exerciseId: Int, reps: Int?, weight: Double?, series: Int?) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val request = ProgramExerciseRequest(
                    exerciseId = exerciseId,
                    reps = reps,
                    weight = weight,
                    seriesCount = series
                )
                RetrofitClient.api.addExerciseToProgram(programId, request)
                _exerciseAdded.postValue(true)
                fetchProgramDetails(programId)
            } catch (e: Exception) {
                Log.e("API_DEBUG", "Error adding exercise", e)
                _error.postValue("Erreur lors de l'ajout de l'exercice")
                _isLoading.postValue(false)
            }
        }
    }

    fun deleteProgramExercise(programId: Int, workoutId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                RetrofitClient.api.deleteProgramExercise(programId, workoutId)
                fetchProgramDetails(programId)
            } catch (e: Exception) {
                Log.e("ProgramDetailVM", "Error deleting exercise", e)
                _error.postValue("Erreur lors de la suppression de l'exercice")
                _isLoading.postValue(false)
            }
        }
    }

    fun updateProgramExercise(programId: Int, workoutId: Int, reps: Int?, weight: Double?, series: Int?) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val request = ProgramExerciseRequest(
                    exerciseId = -1, // Not used by backend for update usually, but required by data class
                    reps = reps,
                    weight = weight,
                    seriesCount = series
                )
                RetrofitClient.api.updateProgramExercise(programId, workoutId, request)
                fetchProgramDetails(programId)
            } catch (e: Exception) {
                Log.e("ProgramDetailVM", "Error updating exercise", e)
                _error.postValue("Erreur lors de la modification de l'exercice")
                _isLoading.postValue(false)
            }
        }
    }

    fun resetExerciseAdded() {
        _exerciseAdded.value = false
    }

    fun clearError() {
        _error.value = null
    }
}
