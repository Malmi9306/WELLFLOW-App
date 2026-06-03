package com.wellflow.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.wellflow.app.data.db.dao.*
import com.wellflow.app.data.db.entity.*

@Database(
    entities = [
        HabitEntity::class,
        HabitLogEntity::class,
        MoodEntryEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class WellFlowDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun moodEntryDao(): MoodEntryDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile private var INSTANCE: WellFlowDatabase? = null

        fun getInstance(context: Context): WellFlowDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WellFlowDatabase::class.java,
                    "wellflow.db"
                ).addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        db.execSQL("INSERT INTO users (email, name, avatarUrl) VALUES ('demo@wellflow.app','Demo User', NULL)")
                    }
                }).build().also { INSTANCE = it }
            }
    }
}

