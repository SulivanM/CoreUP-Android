package com.cipecma.coreup

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.cipecma.coreup.auth.AuthManager
import com.cipecma.coreup.databinding.ActivityMainBinding
import com.cipecma.coreup.network.RetrofitClient
import com.cipecma.coreup.util.AlertUtils
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!AuthManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.appBarMain.toolbar)

        fetchUserInfo()

        val navHostFragment =
            (supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main) as NavHostFragment?)!!
        val navController = navHostFragment.navController

        // Navigation configuration (Drawer + Top Level Destinations)
        val topLevelDestinations = setOf(
            R.id.nav_home, R.id.nav_exercices, R.id.nav_muscles, R.id.nav_categories
        )

        appBarConfiguration = AppBarConfiguration(topLevelDestinations, binding.drawerLayout)
        setupActionBarWithNavController(navController, appBarConfiguration)

        // Setup Sidebar (Drawer) if it exists in current layout
        binding.navView?.let { navView ->
            navView.setupWithNavController(navController)
            navView.setNavigationItemSelectedListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.nav_logout -> {
                        binding.drawerLayout?.closeDrawers()
                        confirmLogout()
                        true
                    }
                    else -> {
                        val handled = androidx.navigation.ui.NavigationUI.onNavDestinationSelected(menuItem, navController)
                        if (handled) binding.drawerLayout?.closeDrawers()
                        handled
                    }
                }
            }
        }

        // Setup Bottom Navigation
        binding.appBarMain.contentMain.bottomNavView.setupWithNavController(navController)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Option menu removed as requested
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return super.onOptionsItemSelected(item)
    }

    private fun confirmLogout() {
        AlertUtils.showConfirmation(
            context = this,
            title = "Déconnexion",
            message = "Êtes-vous sûr de vouloir vous déconnecter de votre compte CoreUP ?",
            positiveButtonText = "Se déconnecter",
            negativeButtonText = "Rester",
            isDestructive = true
        ) {
            logout()
        }
    }

    private fun logout() {
        AuthManager.clearToken()
        getSharedPreferences("auth", MODE_PRIVATE).edit { clear() }
        
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    @SuppressLint("SetTextI18n")
    private fun fetchUserInfo() {
        val navView = binding.navView ?: return
        val headerView = navView.getHeaderView(0)
        val nameText = headerView.findViewById<TextView>(R.id.nav_header_name)
        val emailText = headerView.findViewById<TextView>(R.id.nav_header_email)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getUserInfo()
                val user = response.user
                nameText?.text = "${user.firstName} ${user.lastName}"
                emailText?.text = user.email
            } catch (e: Exception) {
                Log.e("MainActivity", "Error fetching user info", e)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}
