package com.cipecma.coreup.ui.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cipecma.coreup.network.Exercise
import com.cipecma.coreup.network.Program
import com.cipecma.coreup.network.ProgramExerciseRequest
import com.cipecma.coreup.network.RetrofitClient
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
                // On récupère les infos du programme
                val programResponse = RetrofitClient.api.getProgram(programId)
                
                // On récupère les exercices liés au programme via la route spécifique
                // car le find($id) du controller Program de l'API CodeIgniter ne fait pas de join
                val workoutsResponse = RetrofitClient.api.getProgramExercises(programId)
                
                // On mappe les ProgramExercise (workouts) en objets Exercise pour l'adapter
                val exercises = workoutsResponse.map { workout ->
                    Exercise(
                        id = workout.id, // ID unique de la liaison
                        name = workout.exerciseName ?: "Exercice",
                        description = null,
                        restTime = 0,
                        reps = workout.reps,
                        seriesCount = workout.seriesCount ?: 0,
                        timeSeries = null,
                        categoryId = 0,
                        muscleId = 0,
                        categoryName = null,
                        muscleName = null
                    )
                }
                
                // On met à jour l'objet program avec sa liste d'exercices
                _program.value = programResponse.copy(exercises = exercises)
                
                Log.d("ProgramDetailVM", "Programme chargé avec ${exercises.size} exercices")
            } catch (e: Exception) {
                Log.e("ProgramDetailViewModel", "Error fetching program details", e)
                _error.value = "Erreur lors de la récupération des détails"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchAllExercises() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getExercises()
                _exercises.value = response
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
                
                // POST programs/{id}/exercices
                RetrofitClient.api.addExerciseToProgram(programId, request)
                
                _exerciseAdded.value = true
                // Rechargement immédiat des détails pour mettre à jour la liste
                fetchProgramDetails(programId)
            } catch (e: Exception) {
                Log.e("API_DEBUG", "ERREUR LORS DE L'AJOUT", e)
                _error.value = "Erreur lors de l'ajout de l'exercice"
                _isLoading.value = false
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
