package com.wellflow.app.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.databinding.ActivitySplashBinding
import com.wellflow.app.ui.auth.SignInActivity
import com.wellflow.app.ui.main.MainActivity
import com.wellflow.app.ui.onboarding.OnboardingActivity

/**
 * Splash Screen Activity
 * Shows app logo and tagline, then navigates to appropriate screen based on app state
 */
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var prefsManager: PreferencesManager
    
    companion object {
        private const val SPLASH_DELAY = 2000L // 2 seconds
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        prefsManager = PreferencesManager(this)
        
        // Navigate after delay
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToNextScreen()
        }, SPLASH_DELAY)
    }
    
    /**
     * Determines next screen based on app state
     * - If onboarding not completed -> Onboarding
     * - If not logged in -> Sign In
     * - Otherwise -> Main App
     */
    private fun navigateToNextScreen() {
        val intent = when {
            !prefsManager.isOnboardingCompleted -> {
                Intent(this, OnboardingActivity::class.java)
            }
            !prefsManager.isLoggedIn -> {
                Intent(this, SignInActivity::class.java)
            }
            else -> {
                Intent(this, MainActivity::class.java)
            }
        }
        
        startActivity(intent)
        finish()
        
        // Smooth transition
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}

