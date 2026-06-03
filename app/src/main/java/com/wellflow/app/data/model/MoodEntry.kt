package com.wellflow.app.data.model

import java.util.*

/**
 * Data model representing a mood entry
 */
data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val mood: String, // emoji representing mood
    val rating: Int, // 1-5 scale
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    // Aliases for backward compatibility
    val emoji: String get() = mood
    val moodName: String get() = mood
    val note: String? get() = notes.ifEmpty { null }
    companion object {
        val MOOD_OPTIONS = listOf(
            MoodEntry(mood = "😊", rating = 5),
            MoodEntry(mood = "😌", rating = 4),
            MoodEntry(mood = "😐", rating = 3),
            MoodEntry(mood = "😔", rating = 2),
            MoodEntry(mood = "😢", rating = 1)
        )
        
        fun toJson(entry: MoodEntry): String {
            return "${entry.id}|${entry.mood}|${entry.rating}|${entry.notes}|${entry.timestamp}"
        }

        fun fromJson(json: String): MoodEntry? {
            return try {
                val parts = json.split("|")
                if (parts.size >= 5) {
                    MoodEntry(
                        id = parts[0],
                        mood = parts[1],
                        rating = parts[2].toIntOrNull() ?: 3,
                        notes = parts[3],
                        timestamp = parts[4].toLongOrNull() ?: System.currentTimeMillis()
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }
}