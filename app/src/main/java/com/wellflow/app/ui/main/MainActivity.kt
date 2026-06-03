package com.wellflow.app.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.navigation.NavigationBarView
import com.wellflow.app.R
import com.wellflow.app.databinding.ActivityMainBinding
import com.wellflow.app.ui.fragments.HabitsFragment
import com.wellflow.app.ui.fragments.HydrationFragment
import com.wellflow.app.ui.fragments.MoodFragment
import com.wellflow.app.ui.fragments.SettingsFragment

/**
 * Main Activity with Bottom Navigation
 * Hosts four main fragments: Habits, Mood, Hydration, Settings
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupBottomNavigation()
        
        // Load default fragment if first creation
        if (savedInstanceState == null) {
            loadFragment(HabitsFragment())
        }
    }
    
    /**
     * Setup bottom navigation with fragment switching
     */
    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(
            NavigationBarView.OnItemSelectedListener { item ->
                val fragment = when (item.itemId) {
                    R.id.nav_habits -> HabitsFragment()
                    R.id.nav_mood -> MoodFragment()
                    R.id.nav_hydration -> HydrationFragment()
                    R.id.nav_settings -> SettingsFragment()
                    else -> return@OnItemSelectedListener false
                }
                
                loadFragment(fragment)
                true
            }
        )
    }
    
    /**
     * Load a fragment into the container
     */
    private fun loadFragment(fragment: Fragment) {
        if (currentFragment?.javaClass == fragment.javaClass) {
            return // Already showing this fragment
        }
        
        currentFragment = fragment
        
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
    
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Save selected navigation item
        outState.putInt("selected_item", binding.bottomNavigation.selectedItemId)
    }
    
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        // Restore selected navigation item
        val selectedItem = savedInstanceState.getInt("selected_item", R.id.nav_habits)
        binding.bottomNavigation.selectedItemId = selectedItem
    }
}

