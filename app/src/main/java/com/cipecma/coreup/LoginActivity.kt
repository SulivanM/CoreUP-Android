package com.cipecma.coreup

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import coil.load
import com.cipecma.coreup.auth.AuthManager
import com.cipecma.coreup.ui.auth.LoginViewModel
import com.cipecma.coreup.ui.base.BaseActivity
import com.cipecma.coreup.util.AlertUtils
import com.cipecma.coreup.util.Resource

class LoginActivity : BaseActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var rememberMeCheckBox: CheckBox
    private lateinit var loginButton: Button
    private lateinit var logoImage: ImageView
    
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkIfAlreadyLoggedIn()

        setContentView(R.layout.activity_login)

        logoImage = findViewById(R.id.logoImage)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        rememberMeCheckBox = findViewById(R.id.rememberMeCheckBox)
        loginButton = findViewById(R.id.loginButton)

        logoImage.load("http://slam.cipecma.net/2426/smichel/coreup/assets/img/logo.png") {
            crossfade(true)
            placeholder(android.R.drawable.progress_indeterminate_horizontal)
            error(android.R.drawable.stat_notify_error)
        }

        loginButton.setOnClickListener {
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()
            if (email.isNotEmpty() && password.isNotEmpty()) {
                viewModel.login(email, password)
            } else {
                AlertUtils.showError(this, getString(R.string.error_fill_all_fields))
            }
        }

        setupObservers()
    }

    private fun setupObservers() {
        viewModel.loginState.observe(this) { resource ->
            resource?.let {
                when (it) {
                    is Resource.Loading -> loginButton.isEnabled = false
                    is Resource.Success -> {
                        loginButton.isEnabled = true
                        if (rememberMeCheckBox.isChecked) {
                            getSharedPreferences("auth", MODE_PRIVATE).edit { putString("token", it.data) }
                        }
                        AlertUtils.hideKeyboard(this)
                        AlertUtils.showSuccess(this, getString(R.string.login_success)) { goToMainActivity() }
                    }
                    is Resource.Error -> {
                        loginButton.isEnabled = true
                        AlertUtils.showError(this, it.message)
                    }
                }
            }
        }
    }

    private fun checkIfAlreadyLoggedIn() {
        val saveToken = getSharedPreferences("auth", MODE_PRIVATE).getString("token", null)
        if (saveToken != null) {
            AuthManager.setToken(saveToken)
            goToMainActivity()
        }
    }

    private fun goToMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
