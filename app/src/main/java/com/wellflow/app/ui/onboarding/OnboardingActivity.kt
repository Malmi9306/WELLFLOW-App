package com.wellflow.app.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.wellflow.app.R
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.databinding.ActivityOnboardingBinding
import com.wellflow.app.ui.auth.SignInActivity
import com.wellflow.app.ui.main.MainActivity

/**
 * Modern Onboarding Activity with ViewPager2
 * Shows 5 modern onboarding screens to introduce app features
 */
class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var prefsManager: PreferencesManager
    private lateinit var adapter: OnboardingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        prefsManager = PreferencesManager(this)
        
        setupViewPager()
        setupListeners()
    }
    
    /**
     * Setup ViewPager2 with modern onboarding pages
     */
    private fun setupViewPager() {
        // Use the predefined modern onboarding pages
        val pages = OnboardingPages.pages
        
        adapter = OnboardingAdapter(pages)
        binding.viewPager.adapter = adapter
        binding.dotsIndicator.attachTo(binding.viewPager)
        
        // Page change callback to update UI
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateButtonsForPage(position)
            }
        })
        
        updateButtonsForPage(0)
    }
    
    /**
     * Update button visibility and text based on current page
     */
    private fun updateButtonsForPage(position: Int) {
        val isLastPage = position == adapter.itemCount - 1
        
        binding.btnNext.text = if (isLastPage) {
            "Get Started"
        } else {
            "Next"
        }
        
        binding.btnSkip.visibility = if (isLastPage) View.GONE else View.VISIBLE
    }
    
    /**
     * Setup button click listeners
     */
    private fun setupListeners() {
        binding.btnNext.setOnClickListener {
            val currentItem = binding.viewPager.currentItem
            
            if (currentItem < adapter.itemCount - 1) {
                // Go to next page
                binding.viewPager.currentItem = currentItem + 1
            } else {
                // Complete onboarding
                completeOnboarding()
            }
        }
        
        binding.btnSkip.setOnClickListener {
            completeOnboarding()
        }
    }
    
    /**
     * Mark onboarding as completed and navigate to appropriate screen
     */
    private fun completeOnboarding() {
        prefsManager.isOnboardingCompleted = true
        
        // Check if user is already logged in (e.g., after registration)
        val intent = if (prefsManager.isLoggedIn) {
            Intent(this, MainActivity::class.java)
        } else {
            Intent(this, SignInActivity::class.java)
        }
        
        startActivity(intent)
        finish()
        
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}

