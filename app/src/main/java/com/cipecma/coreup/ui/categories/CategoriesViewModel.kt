package com.cipecma.coreup.ui.categories

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.cipecma.coreup.network.Category
import com.cipecma.coreup.network.RetrofitClient
import com.cipecma.coreup.ui.base.BaseViewModel
import com.cipecma.coreup.util.Resource

class CategoriesViewModel : BaseViewModel() {

    private val _categoriesState = MutableLiveData<Resource<List<Category>>>()
    val categoriesState: LiveData<Resource<List<Category>>> = _categoriesState

    fun fetchCategories() {
        launchSafe(_categoriesState) {
            handleResponse(RetrofitClient.api.getCategories())
        }
    }

    fun createCategory(name: String) {
        launchSafe(_categoriesState) {
            RetrofitClient.api.createCategory(Category(0, name))
            handleResponse(RetrofitClient.api.getCategories())
        }
    }
}
