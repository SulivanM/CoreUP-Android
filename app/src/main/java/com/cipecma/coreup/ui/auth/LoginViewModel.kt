package com.cipecma.coreup.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.cipecma.coreup.auth.AuthManager
import com.cipecma.coreup.network.RetrofitClient
import com.cipecma.coreup.ui.base.BaseViewModel
import com.cipecma.coreup.util.Resource

class LoginViewModel : BaseViewModel() {

    private val _loginState = MutableLiveData<Resource<String>?>()
    val loginState: LiveData<Resource<String>?> = _loginState

    fun login(email: String, password: String) {
        launchSafe(_loginState as MutableLiveData<Resource<String>>) {
            val response = RetrofitClient.api.login(email, password)
            AuthManager.setToken(response.token)
            response.token
        }
    }

    fun clearState() {
        _loginState.value = null
    }
}
