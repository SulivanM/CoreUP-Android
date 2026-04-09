package com.cipecma.coreup.ui.exercises

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.cipecma.coreup.network.*
import com.cipecma.coreup.ui.base.BaseViewModel
import com.cipecma.coreup.util.Resource

class ExercisesViewModel : BaseViewModel() {

    private val _exercisesState = MutableLiveData<Resource<List<Exercise>>>()
    val exercisesState: LiveData<Resource<List<Exercise>>> = _exercisesState

    private val _categoriesState = MutableLiveData<Resource<List<Category>>>()
    val categoriesState: LiveData<Resource<List<Category>>> = _categoriesState

    private val _musclesState = MutableLiveData<Resource<List<Category>>>()
    val musclesState: LiveData<Resource<List<Category>>> = _musclesState

    private val _actionState = MutableLiveData<Resource<Unit>>()
    val actionState: LiveData<Resource<Unit>> = _actionState

    fun fetchExercises() {
        launchSafe(_exercisesState) {
            handleResponse(RetrofitClient.api.getExercises())
        }
    }

    fun fetchMetadata() {
        launchSafe(_categoriesState) {
            handleResponse(RetrofitClient.api.getCategories())
        }
        launchSafe(_musclesState) {
            handleResponse(RetrofitClient.api.getMuscles())
        }
    }

    fun createExercise(name: String, description: String?, categoryId: Int, muscleId: Int) {
        launchSafe(_actionState) {
            val exercise = Exercise(
                id = 0,
                name = name,
                description = description,
                restTime = null,
                reps = null,
                seriesCount = 0,
                timeSeries = null,
                categoryId = categoryId,
                muscleId = muscleId,
                categoryName = null,
                muscleName = null
            )
            RetrofitClient.api.createExercise(exercise)
            fetchExercises()
            Unit
        }
    }

    fun deleteExercise(id: Int) {
        launchSafe(_actionState) {
            RetrofitClient.api.deleteExercise(id)
            fetchExercises()
            Unit
        }
    }

    fun updateExercise(id: Int, name: String, description: String?, categoryId: Int, muscleId: Int) {
        launchSafe(_actionState) {
            val exercise = Exercise(
                id = id,
                name = name,
                description = description,
                restTime = null,
                reps = null,
                seriesCount = 0,
                timeSeries = null,
                categoryId = categoryId,
                muscleId = muscleId,
                categoryName = null,
                muscleName = null
            )
            RetrofitClient.api.updateExercise(id, exercise)
            fetchExercises()
            Unit
        }
    }
}
