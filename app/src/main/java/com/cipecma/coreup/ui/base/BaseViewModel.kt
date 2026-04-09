package com.cipecma.coreup.ui.base

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cipecma.coreup.network.ApiResponse
import com.cipecma.coreup.util.Resource
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.Response

abstract class BaseViewModel : ViewModel() {

    protected fun <T> handleResponse(response: Response<ApiResponse<T>>): T {
        if (response.isSuccessful && response.body() != null) {
            return response.body()!!.data
        } else {
            val errorJson = response.errorBody()?.string()
            val message = try {
                Gson().fromJson(errorJson, ApiResponse::class.java).message
            } catch (e: Exception) {
                null
            }
            throw Exception(message ?: "Une erreur est survenue")
        }
    }

    protected fun <T> launchSafe(
        liveData: MutableLiveData<Resource<T>>,
        block: suspend CoroutineScope.() -> T
    ) {
        liveData.value = Resource.Loading
        viewModelScope.launch {
            try {
                val result = block()
                liveData.postValue(Resource.Success(result))
            } catch (e: Exception) {
                liveData.postValue(Resource.Error(e.localizedMessage ?: "Une erreur est survenue"))
            }
        }
    }
}
