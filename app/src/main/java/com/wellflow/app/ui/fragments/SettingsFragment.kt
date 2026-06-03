package com.wellflow.app.ui.fragments

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.wellflow.app.R
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.databinding.FragmentSettingsBinding
import com.wellflow.app.ui.auth.SignInActivity

/**
 * Settings Fragment
 * Manages app settings and user account
 * Features: User profile, app info, logout
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var prefsManager: PreferencesManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        prefsManager = PreferencesManager(requireContext())
        
        loadUserInfo()
        loadStats()
        setupListeners()
    }
    
    /**
     * Load and display user information
     */
    private fun loadUserInfo() {
        val user = prefsManager.getCurrentUser()
        if (user != null) {
            binding.tvUserName.text = user.name
            binding.tvUserEmail.text = user.email
            
            // Set initials for avatar
            val initials = user.name.split(" ")
                .mapNotNull { word -> word.firstOrNull()?.toString() }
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
     * Load and display user statistics
     */
    private fun loadStats() {
        // Total habits count
        val habitsCount = prefsManager.getHabits().size
        binding.tvHabitCount.text = habitsCount.toString()
        
        // Total moods count
        val moodsCount = prefsManager.getMoodEntries().size
        binding.tvMoodCount.text = moodsCount.toString()
        
        // Calculate streak (days with any activity)
        val habitLogs = prefsManager.getHabitLogs()
        val moodEntries = prefsManager.getMoodEntries()
        
        val activeDays = (habitLogs.map { it.date } + moodEntries.map { 
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(java.util.Date(it.timestamp))
        }).distinct().size
        
        binding.tvStreakCount.text = activeDays.toString()
    }
    
    /**
     * Setup click listeners
     */
    private fun setupListeners() {
        // Account section
        binding.cardAccount.setOnClickListener {
            navigateToAccount()
        }
        
        // Notifications section
        binding.cardNotifications.setOnClickListener {
            Toast.makeText(requireContext(), "Notification settings coming soon", Toast.LENGTH_SHORT).show()
        }
        
        // Theme section
        binding.cardTheme.setOnClickListener {
            Toast.makeText(requireContext(), "Theme settings coming soon", Toast.LENGTH_SHORT).show()
        }
        
        // About section
        binding.cardAbout.setOnClickListener {
            showAboutDialog()
        }
        
        // Logout button
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }
    
    /**
     * Navigate to Account Activity
     */
    private fun navigateToAccount() {
        val intent = Intent(requireContext(), com.wellflow.app.ui.account.AccountActivity::class.java)
        startActivity(intent)
    }
    
    /**
     * Show about dialog
     */
    private fun showAboutDialog() {
        AlertDialog.Builder(requireContext(), R.style.DialogTheme)
            .setTitle(R.string.about)
            .setMessage(buildString {
                append("WellFlow\n")
                append("Version ${getString(R.string.version_name)}\n\n")
                append("Your daily wellness companion for tracking habits, ")
                append("logging moods, and staying hydrated.\n\n")
                append("Developed as part of Android Development coursework.")
            })
            .setPositiveButton(R.string.ok, null)
            .show()
    }
    
    /**
     * Show logout confirmation dialog
     */
    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext(), R.style.DialogTheme)
            .setTitle(R.string.logout)
            .setMessage(R.string.logout_confirm)
            .setPositiveButton(R.string.yes) { _, _ ->
                performLogout()
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }
    
    /**
     * Perform logout and navigate to sign in
     */
    private fun performLogout() {
        prefsManager.logout()
        
        val intent = Intent(requireContext(), SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

