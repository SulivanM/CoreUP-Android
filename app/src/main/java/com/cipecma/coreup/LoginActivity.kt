package com.cipecma.coreup

import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.cipecma.coreup.auth.AuthManager
import com.cipecma.coreup.network.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginActivity : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkIfAlreadyLoggedIn()


        setContentView(R.layout.activity_login)

        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)

        loginButton.setOnClickListener {
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()
            if (email.isNotEmpty() && password.isNotEmpty()) {
                login(email, password)
            } else {
                Toast.makeText(this, "Veuillez tout remplir", Toast.LENGTH_SHORT).show()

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

    private fun login (email: String, password: String) {
        Log.i("LOGIN", "LANCEMENT DE LA FONCTION")
        lifecycleScope.launch {
            try {
                // Call function API
                val response = RetrofitClient.api.login(email, password)

                // Storage jeton in memory
                AuthManager.setToken(response.token)

                getSharedPreferences("auth", MODE_PRIVATE)
                    .edit {
                        putString("token", response.token)
                    }

                Toast.makeText(
                    this@LoginActivity,
                    "Connexion Reussit",
                    Toast.LENGTH_SHORT
                ).show()

                goToMainActivity()
            } catch (e: HttpException) {
                when (e.code()) {
                    401 -> {
                        Toast.makeText(
                            this@LoginActivity,
                            "Erreur ou mot de passe incorrect",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else ->
                    Toast.makeText(
                        this@LoginActivity,
                        "Server Error: ${e.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    private fun goToMainActivity() {
        val intent = intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}