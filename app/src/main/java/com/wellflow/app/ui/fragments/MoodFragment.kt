package com.wellflow.app.ui.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.wellflow.app.R
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.data.model.MoodEntry
import com.wellflow.app.data.model.MoodOption
import com.wellflow.app.databinding.FragmentMoodBinding
import com.wellflow.app.ui.adapters.MoodEntriesAdapter
import com.wellflow.app.ui.adapters.MoodSelectorAdapter
import java.text.SimpleDateFormat
import java.util.*

/**
 * Mood Journal Fragment
 * Allows users to log their mood with emojis and notes
 * Features: Add mood entries, view history, share moods
 */
class MoodFragment : Fragment() {

    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var prefsManager: PreferencesManager
    private lateinit var entriesAdapter: MoodEntriesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        prefsManager = PreferencesManager(requireContext())
        
        setupRecyclerView()
        setupListeners()
        loadMoodEntries()
    }
    
    /**
     * Setup quick mood card click listener
     */
    private fun setupQuickMoodCard() {
        binding.cardQuickMood.setOnClickListener {
            showMoodSelectorDialog()
        }
    }
    
    /**
     * Setup RecyclerView for mood history
     */
    private fun setupRecyclerView() {
        entriesAdapter = MoodEntriesAdapter(
            onShareClick = { entry -> shareMood(entry) },
            onDeleteClick = { entry -> showDeleteConfirmation(entry) }
        )
        
        binding.recyclerViewMoods.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewMoods.adapter = entriesAdapter
    }
    
    /**
     * Setup button listeners
     */
    private fun setupListeners() {
        binding.fabAddMood.setOnClickListener {
            showMoodSelectorDialog()
        }
        
        binding.cardQuickMood.setOnClickListener {
            showMoodSelectorDialog()
        }
    }
    
    /**
     * Load mood entries from SharedPreferences
     */
    private fun loadMoodEntries() {
        val entries = prefsManager.getMoodEntries()
        
        if (entries.isEmpty()) {
            binding.recyclerViewMoods.visibility = View.GONE
            binding.tvEmptyState.visibility = View.VISIBLE
        } else {
            binding.recyclerViewMoods.visibility = View.VISIBLE
            binding.tvEmptyState.visibility = View.GONE
            entriesAdapter.submitList(entries)
        }
    }
    
    /**
     * Show mood selector dialog with emoji options
     */
    private fun showMoodSelectorDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_mood_selector, null)
        val recyclerViewMoods = dialogView.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerViewMoodOptions)
        val btnCancel = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancel)
        val btnContinue = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnContinue)
        
        var selectedMood: MoodOption? = null
        
        val moodAdapter = MoodSelectorAdapter { mood ->
            selectedMood = mood
        }
        
        val moodOptions = MoodOption.getDefaultMoods()
        recyclerViewMoods.layoutManager = GridLayoutManager(requireContext(), 3)
        recyclerViewMoods.adapter = moodAdapter
        moodAdapter.submitList(moodOptions)
        
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        btnContinue.setOnClickListener {
            if (selectedMood != null) {
                dialog.dismiss()
                showAddNoteDialog(selectedMood!!)
            } else {
                Toast.makeText(requireContext(), "Please select a mood", Toast.LENGTH_SHORT).show()
            }
        }
        
        dialog.show()
    }
    
    /**
     * Show dialog to add optional note
     */
    private fun showAddNoteDialog(mood: MoodOption) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_mood_note, null)
        val etNote = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etMoodNote)
        val tvSelectedEmoji = dialogView.findViewById<TextView>(R.id.tvSelectedEmoji)
        val tvSelectedMoodName = dialogView.findViewById<TextView>(R.id.tvSelectedMoodName)
        
        // Set selected mood in dialog
        tvSelectedEmoji.text = mood.emoji
        tvSelectedMoodName.text = mood.name
        
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        
        // Add save button programmatically
        dialog.setButton(AlertDialog.BUTTON_POSITIVE, "Save Mood") { _, _ ->
            val note = etNote.text.toString().trim()
            saveMoodEntry(mood, note)
        }
        
        dialog.setButton(AlertDialog.BUTTON_NEGATIVE, "Cancel") { _, _ ->
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    /**
     * Save mood entry to SharedPreferences
     */
    private fun saveMoodEntry(mood: MoodOption, note: String) {
        val entry = MoodEntry(
            mood = mood.emoji,
            rating = 3, // Default rating
            notes = note
        )
        
        prefsManager.saveMoodEntry(entry)
        loadMoodEntries()
        Toast.makeText(requireContext(), "Mood logged!", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * Share mood using implicit intent
     */
    private fun shareMood(entry: MoodEntry) {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault())
        val formattedDate = dateFormat.format(Date(entry.timestamp))
        
        val shareText = buildString {
            append("${entry.emoji} ${entry.moodName}\n")
            append("$formattedDate\n")
            if (!entry.note.isNullOrEmpty()) {
                append("\n${entry.note}")
            }
            append("\n\nShared from WellFlow")
        }
        
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, "My Mood - ${entry.moodName}")
        }
        
        startActivity(Intent.createChooser(shareIntent, "Share mood via"))
    }
    
    /**
     * Show delete confirmation dialog
     */
    private fun showDeleteConfirmation(entry: MoodEntry) {
        AlertDialog.Builder(requireContext(), R.style.DialogTheme)
            .setTitle(R.string.delete_mood)
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton(R.string.delete) { _, _ ->
                prefsManager.deleteMoodEntry(entry.id)
                loadMoodEntries()
                Toast.makeText(requireContext(), "Mood entry deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

