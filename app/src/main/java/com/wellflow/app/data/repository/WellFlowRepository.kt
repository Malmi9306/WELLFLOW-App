package com.wellflow.app.data.repository

import android.content.Context
import com.wellflow.app.data.db.WellFlowDatabase
import com.wellflow.app.data.db.entity.*
import com.wellflow.app.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WellFlowRepository(context: Context) {
    private val db = WellFlowDatabase.getInstance(context)
    private val habitDao = db.habitDao()
    private val habitLogDao = db.habitLogDao()
    private val moodEntryDao = db.moodEntryDao()
    private val userDao = db.userDao()

    // Habits
    fun observeHabits(): Flow<List<Habit>> =
        habitDao.getHabitsFlow().map { list -> list.map { it.toModel() } }

    suspend fun getHabits(): List<Habit> = habitDao.getHabits().map { it.toModel() }

    suspend fun upsertHabit(habit: Habit) = habitDao.upsert(habit.toEntity())

    suspend fun deleteHabit(habitId: String) = habitDao.deleteById(habitId)

    // Habit Logs
    suspend fun upsertHabitLog(log: HabitLog) = habitLogDao.upsert(log.toEntity())

    suspend fun getHabitLogsForDate(date: String): List<HabitLog> =
        habitLogDao.getForDate(date).map { it.toModel() }

    suspend fun getHabitLogForHabitAndDate(habitId: String, date: String): HabitLog? =
        habitLogDao.getForHabitAndDate(habitId, date)?.toModel()

    suspend fun deleteLogsByHabitId(habitId: String) = habitLogDao.deleteByHabitId(habitId)

    // Mood entries
    suspend fun upsertMoodEntry(entry: MoodEntry) = moodEntryDao.upsert(entry.toEntity())

    suspend fun getMoodEntries(): List<MoodEntry> = moodEntryDao.getAll().map { it.toModel() }

    suspend fun deleteMoodEntry(id: String) = moodEntryDao.deleteById(id)

    // Users
    suspend fun upsertUser(user: User) = userDao.upsert(user.toEntity())

    suspend fun getUsers(): List<User> = userDao.getUsers().map { it.toModel() }

    suspend fun getUserByEmail(email: String): User? = userDao.getByEmail(email)?.toModel()

    suspend fun deleteUserByEmail(email: String) = userDao.deleteByEmail(email)
}

// Mapping extensions
private fun HabitEntity.toModel() = Habit(
    id, name, description, icon, color, frequency, targetCount, createdAt
)

private fun Habit.toEntity() = HabitEntity(
    id, name, description, icon, color, frequency, targetCount, createdAt
)

private fun HabitLogEntity.toModel() = HabitLog(
    habitId = habitId,
    date = date,
    count = count
)

private fun HabitLog.toEntity() = HabitLogEntity(
    habitId, date, count
)

private fun MoodEntryEntity.toModel() = MoodEntry(
    id = id,
    mood = mood,
    rating = rating,
    notes = notes,
    timestamp = timestamp
)

private fun MoodEntry.toEntity() = MoodEntryEntity(
    id = id,
    mood = mood,
    rating = rating,
    notes = notes,
    timestamp = timestamp
)

private fun UserEntity.toModel() = User(
    email = email,
    name = name,
    password = "",
    photoUri = avatarUrl ?: ""
)

private fun User.toEntity() = UserEntity(
    email = email,
    name = name,
    avatarUrl = photoUri
)
