package com.wellflow.app.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.wellflow.app.R
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.data.model.Habit
import com.wellflow.app.data.model.HabitLog
import com.wellflow.app.databinding.FragmentHabitsBinding
import com.wellflow.app.ui.adapters.HabitsAdapter
import java.text.SimpleDateFormat
import java.util.*

/**
 * Habits Fragment
 * Displays and manages daily wellness habits
 * Features: Add, Edit, Delete habits and track daily progress
 */
class HabitsFragment : Fragment() {

    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var prefsManager: PreferencesManager
    private lateinit var adapter: HabitsAdapter
    private val today = HabitLog.getTodayDate()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        prefsManager = PreferencesManager(requireContext())
        
        setupRecyclerView()
        setupListeners()
        loadHabits()
        updateProgress()
    }
    
    /**
     * Setup RecyclerView with adapter
     */
    private fun setupRecyclerView() {
        adapter = HabitsAdapter(
            onHabitClick = { habit -> showEditHabitDialog(habit) },
            onCompleteClick = { habit -> toggleHabitCompletion(habit) },
            onDeleteClick = { habit -> showDeleteConfirmation(habit) }
        )
        
        binding.recyclerViewHabits.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewHabits.adapter = adapter
    }
    
    /**
     * Setup button listeners
     */
    private fun setupListeners() {
        binding.fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }
    
    /**
     * Load habits from SharedPreferences and update UI
     */
    private fun loadHabits() {
        val habits = prefsManager.getHabits()
        
        if (habits.isEmpty()) {
            binding.recyclerViewHabits.visibility = View.GONE
            binding.tvEmptyState.visibility = View.VISIBLE
        } else {
            binding.recyclerViewHabits.visibility = View.VISIBLE
            binding.tvEmptyState.visibility = View.GONE
            
            // Add completion info to habits
            val habitsWithProgress = habits.map { habit ->
                val log = prefsManager.getHabitLogForHabitAndDate(habit.id, today)
                HabitWithProgress(habit, log?.count ?: 0)
            }
            
            adapter.submitList(habitsWithProgress)
        }
    }
    
    /**
     * Update today's progress percentage
     */
    private fun updateProgress() {
        val habits = prefsManager.getHabits()
        
        if (habits.isEmpty()) {
            binding.tvProgress.text = "0%"
            // Update modern progress bar fill
            val layoutParams = binding.progressBarFill.layoutParams
            layoutParams.width = 0
            binding.progressBarFill.layoutParams = layoutParams
            return
        }
        
        var totalTarget = 0
        var totalCompleted = 0
        
        habits.forEach { habit ->
            totalTarget += habit.targetPerDay
            val log = prefsManager.getHabitLogForHabitAndDate(habit.id, today)
            totalCompleted += minOf(log?.count ?: 0, habit.targetPerDay)
        }
        
        val percentage = if (totalTarget > 0) {
            (totalCompleted * 100) / totalTarget
        } else 0
        
        binding.tvProgress.text = "$percentage%"
        
        // Update modern progress bar fill with animation
        val layoutParams = binding.progressBarFill.layoutParams
        val parentWidth = binding.progressBarFill.parent as View
        layoutParams.width = (parentWidth.width * percentage / 100)
        binding.progressBarFill.layoutParams = layoutParams
        
        // Update widget
        updateWidget()
    }
    
    /**
     * Show dialog to add a new habit
     */
    private fun showAddHabitDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_habit, null)
        val etName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etDescription = dialogView.findViewById<EditText>(R.id.etHabitDescription)
        val etTarget = dialogView.findViewById<EditText>(R.id.etHabitTarget)
        
        // Set default target
        etTarget.setText("1")
        
        AlertDialog.Builder(requireContext(), R.style.DialogTheme)
            .setTitle(R.string.add_habit)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = etName.text.toString().trim()
                val description = etDescription.text.toString().trim()
                val target = etTarget.text.toString().toIntOrNull() ?: 1
                
                if (name.isNotEmpty()) {
                    val habit = Habit(
                        name = name,
                        description = description,
                        targetCount = target
                    )
                    prefsManager.saveHabit(habit)
                    loadHabits()
                    updateProgress()
                    Toast.makeText(requireContext(), "Habit added!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    
    /**
     * Show dialog to edit existing habit
     */
    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_habit, null)
        val etName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etDescription = dialogView.findViewById<EditText>(R.id.etHabitDescription)
        val etTarget = dialogView.findViewById<EditText>(R.id.etHabitTarget)
        
        // Pre-fill with current values
        etName.setText(habit.name)
        etDescription.setText(habit.description)
        etTarget.setText(habit.targetPerDay.toString())
        
        AlertDialog.Builder(requireContext(), R.style.DialogTheme)
            .setTitle(R.string.edit_habit)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = etName.text.toString().trim()
                val description = etDescription.text.toString().trim()
                val target = etTarget.text.toString().toIntOrNull() ?: 1
                
                if (name.isNotEmpty()) {
                    val updatedHabit = habit.copy(
                        name = name,
                        description = description,
                        targetCount = target
                    )
                    prefsManager.saveHabit(updatedHabit)
                    loadHabits()
                    updateProgress()
                    Toast.makeText(requireContext(), "Habit updated!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    
    /**
     * Show delete confirmation dialog
     */
    private fun showDeleteConfirmation(habit: Habit) {
        AlertDialog.Builder(requireContext(), R.style.DialogTheme)
            .setTitle(R.string.delete_habit)
            .setMessage("Are you sure you want to delete '${habit.name}'?")
            .setPositiveButton(R.string.delete) { _, _ ->
                prefsManager.deleteHabit(habit.id)
                loadHabits()
                updateProgress()
                Toast.makeText(requireContext(), "Habit deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    
    /**
     * Toggle habit completion for today
     */
    private fun toggleHabitCompletion(habit: Habit) {
        val currentLog = prefsManager.getHabitLogForHabitAndDate(habit.id, today)
        val currentCount = currentLog?.count ?: 0
        val newCount = if (currentCount < habit.targetPerDay) currentCount + 1 else 0
        
        val log = HabitLog(
            habitId = habit.id,
            date = today,
            count = newCount
        )
        
        prefsManager.saveHabitLog(log)
        loadHabits()
        updateProgress()
    }
    
    /**
     * Update home screen widget (if exists)
     */
    private fun updateWidget() {
        com.wellflow.app.widget.HabitWidgetProvider.updateAllWidgets(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

/**
 * Data class to hold habit with its progress
 */
data class HabitWithProgress(
    val habit: Habit,
    val completedToday: Int
)

