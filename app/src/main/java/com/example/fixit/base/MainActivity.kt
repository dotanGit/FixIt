package com.example.fixit.base

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.NavOptions
import androidx.navigation.ui.NavigationUI
import com.example.fixit.R
import com.example.fixit.databinding.ActivityMainBinding
import com.example.fixit.data.models.Model

class MainActivity : AppCompatActivity() {

    private var binding: ActivityMainBinding? = null
    private var navController: NavController? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setupTopBar()
        checkAuthState()
    }

    private fun checkAuthState() {
        // Check if user is logged in
        val isLoggedIn = Model.shared.isUserLoggedIn()
        val currentDest = navController?.currentDestination?.id

        if (!isLoggedIn) {
            // User not logged in - navigate to login if not already there
            if (currentDest != R.id.loginFragment && currentDest != R.id.registerFragment) {
                navController?.navigate(R.id.loginFragment)
            }
        } else {
            // User is logged in - navigate to feed if on auth screens
            if (currentDest == R.id.loginFragment || currentDest == R.id.registerFragment) {
                navController?.navigate(R.id.postFeedFragment)
            }
        }
    }

    private fun setupTopBar(){
        val navHost = supportFragmentManager.findFragmentById(R.id.mainNavHost) as? NavHostFragment
        navController = navHost?.navController

        navController?.let {
            NavigationUI.setupActionBarWithNavController(this,it)
            it.addOnDestinationChangedListener { _, destination, _ ->
                invalidateOptionsMenu()

                // Hide back button on feed page and auth screens
                val shouldShowBackButton = when (destination.id) {
                    R.id.postFeedFragment,
                    R.id.loginFragment,
                    R.id.registerFragment -> false
                    else -> true
                }
                supportActionBar?.setDisplayHomeAsUpEnabled(shouldShowBackButton)
            }
        }

    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        super.onCreateOptionsMenu(menu)
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val addItem = menu.findItem(R.id.main_menu_add)
        val userInfoItem = menu.findItem(R.id.main_menu_user_info)
        val logoutItem = menu.findItem(R.id.main_menu_logout)
        val destId = navController?.currentDestination?.id

        // Check if we're on auth screens
        val isAuthScreen = destId == R.id.loginFragment || destId == R.id.registerFragment

        // Show "New Post" only on feed screen (postFeedFragment)
        addItem?.isVisible = destId == R.id.postFeedFragment && !isAuthScreen

        // Show "User Info" on all screens when logged in (except auth screens and when already on user detail/edit screens)
        userInfoItem?.isVisible = Model.shared.isUserLoggedIn() && !isAuthScreen &&
                destId != R.id.userDetailFragment && destId != R.id.editUserFragment

        // Show "Logout" on all screens when logged in (except auth screens)
        logoutItem?.isVisible = Model.shared.isUserLoggedIn() && !isAuthScreen

        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                navController?.popBackStack()
                return true
            }
            R.id.main_menu_add -> {
                // Navigate to AddPostFragment (New Post)
                navController?.navigate(R.id.action_global_addPostFragment)
                return true
            }
            R.id.main_menu_user_info -> {
                // Navigate to UserDetailFragment (User Info)
                navController?.navigate(R.id.action_global_userDetailFragment)
                return true
            }
            R.id.main_menu_logout -> {
                handleLogout()
                return true
            }
            else -> {
                return super.onOptionsItemSelected(item)
            }
        }
    }

    private fun handleLogout() {
        // Logout from Firebase
        Model.shared.logout()

        // Navigate to login and clear the entire back stack
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.navigation, true)
            .build()
        navController?.navigate(R.id.loginFragment, null, navOptions)
    }
}