package com.cipecma.coreup.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.cipecma.coreup.auth.AuthManager
import com.cipecma.coreup.network.RetrofitClient
import com.cipecma.coreup.network.User
import com.cipecma.coreup.ui.base.BaseViewModel
import com.cipecma.coreup.util.Resource

class MainViewModel : BaseViewModel() {

    private val _userState = MutableLiveData<Resource<User>>()
    val userState: LiveData<Resource<User>> = _userState

    fun fetchUserInfo() {
        launchSafe(_userState) {
            RetrofitClient.api.getUserInfo().user
        }
    }

    fun logout() {
        AuthManager.clearToken()
    }
}
