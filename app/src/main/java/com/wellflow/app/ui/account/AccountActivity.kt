package com.wellflow.app.ui.account

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.wellflow.app.R
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.data.model.User
import com.wellflow.app.databinding.ActivityAccountBinding
import androidx.lifecycle.lifecycleScope
import com.wellflow.app.data.repository.WellFlowRepository
import kotlinx.coroutines.launch

/**
 * Account Activity
 * Allows users to view and edit their account information
 * Features: Profile editing, password change, account stats
 */
class AccountActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAccountBinding
    private lateinit var prefsManager: PreferencesManager
    private var currentUser: User? = null
    private val repository by lazy { WellFlowRepository(this) }
    
    // Image picker launcher
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            updateProfilePhoto(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        prefsManager = PreferencesManager(this)
        
        setupToolbar()
        loadUserData()
        setupListeners()
        loadAccountStats()
    }
    
    /**
     * Setup toolbar with back button
     */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "Account Settings"
        }
    }
    
    /**
     * Load current user data and display
     */
    private fun loadUserData() {
        currentUser = prefsManager.getCurrentUser()
        
        currentUser?.let { user ->
            binding.tvUserName.text = user.name
            binding.tvUserEmail.text = user.email
            
            // Set initials for avatar
            val initials = user.name.split(" ")
                .mapNotNull { it.firstOrNull()?.toString() }
                .take(2)
                .joinToString("")
                .uppercase()
            binding.tvUserInitials.text = initials
            
            // Load profile photo if exists
            if (user.photoUri.isNotEmpty()) {
                try {
                    val uri = Uri.parse(user.photoUri)
                    Glide.with(this)
                        .load(uri)
                        .circleCrop()
                        .into(binding.ivProfilePhoto)
                    binding.ivProfilePhoto.visibility = View.VISIBLE
                    binding.tvUserInitials.visibility = View.GONE
                } catch (e: Exception) {
                    // If photo loading fails, show initials
                    binding.ivProfilePhoto.visibility = View.GONE
                    binding.tvUserInitials.visibility = View.VISIBLE
                }
            } else {
                binding.ivProfilePhoto.visibility = View.GONE
                binding.tvUserInitials.visibility = View.VISIBLE
            }
        }
    }
    
    /**
     * Setup click listeners for all buttons
     */
    private fun setupListeners() {
        binding.fabEditPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
        
        binding.btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }
        
        binding.btnChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }
        
        binding.btnDeleteAccount.setOnClickListener {
            showDeleteAccountConfirmation()
        }
    }
    
    /**
     * Update profile photo
     */
    private fun updateProfilePhoto(uri: Uri) {
        currentUser?.let { user ->
            // Take persistable URI permission
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                // If persistable permission fails, continue anyway
            }
            
            // Update user with new photo URI
            val updatedUser = user.copy(photoUri = uri.toString())
            prefsManager.saveUser(updatedUser)
            currentUser = updatedUser

            // Persist to Room (name/email/avatar)
            lifecycleScope.launch {
                try { repository.upsertUser(updatedUser) } catch (_: Exception) { }
            }
            
            // Display the photo
            Glide.with(this)
                .load(uri)
                .circleCrop()
                .into(binding.ivProfilePhoto)
            binding.ivProfilePhoto.visibility = View.VISIBLE
            binding.tvUserInitials.visibility = View.GONE
            
            Toast.makeText(this, "Profile photo updated!", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * Load and display account statistics
     */
    private fun loadAccountStats() {
        // Total habits
        val totalHabits = prefsManager.getHabits().size
        binding.tvTotalHabits.text = totalHabits.toString()
        
        // Total mood entries
        val totalMoods = prefsManager.getMoodEntries().size
        binding.tvTotalMoods.text = totalMoods.toString()
        
        // Days active (rough calculation based on habit logs)
        val habitLogs = prefsManager.getHabitLogs()
        val uniqueDays = habitLogs.map { it.date }.distinct().size
        binding.tvDaysActive.text = uniqueDays.toString()
        
        // Account created date
        currentUser?.let {
            binding.tvMemberSince.text = "Member since ${getFormattedDate()}"
        }
    }
    
    /**
     * Get formatted account creation date
     */
    private fun getFormattedDate(): String {
        val currentDate = java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault())
            .format(java.util.Date())
        return currentDate
    }
    
    /**
     * Show edit profile dialog
     */
    private fun showEditProfileDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_profile, null)
        val etName = dialogView.findViewById<EditText>(R.id.etName)
        
        // Pre-fill current name
        etName.setText(currentUser?.name)
        
        AlertDialog.Builder(this, R.style.DialogTheme)
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newName = etName.text.toString().trim()
                
                if (newName.isEmpty()) {
                    Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                if (newName.length < 2) {
                    Toast.makeText(this, "Name must be at least 2 characters", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                updateUserName(newName)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Update user name
     */
    private fun updateUserName(newName: String) {
        currentUser?.let { user ->
            val updatedUser = user.copy(name = newName)
            prefsManager.saveUser(updatedUser)
            // Persist to Room
            lifecycleScope.launch {
                try { repository.upsertUser(updatedUser) } catch (_: Exception) { }
            }
            
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
            loadUserData()
        }
    }
    
    /**
     * Show change password dialog
     */
    private fun showChangePasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_change_password, null)
        val etCurrentPassword = dialogView.findViewById<EditText>(R.id.etCurrentPassword)
        val etNewPassword = dialogView.findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = dialogView.findViewById<EditText>(R.id.etConfirmPassword)
        
        AlertDialog.Builder(this, R.style.DialogTheme)
            .setTitle("Change Password")
            .setView(dialogView)
            .setPositiveButton("Change") { _, _ ->
                val currentPassword = etCurrentPassword.text.toString()
                val newPassword = etNewPassword.text.toString()
                val confirmPassword = etConfirmPassword.text.toString()
                
                validateAndChangePassword(currentPassword, newPassword, confirmPassword)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Validate and change password
     */
    private fun validateAndChangePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ) {
        currentUser?.let { user ->
            // Validate current password
            if (currentPassword != user.password) {
                Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show()
                return
            }
            
            // Validate new password
            if (newPassword.isEmpty()) {
                Toast.makeText(this, "New password cannot be empty", Toast.LENGTH_SHORT).show()
                return
            }
            
            if (newPassword.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return
            }
            
            if (newPassword != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return
            }
            
            if (newPassword == currentPassword) {
                Toast.makeText(this, "New password must be different", Toast.LENGTH_SHORT).show()
                return
            }
            
            // Update password
            val updatedUser = user.copy(password = newPassword)
            prefsManager.saveUser(updatedUser)
            currentUser = updatedUser
            
            Toast.makeText(this, "Password changed successfully!", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * Show delete account confirmation
     */
    private fun showDeleteAccountConfirmation() {
        AlertDialog.Builder(this, R.style.DialogTheme)
            .setTitle("Delete Account")
            .setMessage("Are you sure you want to delete your account? This action cannot be undone.\n\nAll your habits, mood entries, and data will be permanently deleted.")
            .setPositiveButton("Delete") { _, _ ->
                showFinalDeleteConfirmation()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Show final delete confirmation with password
     */
    private fun showFinalDeleteConfirmation() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_confirm_password, null)
        val etPassword = dialogView.findViewById<EditText>(R.id.etPassword)
        
        AlertDialog.Builder(this, R.style.DialogTheme)
            .setTitle("Confirm Account Deletion")
            .setMessage("Enter your password to confirm deletion:")
            .setView(dialogView)
            .setPositiveButton("Delete Forever") { _, _ ->
                val password = etPassword.text.toString()
                
                if (password == currentUser?.password) {
                    deleteAccount()
                } else {
                    Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Delete user account and all data
     */
    private fun deleteAccount() {
        currentUser?.let { user ->
            // Get all users
            val users = prefsManager.getUsers().toMutableList()
            
            // Remove current user
            users.removeAll { it.email == user.email }
            
            // Clear all user data
            prefsManager.clearAllData()
            
            // Save remaining users
            users.forEach { prefsManager.saveUser(it) }

            // Also remove from Room
            lifecycleScope.launch {
                try { repository.deleteUserByEmail(user.email) } catch (_: Exception) { }
            }
            
            Toast.makeText(this, "Account deleted successfully", Toast.LENGTH_SHORT).show()
            
            // Navigate to sign in
            val intent = android.content.Intent(this, com.wellflow.app.ui.auth.SignInActivity::class.java)
            intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}

