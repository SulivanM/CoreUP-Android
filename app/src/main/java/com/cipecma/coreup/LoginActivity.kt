package com.cipecma.coreup

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import coil.load
import com.cipecma.coreup.auth.AuthManager
import com.cipecma.coreup.network.RetrofitClient
import com.cipecma.coreup.util.AlertUtils
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginActivity : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var rememberMeCheckBox: CheckBox
    private lateinit var loginButton: Button
    private lateinit var logoImage: ImageView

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
                login(email, password)
            } else {
                AlertUtils.showError(this, "Veuillez remplir tous les champs.")
            }
        }
    }

    private fun checkIfAlreadyLoggedIn() {
        val saveToken = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("token", null)
        if (saveToken != null) {
            AuthManager.setToken(saveToken)
            goToMainActivity()
        }
    }

    private fun login(email: String, password: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.login(email, password)

                AuthManager.setToken(response.token)

                if (rememberMeCheckBox.isChecked) {
                    getSharedPreferences("auth", MODE_PRIVATE)
                        .edit {
                            putString("token", response.token)
                        }
                }

                AlertUtils.hideKeyboard(this@LoginActivity)
                AlertUtils.showSuccess(this@LoginActivity, "Connexion réussie !") {
                    goToMainActivity()
                }
            } catch (e: HttpException) {
                when (e.code()) {
                    401 -> AlertUtils.showError(this@LoginActivity, "Email ou mot de passe incorrect.")
                    else -> AlertUtils.showError(this@LoginActivity, "Erreur du serveur : ${e.code()}")
                }
            } catch (_: IOException) {
                AlertUtils.showError(this@LoginActivity, "Impossible de contacter le serveur.")
            } catch (_: Exception) {
                AlertUtils.showError(this@LoginActivity, "Une erreur inattendue est survenue.")
            }
        }
    }

    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
