package com.cipecma.coreup.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.cipecma.coreup.network.*
import com.cipecma.coreup.ui.base.BaseViewModel
import com.cipecma.coreup.util.Resource
import retrofit2.Response

class ProgramDetailViewModel : BaseViewModel() {

    private val _programState = MutableLiveData<Resource<Program>>()
    val programState: LiveData<Resource<Program>> = _programState

    private val _exercisesState = MutableLiveData<Resource<List<ProgramExercise>>>()
    val exercisesState: LiveData<Resource<List<ProgramExercise>>> = _exercisesState

    private val _actionState = MutableLiveData<Resource<Unit>>()
    val actionState: LiveData<Resource<Unit>> = _actionState

    private val _allExercises = MutableLiveData<Resource<List<Exercise>>>()
    val allExercises: LiveData<Resource<List<Exercise>>> = _allExercises

    fun fetchProgramDetails(id: Int) {
        launchSafe(_programState) {
            RetrofitClient.api.getProgram(id)
        }
        fetchProgramExercises(id)
    }

    fun fetchProgramExercises(id: Int) {
        launchSafe(_exercisesState) {
            handleResponse(RetrofitClient.api.getProgramExercises(id))
        }
    }

    fun updateProgram(id: Int, name: String, categoryId: Int?) {
        launchSafe(_actionState) {
            RetrofitClient.api.updateProgram(id, ProgramRequest(name, categoryId))
            fetchProgramDetails(id)
            Unit
        }
    }

    fun deleteProgramExercise(programId: Int, workoutId: Int) {
        launchSafe(_actionState) {
            RetrofitClient.api.deleteProgramExercise(programId, workoutId)
            fetchProgramExercises(programId)
            Unit
        }
    }

    fun addExerciseToProgram(programId: Int, exerciseId: Int, reps: Int?, weight: Double?, series: Int?) {
        launchSafe(_actionState) {
            RetrofitClient.api.addExerciseToProgram(programId, ProgramExerciseRequest(exerciseId, reps, weight, series))
            fetchProgramExercises(programId)
            Unit
        }
    }

    fun updateProgramExercise(programId: Int, workoutId: Int, exerciseId: Int, reps: Int?, weight: Double?, series: Int?) {
        launchSafe(_actionState) {
            RetrofitClient.api.updateProgramExercise(programId, workoutId, ProgramExerciseRequest(exerciseId, reps, weight, series))
            fetchProgramExercises(programId)
            Unit
        }
    }

    fun fetchAllExercises() {
        launchSafe(_allExercises) {
            handleResponse(RetrofitClient.api.getExercises())
        }
    }
}
