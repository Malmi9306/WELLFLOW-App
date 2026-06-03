package com.wellflow.app.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wellflow.app.data.model.MoodEntry
import com.wellflow.app.databinding.ItemMoodEntryBinding
import java.text.SimpleDateFormat
import java.util.*

/**
 * RecyclerView Adapter for displaying mood entries
 */
class MoodEntriesAdapter(
    private val onShareClick: (MoodEntry) -> Unit,
    private val onDeleteClick: (MoodEntry) -> Unit
) : ListAdapter<MoodEntry, MoodEntriesAdapter.MoodEntryViewHolder>(MoodDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodEntryViewHolder {
        val binding = ItemMoodEntryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MoodEntryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoodEntryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MoodEntryViewHolder(
        private val binding: ItemMoodEntryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

        fun bind(entry: MoodEntry) {
            binding.tvEmoji.text = entry.emoji
            binding.tvMoodName.text = entry.moodName
            
            val date = Date(entry.timestamp)
            binding.tvDate.text = dateFormat.format(date)
            binding.tvTime.text = timeFormat.format(date)
            
            if (!entry.note.isNullOrEmpty()) {
                binding.tvNote.text = entry.note
                binding.layoutNote.visibility = android.view.View.VISIBLE
            } else {
                binding.layoutNote.visibility = android.view.View.GONE
            }
            
            binding.btnShare.setOnClickListener { onShareClick(entry) }
            binding.btnDelete.setOnClickListener { onDeleteClick(entry) }
        }
    }

    class MoodDiffCallback : DiffUtil.ItemCallback<MoodEntry>() {
        override fun areItemsTheSame(oldItem: MoodEntry, newItem: MoodEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MoodEntry, newItem: MoodEntry): Boolean {
            return oldItem == newItem
        }
    }
}

