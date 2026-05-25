package com.coreup.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.local.TokenStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String      = "",
    val password: String   = "",
    val rememberMe: Boolean = false,
    val loading: Boolean   = false,
    val error: String?     = null,
    val success: Boolean   = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state

    init {
        viewModelScope.launch {
            val savedEmail = tokenStore.savedEmail()
            val remember   = tokenStore.rememberMe()
            if (remember && savedEmail.isNotBlank()) {
                _state.value = _state.value.copy(email = savedEmail, rememberMe = true)
            }
        }
    }

    fun onEmailChange(v: String)      { _state.value = _state.value.copy(email = v, error = null) }
    fun onPasswordChange(v: String)   { _state.value = _state.value.copy(password = v, error = null) }
    fun onRememberMeChange(v: Boolean){ _state.value = _state.value.copy(rememberMe = v) }

    fun login() {
        val s = _state.value
        if (s.email.isBlank() || s.password.isBlank()) {
            _state.value = s.copy(error = "Email et mot de passe requis")
            return
        }
        if (s.loading) return
        _state.value = s.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val res = RetrofitClient.api.login(s.email.trim(), s.password)
                if (res.isSuccessful && res.body()?.token != null) {
                    val token = res.body()!!.token
                    tokenStore.saveToken(token)
                    tokenStore.saveRememberMe(s.email.trim(), s.rememberMe)
                    RetrofitClient.setToken(token)
                    try {
                        val info = RetrofitClient.api.getMyInfo()
                        if (info.isSuccessful) {
                            info.body()?.user?.id?.let { tokenStore.saveUserId(it) }
                        }
                    } catch (_: Exception) {}
                    _state.value = _state.value.copy(loading = false, success = true)
                } else {
                    _state.value = _state.value.copy(loading = false, error = "Identifiants incorrects")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = "Connexion impossible")
            }
        }
    }
}
