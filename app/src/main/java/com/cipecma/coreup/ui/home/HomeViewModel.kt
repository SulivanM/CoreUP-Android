package com.cipecma.coreup.ui.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cipecma.coreup.network.Category
import com.cipecma.coreup.network.Program
import com.cipecma.coreup.network.ProgramRequest
import com.cipecma.coreup.network.RetrofitClient
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val _programs = MutableLiveData<List<Program>>()
    val programs: LiveData<List<Program>> = _programs

    private val _categories = MutableLiveData<List<Category>>()
    val categories: LiveData<List<Category>> = _categories

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        fetchPrograms()
        fetchCategories()
    }

    fun fetchPrograms() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getPrograms()
                if (response.isSuccessful) {
                    _programs.postValue(response.body()?.data ?: emptyList())
                } else {
                    Log.e("HomeViewModel", "API Error: ${response.code()}")
                    _error.postValue("Erreur serveur : ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error fetching programs", e)
                _error.postValue("Erreur lors de la récupération des programmes")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun fetchCategories() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getCategories()
                if (response.isSuccessful) {
                    _categories.postValue(response.body()?.data ?: emptyList())
                } else {
                    Log.e("HomeViewModel", "API Error: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error fetching categories", e)
            }
        }
    }

    fun createProgram(name: String, categoryId: Int?) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                RetrofitClient.api.createProgram(ProgramRequest(name, categoryId))
                fetchPrograms()
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error creating program", e)
                _error.postValue("Erreur lors de la création du programme")
                _isLoading.postValue(false)
            }
        }
    }

    fun updateProgram(id: Int, name: String, categoryId: Int?) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                RetrofitClient.api.updateProgram(id, ProgramRequest(name, categoryId))
                fetchPrograms()
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error updating program", e)
                _error.postValue("Erreur lors de la modification du programme")
                _isLoading.postValue(false)
            }
        }
    }

    fun deleteProgram(id: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                RetrofitClient.api.deleteProgram(id)
                fetchPrograms()
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error deleting program", e)
                _error.postValue("Erreur lors de la suppression du programme")
                _isLoading.postValue(false)
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
}
