package com.wellflow.app.data.model

import java.text.SimpleDateFormat
import java.util.*

/**
 * Data model representing a habit log entry
 */
data class HabitLog(
    val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val date: String = getTodayDate(),
    val count: Int = 1,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        fun getTodayDate(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }

        fun toJson(log: HabitLog): String {
            return "${log.id}|${log.habitId}|${log.date}|${log.count}|${log.notes}|${log.timestamp}"
        }

        fun fromJson(json: String): HabitLog? {
            return try {
                val parts = json.split("|")
                if (parts.size >= 6) {
                    HabitLog(
                        id = parts[0],
                        habitId = parts[1],
                        date = parts[2],
                        count = parts[3].toIntOrNull() ?: 1,
                        notes = parts[4],
                        timestamp = parts[5].toLongOrNull() ?: System.currentTimeMillis()
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }
}