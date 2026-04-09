package com.cipecma.coreup.ui.exercises

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.cipecma.coreup.network.*
import com.cipecma.coreup.ui.base.BaseViewModel
import com.cipecma.coreup.util.Resource

class ExerciseDetailViewModel : BaseViewModel() {

    private val _exerciseState = MutableLiveData<Resource<Exercise>>()
    val exerciseState: LiveData<Resource<Exercise>> = _exerciseState

    private val _commentsState = MutableLiveData<Resource<List<ExerciseComment>>>()
    val commentsState: LiveData<Resource<List<ExerciseComment>>> = _commentsState

    private val _actionState = MutableLiveData<Resource<Unit>>()
    val actionState: LiveData<Resource<Unit>> = _actionState

    fun fetchExerciseDetail(id: Int) {
        launchSafe(_exerciseState) {
            RetrofitClient.api.getExercise(id).data
        }
        fetchComments(id)
    }

    fun fetchComments(id: Int) {
        launchSafe(_commentsState) {
            handleResponse(RetrofitClient.api.getExerciseComments(id))
        }
    }

    fun addComment(exerciseId: Int, content: String) {
        launchSafe(_actionState) {
            RetrofitClient.api.addExerciseComment(exerciseId, ExerciseCommentRequest(content))
            fetchComments(exerciseId)
            Unit
        }
    }
}
