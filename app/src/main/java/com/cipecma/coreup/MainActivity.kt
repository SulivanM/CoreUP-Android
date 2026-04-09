package com.cipecma.coreup

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.edit
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.cipecma.coreup.auth.AuthManager
import com.cipecma.coreup.databinding.ActivityMainBinding
import com.cipecma.coreup.ui.main.MainViewModel
import com.cipecma.coreup.ui.base.BaseActivity
import com.cipecma.coreup.ui.base.BaseViewModel
import com.cipecma.coreup.util.AlertUtils
import com.cipecma.coreup.util.Resource

class MainActivity : BaseActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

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

        setupNavigation()
        setupObservers()
        
        viewModel.fetchUserInfo()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main) as NavHostFragment
        val navController = navHostFragment.navController

        val topLevelDestinations = setOf(R.id.nav_home, R.id.nav_exercices, R.id.nav_amis, R.id.nav_categories)
        appBarConfiguration = AppBarConfiguration(topLevelDestinations, binding.drawerLayout)
        setupActionBarWithNavController(navController, appBarConfiguration)

        binding.navView?.let { navView ->
            navView.setupWithNavController(navController)
            
            val darkModeItem = navView.menu.findItem(R.id.nav_dark_mode)
            val darkModeSwitch = darkModeItem.actionView?.findViewById<SwitchCompat>(R.id.drawer_switch)
            val isDark = getSharedPreferences("settings", MODE_PRIVATE).getBoolean("dark_mode", true)
            darkModeSwitch?.isChecked = isDark

            navView.setNavigationItemSelectedListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.nav_logout -> {
                        binding.drawerLayout?.closeDrawers()
                        confirmLogout()
                        true
                    }
                    R.id.nav_dark_mode -> {
                        val newDark = !(darkModeSwitch?.isChecked ?: true)
                        getSharedPreferences("settings", MODE_PRIVATE).edit { putBoolean("dark_mode", newDark) }
                        darkModeSwitch?.isChecked = newDark
                        applyTheme()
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
        binding.appBarMain.contentMain.bottomNavView.setupWithNavController(navController)
    }

    @SuppressLint("SetTextI18n")
    private fun setupObservers() {
        viewModel.userState.observe(this) { resource ->
            if (resource is Resource.Success) {
                val headerView = binding.navView?.getHeaderView(0)
                headerView?.findViewById<TextView>(R.id.nav_header_name)?.text = "${resource.data.firstName} ${resource.data.lastName}"
                headerView?.findViewById<TextView>(R.id.nav_header_email)?.text = resource.data.email
            }
        }
    }

    private fun confirmLogout() {
        AlertUtils.showConfirmation(this, getString(R.string.dialog_logout_title), getString(R.string.dialog_logout_msg), isDestructive = true) {
            viewModel.logout()
            getSharedPreferences("auth", MODE_PRIVATE).edit { clear() }
            startActivity(Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return findNavController(R.id.nav_host_fragment_content_main).navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}
