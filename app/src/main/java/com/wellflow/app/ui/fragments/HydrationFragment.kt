package com.wellflow.app.ui.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.databinding.FragmentHydrationBinding
import com.wellflow.app.notification.HydrationWorker

/**
 * Hydration Tracker Fragment
 * Tracks daily water intake and manages hydration reminders
 * Features: Water intake tracking, reminder scheduling with WorkManager
 */
class HydrationFragment : Fragment() {

    private var _binding: FragmentHydrationBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var prefsManager: PreferencesManager
    
    // Permission launcher for notifications (Android 13+)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            updateReminderStatus()
        } else {
            Toast.makeText(
                requireContext(),
                "Notification permission is required for reminders",
                Toast.LENGTH_LONG
            ).show()
            binding.switchReminders.isChecked = false
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHydrationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        prefsManager = PreferencesManager(requireContext())
        
        loadSettings()
        setupListeners()
        updateWaterDisplay()
    }
    
    /**
     * Load saved settings from SharedPreferences
     */
    private fun loadSettings() {
        binding.switchReminders.isChecked = prefsManager.isHydrationReminderEnabled
        binding.sliderInterval.value = prefsManager.hydrationIntervalMinutes.toFloat()
        updateIntervalText()
    }
    
    /**
     * Setup UI listeners
     */
    private fun setupListeners() {
        // Quick add 1 glass button
        binding.btnAdd1.setOnClickListener {
            addWaterGlass()
        }
        
        // Add custom glass button
        binding.btnAddGlass.setOnClickListener {
            addWaterGlass()
        }
        
        // Remove glass button  
        binding.btnRemoveGlass.setOnClickListener {
            removeWaterGlass()
        }
        
        // Reminder switch
        binding.switchReminders.setOnCheckedChangeListener { _, isChecked ->
            prefsManager.isHydrationReminderEnabled = isChecked
            updateReminderStatus()
        }
        
        // Interval slider
        binding.sliderInterval.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                prefsManager.hydrationIntervalMinutes = value.toInt()
                updateIntervalText()
                if (prefsManager.isHydrationReminderEnabled) {
                    updateReminderStatus()
                }
            }
        }
        
        // Test notification button
        binding.btnTestNotification.setOnClickListener {
            testNotification()
        }
    }
    
    /**
     * Update water intake display
     */
    private fun updateWaterDisplay() {
        val currentIntake = prefsManager.waterIntakeToday
        val goal = prefsManager.waterGoalGlasses
        
        binding.tvGlassesCount.text = currentIntake.toString()
        binding.tvGoal.text = "/ $goal glasses"
        
        // Update progress
        val percentage = if (goal > 0) {
            minOf((currentIntake * 100) / goal, 100)
        } else 0
        
        binding.progressBarWater.max = 100
        binding.progressBarWater.progress = percentage
        
        // Update progress text with encouraging messages
        val remaining = goal - currentIntake
        binding.tvProgressPercent.text = when {
            currentIntake >= goal -> "🎉 Great job! You've reached your goal!"
            remaining == 1 -> "Almost there! Just 1 more glass to go"
            remaining > 0 -> "Keep going! $remaining more glasses to go"
            else -> "Awesome! You exceeded your goal!"
        }
    }
    
    /**
     * Add a glass of water
     */
    private fun addWaterGlass() {
        prefsManager.waterIntakeToday += 1
        updateWaterDisplay()
        Toast.makeText(requireContext(), "💧 Water logged!", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Remove a glass of water
     */
    private fun removeWaterGlass() {
        if (prefsManager.waterIntakeToday > 0) {
            prefsManager.waterIntakeToday -= 1
            updateWaterDisplay()
        }
    }
    
    /**
     * Update reminder interval text
     */
    private fun updateIntervalText() {
        val minutes = prefsManager.hydrationIntervalMinutes
        val hours = minutes / 60
        val remainingMinutes = minutes % 60
        
        val text = when {
            minutes < 60 -> "$minutes minutes"
            remainingMinutes == 0 -> "$hours hour${if (hours > 1) "s" else ""}"
            else -> "$hours hour${if (hours > 1) "s" else ""} $remainingMinutes min"
        }
        
        binding.tvIntervalValue.text = "Every $text"
    }
    
    /**
     * Update reminder status (schedule or cancel)
     */
    private fun updateReminderStatus() {
        if (prefsManager.isHydrationReminderEnabled) {
            // Check notification permission for Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    return
                }
            }
            
            HydrationWorker.scheduleReminder(requireContext())
            Toast.makeText(
                requireContext(),
                "Hydration reminders enabled",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            HydrationWorker.cancelReminder(requireContext())
            Toast.makeText(
                requireContext(),
                "Hydration reminders disabled",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Test notification immediately
     */
    private fun testNotification() {
        // Check notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Toast.makeText(
                    requireContext(),
                    "Please enable notification permission first",
                    Toast.LENGTH_LONG
                ).show()
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        
        HydrationWorker.testNotification(requireContext())
        Toast.makeText(
            requireContext(),
            "Test notification sent! Check your notification panel.",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

