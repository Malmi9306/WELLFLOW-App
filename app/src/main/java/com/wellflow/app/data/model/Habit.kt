package com.wellflow.app.data.model

import java.util.*

/**
 * Data model representing a habit
 */
data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val icon: String = "💪",
    val color: String = "#4CAF50",
    val frequency: String = "daily", // daily, weekly, monthly
    val targetCount: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
) {
    // Alias for backward compatibility
    val targetPerDay: Int get() = targetCount
    companion object {
        fun toJson(habit: Habit): String {
            return "${habit.id}|${habit.name}|${habit.description}|${habit.icon}|${habit.color}|${habit.frequency}|${habit.targetCount}|${habit.createdAt}"
        }

        fun fromJson(json: String): Habit? {
            return try {
                val parts = json.split("|")
                if (parts.size >= 8) {
                    Habit(
                        id = parts[0],
                        name = parts[1],
                        description = parts[2],
                        icon = parts[3],
                        color = parts[4],
                        frequency = parts[5],
                        targetCount = parts[6].toIntOrNull() ?: 1,
                        createdAt = parts[7].toLongOrNull() ?: System.currentTimeMillis()
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }
}