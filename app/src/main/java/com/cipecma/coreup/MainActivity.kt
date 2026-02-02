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
import com.google.android.material.navigation.NavigationView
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

        binding.navView?.let {
            appBarConfiguration = AppBarConfiguration(
                setOf(
                    R.id.nav_home, R.id.nav_exercices, R.id.nav_muscles, R.id.nav_categories
                ),
                binding.drawerLayout
            )
            setupActionBarWithNavController(navController, appBarConfiguration)
            it.setupWithNavController(navController)
            
            // Handle Logout item click in drawer
            it.setNavigationItemSelectedListener { menuItem ->
                if (menuItem.itemId == R.id.nav_logout) {
                    logout()
                    true
                } else {
                    // Let NavController handle other items
                    val handled = androidx.navigation.ui.NavigationUI.onNavDestinationSelected(menuItem, navController)
                    if (handled) binding.drawerLayout?.closeDrawers()
                    handled
                }
            }
        }

        binding.appBarMain.contentMain.bottomNavView.let {
            appBarConfiguration = AppBarConfiguration(
                setOf(
                    R.id.nav_home, R.id.nav_exercices, R.id.nav_muscles, R.id.nav_categories
                )
            )
            setupActionBarWithNavController(navController, appBarConfiguration)
            it.setupWithNavController(navController)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val result = super.onCreateOptionsMenu(menu)
        val navView: NavigationView? = findViewById(R.id.nav_view)
        if (navView == null) {
            menuInflater.inflate(R.menu.overflow, menu)
        }
        return result
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_logout -> {
                logout()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun logout() {
        AuthManager.clearToken()
        getSharedPreferences("auth", MODE_PRIVATE).edit { clear() }
        startActivity(Intent(this, LoginActivity::class.java))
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
                nameText?.text = "${user.first_name} ${user.last_name}"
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