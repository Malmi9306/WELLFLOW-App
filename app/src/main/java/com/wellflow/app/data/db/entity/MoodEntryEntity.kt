package com.wellflow.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_entries")
data class MoodEntryEntity(
    @PrimaryKey val id: String,
    val mood: String,
    val rating: Int,
    val notes: String,
    val timestamp: Long
)
