package com.cipecma.coreup.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.cipecma.coreup.network.*
import com.cipecma.coreup.ui.base.BaseViewModel
import com.cipecma.coreup.util.Resource

class HomeViewModel : BaseViewModel() {

    private val _homeData = MutableLiveData<Resource<Pair<List<Program>, List<Category>>>>()
    val homeData: LiveData<Resource<Pair<List<Program>, List<Category>>>> = _homeData

    fun fetchHomeData() {
        launchSafe(_homeData) {
            getHomeData()
        }
    }

    private suspend fun getHomeData(): Pair<List<Program>, List<Category>> {
        val programsResponse = RetrofitClient.api.getPrograms()
        val categoriesResponse = RetrofitClient.api.getCategories()
        
        val programs = handleResponse(programsResponse)
        val categories = handleResponse(categoriesResponse)
        
        return Pair(programs, categories)
    }

    fun createProgram(name: String, categoryId: Int?) {
        launchSafe(_homeData) {
            RetrofitClient.api.createProgram(ProgramRequest(name, categoryId))
            getHomeData()
        }
    }

    fun deleteProgram(id: Int) {
        launchSafe(_homeData) {
            RetrofitClient.api.deleteProgram(id)
            getHomeData()
        }
    }
}
