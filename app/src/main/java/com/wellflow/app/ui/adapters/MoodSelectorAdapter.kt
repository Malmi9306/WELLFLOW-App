package com.wellflow.app.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wellflow.app.R
import com.wellflow.app.data.model.MoodOption
import com.wellflow.app.databinding.ItemMoodOptionBinding

/**
 * RecyclerView Adapter for mood selector dialog
 */
class MoodSelectorAdapter(
    private val onMoodSelected: (MoodOption) -> Unit
) : ListAdapter<MoodOption, MoodSelectorAdapter.MoodOptionViewHolder>(MoodOptionDiffCallback()) {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodOptionViewHolder {
        val binding = ItemMoodOptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MoodOptionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoodOptionViewHolder, position: Int) {
        holder.bind(getItem(position), position == selectedPosition)
    }

    inner class MoodOptionViewHolder(
        private val binding: ItemMoodOptionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(mood: MoodOption, isSelected: Boolean) {
            binding.tvEmoji.text = mood.emoji
            binding.tvMoodName.text = mood.name
            
            // Highlight selected mood
            val backgroundColor = if (isSelected) {
                binding.root.context.getColor(R.color.primary_light)
            } else {
                binding.root.context.getColor(R.color.white)
            }
            binding.root.setCardBackgroundColor(backgroundColor)
            
            binding.root.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = adapterPosition
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
                onMoodSelected(mood)
            }
        }
    }

    class MoodOptionDiffCallback : DiffUtil.ItemCallback<MoodOption>() {
        override fun areItemsTheSame(oldItem: MoodOption, newItem: MoodOption): Boolean {
            return oldItem.name == newItem.name
        }

        override fun areContentsTheSame(oldItem: MoodOption, newItem: MoodOption): Boolean {
            return oldItem == newItem
        }
    }
}

