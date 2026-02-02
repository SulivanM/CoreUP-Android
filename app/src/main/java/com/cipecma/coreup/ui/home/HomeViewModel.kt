package com.cipecma.coreup.ui.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cipecma.coreup.network.Program
import com.cipecma.coreup.network.RetrofitClient
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val _programs = MutableLiveData<List<Program>>()
    val programs: LiveData<List<Program>> = _programs

    init {
        fetchPrograms()
    }

    fun fetchPrograms() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getPrograms()
                _programs.value = response
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error fetching programs", e)
            }
        }
    }
}
