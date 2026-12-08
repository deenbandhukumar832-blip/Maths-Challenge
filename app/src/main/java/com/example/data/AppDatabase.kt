package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        LevelProgress::class,
        MistakeRecord::class,
        ExamResult::class,
        CustomQuestion::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun levelProgressDao(): LevelProgressDao
    abstract fun mistakeRecordDao(): MistakeRecordDao
    abstract fun examResultDao(): ExamResultDao
    abstract fun customQuestionDao(): CustomQuestionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "maths_challenge_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
