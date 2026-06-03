package com.wellflow.app.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wellflow.app.R
import com.wellflow.app.data.model.Habit
import com.wellflow.app.databinding.ItemHabitBinding
import com.wellflow.app.ui.fragments.HabitWithProgress

/**
 * RecyclerView Adapter for displaying habits
 */
class HabitsAdapter(
    private val onHabitClick: (Habit) -> Unit,
    private val onCompleteClick: (Habit) -> Unit,
    private val onDeleteClick: (Habit) -> Unit
) : ListAdapter<HabitWithProgress, HabitsAdapter.HabitViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HabitViewHolder(
        private val binding: ItemHabitBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(habitWithProgress: HabitWithProgress) {
            val habit = habitWithProgress.habit
            val completed = habitWithProgress.completedToday
            
            binding.tvHabitName.text = habit.name
            binding.tvHabitDescription.text = habit.description.ifEmpty { "No description" }
            
            // Progress text - modern format
            binding.tvProgress.text = "$completed/${habit.targetPerDay} completed"
            
            // Progress bar
            val percentage = if (habit.targetPerDay > 0) {
                minOf((completed * 100) / habit.targetPerDay, 100)
            } else 0
            binding.progressBar.max = 100
            binding.progressBar.progress = percentage
            
            // Complete button - modern style
            val isFullyCompleted = completed >= habit.targetPerDay
            if (isFullyCompleted) {
                binding.btnComplete.text = "✓ Done"
                binding.btnComplete.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    binding.root.context.getColor(R.color.success)
                )
            } else {
                binding.btnComplete.text = "+ Mark Done"
                binding.btnComplete.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    binding.root.context.getColor(R.color.primary)
                )
            }
            
            // Click listeners
            binding.root.setOnClickListener { onHabitClick(habit) }
            binding.btnComplete.setOnClickListener { onCompleteClick(habit) }
            binding.btnDelete.setOnClickListener { onDeleteClick(habit) }
        }
    }

    class HabitDiffCallback : DiffUtil.ItemCallback<HabitWithProgress>() {
        override fun areItemsTheSame(
            oldItem: HabitWithProgress,
            newItem: HabitWithProgress
        ): Boolean {
            return oldItem.habit.id == newItem.habit.id
        }

        override fun areContentsTheSame(
            oldItem: HabitWithProgress,
            newItem: HabitWithProgress
        ): Boolean {
            return oldItem == newItem
        }
    }
}

