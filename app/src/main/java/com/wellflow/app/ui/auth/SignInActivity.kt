package com.wellflow.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.wellflow.app.R
import com.wellflow.app.databinding.ActivitySignInBinding
import com.wellflow.app.ui.main.MainActivity
import com.wellflow.app.data.PreferencesManager

/**
 * Simplified Sign In Activity
 * Handles user authentication using SharedPreferences
 */
class SignInActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignInBinding
    private lateinit var prefsManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        prefsManager = PreferencesManager(this)
        
        setupListeners()
        setupRealTimeValidation()
    }
    
    /**
     * Setup button click listeners
     */
    private fun setupListeners() {
        binding.btnSignIn.setOnClickListener {
            validateAndSignIn()
        }
        
        binding.tvSignUp.setOnClickListener {
            navigateToSignUp()
        }
    }
    
    /**
     * Setup real-time validation as user types
     */
    private fun setupRealTimeValidation() {
        // Email validation
        binding.etEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateEmail(s.toString().trim())
            }
        })
        
        // Password validation
        binding.etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validatePassword(s.toString())
            }
        })
    }
    
    /**
     * Validate email input
     */
    private fun validateEmail(email: String): Boolean {
        return when {
            email.isEmpty() -> {
                binding.tilEmail.error = null
                false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error = getString(R.string.error_invalid_email)
                false
            }
            else -> {
                binding.tilEmail.error = null
                true
            }
        }
    }
    
    /**
     * Validate password input
     */
    private fun validatePassword(password: String): Boolean {
        return when {
            password.isEmpty() -> {
                binding.tilPassword.error = null
                false
            }
            password.length < 6 -> {
                binding.tilPassword.error = getString(R.string.error_short_password)
                false
            }
            else -> {
                binding.tilPassword.error = null
                true
            }
        }
    }
    
    /**
     * Check if all fields are valid
     */
    private fun isFormValid(): Boolean {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        
        return validateEmail(email) && validatePassword(password)
    }
    
    /**
     * Validate input and perform sign in
     */
    private fun validateAndSignIn() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        
        // Clear previous errors
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        
        // Validate all fields
        if (!isFormValid()) {
            return
        }
        
        // Show loading state
        binding.btnSignIn.isEnabled = false
        binding.btnSignIn.text = getString(R.string.signing_in)
        
        // Simulate network delay (in real app, this would be an API call)
        binding.root.postDelayed({
            // Check if user exists and password matches
            val user = prefsManager.getUserByEmail(email)
            if (user == null) {
                binding.tilEmail.error = getString(R.string.error_no_account)
                binding.btnSignIn.isEnabled = true
                binding.btnSignIn.text = getString(R.string.sign_in)
                return@postDelayed
            }
            
            if (user.password != password) {
                binding.tilPassword.error = getString(R.string.error_invalid_credentials)
                binding.btnSignIn.isEnabled = true
                binding.btnSignIn.text = getString(R.string.sign_in)
                return@postDelayed
            }
            
            // Set as current user and mark as logged in
            prefsManager.currentUserEmail = email
            prefsManager.isLoggedIn = true
            
            Toast.makeText(this, "Welcome back, ${user.name}!", Toast.LENGTH_SHORT).show()
            
            navigateToMain()
        }, 1500) // 1.5 second delay to show loading state
    }
    
    /**
     * Navigate to Sign Up screen
     */
    private fun navigateToSignUp() {
        val intent = Intent(this, SignUpActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
    
    /**
     * Navigate to Main Activity
     */
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}