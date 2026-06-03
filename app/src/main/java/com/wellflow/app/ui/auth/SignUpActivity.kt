package com.wellflow.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.wellflow.app.R
import com.wellflow.app.databinding.ActivitySignUpBinding
import com.wellflow.app.ui.main.MainActivity
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.data.model.User
import com.wellflow.app.data.repository.WellFlowRepository
import kotlinx.coroutines.launch
import java.util.regex.Pattern

/**
 * Simplified Sign Up Activity
 * Handles new user registration
 */
class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding
    private lateinit var prefsManager: PreferencesManager
    private val repository by lazy { WellFlowRepository(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        prefsManager = PreferencesManager(this)
        
        setupListeners()
        setupRealTimeValidation()
    }
    
    /**
     * Setup button click listeners
     */
    private fun setupListeners() {
        binding.btnSignUp.setOnClickListener {
            validateAndSignUp()
        }
        
        binding.tvSignIn.setOnClickListener {
            finish()
        }
    }
    
    /**
     * Setup real-time validation as user types
     */
    private fun setupRealTimeValidation() {
        // Name validation
        binding.etName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateName(s.toString().trim())
            }
        })
        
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
                // Also validate confirm password if it has content
                if (binding.etConfirmPassword.text.toString().isNotEmpty()) {
                    validateConfirmPassword(s.toString(), binding.etConfirmPassword.text.toString())
                }
            }
        })
        
        // Confirm password validation
        binding.etConfirmPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateConfirmPassword(binding.etPassword.text.toString(), s.toString())
            }
        })
    }
    
    /**
     * Validate name input
     */
    private fun validateName(name: String): Boolean {
        return when {
            name.isEmpty() -> {
                binding.tilName.error = null
                false
            }
            else -> {
                binding.tilName.error = null
                true
            }
        }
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
            password.length < 8 -> {
                binding.tilPassword.error = getString(R.string.error_short_password)
                false
            }
            !password.matches(Regex(".*[A-Z].*")) -> {
                binding.tilPassword.error = getString(R.string.error_password_uppercase)
                false
            }
            !password.matches(Regex(".*[a-z].*")) -> {
                binding.tilPassword.error = getString(R.string.error_password_lowercase)
                false
            }
            !password.matches(Regex(".*\\d.*")) -> {
                binding.tilPassword.error = getString(R.string.error_password_number)
                false
            }
            !password.matches(Regex(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) -> {
                binding.tilPassword.error = getString(R.string.error_password_special)
                false
            }
            else -> {
                binding.tilPassword.error = null
                true
            }
        }
    }
    
    /**
     * Validate confirm password input
     */
    private fun validateConfirmPassword(password: String, confirmPassword: String): Boolean {
        return when {
            confirmPassword.isEmpty() -> {
                binding.tilConfirmPassword.error = null
                false
            }
            password != confirmPassword -> {
                binding.tilConfirmPassword.error = getString(R.string.error_password_mismatch)
                false
            }
            else -> {
                binding.tilConfirmPassword.error = null
                true
            }
        }
    }
    
    /**
     * Check if all fields are valid
     */
    private fun isFormValid(): Boolean {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()
        
        return validateName(name) && 
               validateEmail(email) && 
               validatePassword(password) && 
               validateConfirmPassword(password, confirmPassword)
    }
    
    /**
     * Validate input and perform sign up
     */
    private fun validateAndSignUp() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()
        
        // Clear previous errors
        binding.tilName.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null
        
        // Validate all fields
        if (!isFormValid()) {
            return
        }
        
        // Check if user already exists
        val existingUser = prefsManager.getUserByEmail(email)
        if (existingUser != null) {
            binding.tilEmail.error = getString(R.string.error_email_exists)
            return
        }
        
        // Show loading state
        binding.btnSignUp.isEnabled = false
        binding.btnSignUp.text = getString(R.string.creating_account)
        
        // Simulate network delay (in real app, this would be an API call)
        binding.root.postDelayed({
            // Create new user
            val newUser = User(
                email = email,
                name = name,
                password = password // In production, hash this password
            )
            
            // Save user to preferences
            prefsManager.saveUser(newUser)
            
            // Also persist user in Room database
            lifecycleScope.launch {
                try {
                    repository.upsertUser(newUser)
                } catch (_: Exception) { }
            }
            
            // Set as current user and mark as logged in
            prefsManager.currentUserEmail = email
            prefsManager.isLoggedIn = true
            
            Toast.makeText(this, "Account created successfully! Welcome, $name!", Toast.LENGTH_SHORT).show()
            
            navigateToMain()
        }, 1500) // 1.5 second delay to show loading state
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