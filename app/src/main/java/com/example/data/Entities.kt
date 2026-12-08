package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val pinHash: String,
    val pinSalt: String,
    val classLevel: Int = 5,
    val board: String = "CBSE",
    val language: String = "en", // "en" or "hi"
    val avatarIndex: Int = 0,
    val graphicsQuality: String = "HIGH", // "LOW", "MEDIUM", "HIGH"
    val soundEnabled: Boolean = true,
    val ttsEnabled: Boolean = false,
    val darkMode: Boolean = false,
    val xp: Int = 0,
    val coins: Int = 50,
    val totalStars: Int = 0,
    val totalAnswered: Int = 0,
    val totalCorrect: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val bestScore: Int = 0,
    val lastDailyDate: String = "",
    val dailyCompletedCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val accuracyPercent: Int
        get() = if (totalAnswered == 0) 0 else ((totalCorrect * 100.0) / totalAnswered).toInt()

    val academyRankLevel: Int
        get() = (xp / 250) + 1
}

@Entity(
    tableName = "level_progress",
    primaryKeys = ["userId", "levelNumber"]
)
data class LevelProgress(
    val userId: Long,
    val levelNumber: Int,
    val stars: Int = 0,
    val bestScore: Int = 0,
    val bestAccuracy: Int = 0,
    val unlocked: Boolean = false,
    val attempts: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mistake_records")
data class MistakeRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: Long,
    val topicId: String,
    val classLevel: Int,
    val questionEn: String,
    val questionHi: String,
    val chosenAnswer: String,
    val correctAnswer: String,
    val explanationEn: String,
    val explanationHi: String,
    val reviewed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "exam_results")
data class ExamResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: Long,
    val mode: String, // "LEARN", "PRACTICE", "CHALLENGE", "EXAM", "PUZZLE", "DAILY"
    val titleEn: String,
    val titleHi: String,
    val score: Int,
    val correctCount: Int,
    val totalCount: Int,
    val accuracy: Int,
    val durationSec: Int,
    val xpEarned: Int,
    val coinsEarned: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_questions")
data class CustomQuestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val authorName: String,
    val topicId: String,
    val classLevel: Int,
    val difficulty: String, // "EASY", "MEDIUM", "HARD"
    val questionEn: String,
    val questionHi: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String,
    val createdAt: Long = System.currentTimeMillis()
)
