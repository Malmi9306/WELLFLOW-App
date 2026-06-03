package com.wellflow.app.data

import android.content.Context
import android.content.SharedPreferences
import com.wellflow.app.data.model.*

/**
 * Centralized manager for SharedPreferences data persistence
 * Handles storage and retrieval of all app data without using a database
 */
class PreferencesManager(context: Context) {
    
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("wellflow_prefs", Context.MODE_PRIVATE)
    
    companion object {
        // Keys for SharedPreferences
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_CURRENT_USER_EMAIL = "current_user_email"
        private const val KEY_USERS = "users"
        private const val KEY_HABITS = "habits"
        private const val KEY_HABIT_LOGS = "habit_logs"
        private const val KEY_MOOD_ENTRIES = "mood_entries"
        private const val KEY_HYDRATION_INTERVAL = "hydration_interval"
        private const val KEY_HYDRATION_ENABLED = "hydration_enabled"
        private const val KEY_WATER_GOAL = "water_goal"
        private const val KEY_WATER_INTAKE_TODAY = "water_intake_today"
        private const val KEY_LAST_RESET_DATE = "last_reset_date"
    }
    
    // ==================== Onboarding & Auth ====================
    
    var isOnboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, value).apply()
    
    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()
    
    var currentUserEmail: String?
        get() = prefs.getString(KEY_CURRENT_USER_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_CURRENT_USER_EMAIL, value).apply()
    
    // ==================== User Management ====================
    
    fun saveUser(user: User) {
        val users = getUsers().toMutableList()
        users.removeAll { it.email == user.email }
        users.add(user)
        
        val json = users.joinToString(";") { User.toJson(it) }
        prefs.edit().putString(KEY_USERS, json).apply()
    }
    
    fun getUsers(): List<User> {
        val json = prefs.getString(KEY_USERS, "") ?: ""
        if (json.isEmpty()) return emptyList()
        
        return json.split(";").mapNotNull { User.fromJson(it) }
    }
    
    fun getUserByEmail(email: String): User? {
        return getUsers().find { it.email == email }
    }
    
    fun getCurrentUser(): User? {
        val email = currentUserEmail ?: return null
        return getUserByEmail(email)
    }
    
    // ==================== Habit Management ====================
    
    fun saveHabit(habit: Habit) {
        val habits = getHabits().toMutableList()
        habits.removeAll { it.id == habit.id }
        habits.add(habit)
        
        val json = habits.joinToString(";") { Habit.toJson(it) }
        prefs.edit().putString(KEY_HABITS, json).apply()
    }
    
    fun getHabits(): List<Habit> {
        val json = prefs.getString(KEY_HABITS, "") ?: ""
        if (json.isEmpty()) return emptyList()
        
        return json.split(";").mapNotNull { Habit.fromJson(it) }
    }
    
    fun deleteHabit(habitId: String) {
        val habits = getHabits().toMutableList()
        habits.removeAll { it.id == habitId }
        
        val json = habits.joinToString(";") { Habit.toJson(it) }
        prefs.edit().putString(KEY_HABITS, json).apply()
        
        // Also delete all logs for this habit
        val logs = getHabitLogs().filter { it.habitId != habitId }
        val logsJson = logs.joinToString(";") { HabitLog.toJson(it) }
        prefs.edit().putString(KEY_HABIT_LOGS, logsJson).apply()
    }
    
    // ==================== Habit Log Management ====================
    
    fun saveHabitLog(log: HabitLog) {
        val logs = getHabitLogs().toMutableList()
        val existing = logs.find { it.habitId == log.habitId && it.date == log.date }
        
        if (existing != null) {
            logs.remove(existing)
        }
        logs.add(log)
        
        val json = logs.joinToString(";") { HabitLog.toJson(it) }
        prefs.edit().putString(KEY_HABIT_LOGS, json).apply()
    }
    
    fun getHabitLogs(): List<HabitLog> {
        val json = prefs.getString(KEY_HABIT_LOGS, "") ?: ""
        if (json.isEmpty()) return emptyList()
        
        return json.split(";").mapNotNull { HabitLog.fromJson(it) }
    }
    
    fun getHabitLogsForDate(date: String): List<HabitLog> {
        return getHabitLogs().filter { it.date == date }
    }
    
    fun getHabitLogForHabitAndDate(habitId: String, date: String): HabitLog? {
        return getHabitLogs().find { it.habitId == habitId && it.date == date }
    }
    
    // ==================== Mood Journal Management ====================
    
    fun saveMoodEntry(entry: MoodEntry) {
        val entries = getMoodEntries().toMutableList()
        entries.removeAll { it.id == entry.id }
        entries.add(entry)
        
        val json = entries.joinToString(";") { MoodEntry.toJson(it) }
        prefs.edit().putString(KEY_MOOD_ENTRIES, json).apply()
    }
    
    fun getMoodEntries(): List<MoodEntry> {
        val json = prefs.getString(KEY_MOOD_ENTRIES, "") ?: ""
        if (json.isEmpty()) return emptyList()
        
        return json.split(";").mapNotNull { MoodEntry.fromJson(it) }
            .sortedByDescending { it.timestamp }
    }
    
    fun deleteMoodEntry(entryId: String) {
        val entries = getMoodEntries().toMutableList()
        entries.removeAll { it.id == entryId }
        
        val json = entries.joinToString(";") { MoodEntry.toJson(it) }
        prefs.edit().putString(KEY_MOOD_ENTRIES, json).apply()
    }
    
    // ==================== Hydration Settings ====================
    
    var hydrationIntervalMinutes: Int
        get() = prefs.getInt(KEY_HYDRATION_INTERVAL, 120) // Default 2 hours
        set(value) = prefs.edit().putInt(KEY_HYDRATION_INTERVAL, value).apply()
    
    var isHydrationReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_HYDRATION_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_HYDRATION_ENABLED, value).apply()
    
    var waterGoalGlasses: Int
        get() = prefs.getInt(KEY_WATER_GOAL, 8) // Default 8 glasses
        set(value) = prefs.edit().putInt(KEY_WATER_GOAL, value).apply()
    
    var waterIntakeToday: Int
        get() {
            checkAndResetDailyWater()
            return prefs.getInt(KEY_WATER_INTAKE_TODAY, 0)
        }
        set(value) {
            prefs.edit().putInt(KEY_WATER_INTAKE_TODAY, value).apply()
        }
    
    private fun checkAndResetDailyWater() {
        val today = HabitLog.getTodayDate()
        val lastReset = prefs.getString(KEY_LAST_RESET_DATE, "")
        
        if (lastReset != today) {
            prefs.edit()
                .putInt(KEY_WATER_INTAKE_TODAY, 0)
                .putString(KEY_LAST_RESET_DATE, today)
                .apply()
        }
    }
    
    // ==================== Utility Methods ====================
    
    fun clearAllData() {
        prefs.edit().clear().apply()
    }
    
    fun logout() {
        isLoggedIn = false
        currentUserEmail = null
    }
}

