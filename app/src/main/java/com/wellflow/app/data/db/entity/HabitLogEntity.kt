package com.wellflow.app.data.db.entity

import androidx.room.Entity

@Entity(tableName = "habit_logs", primaryKeys = ["habitId", "date"])
data class HabitLogEntity(
    val habitId: String,
    val date: String,
    val count: Int
)
