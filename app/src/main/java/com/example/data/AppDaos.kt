package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles ORDER BY xp DESC, totalStars DESC")
    fun observeAllUsers(): Flow<List<UserProfile>>

    @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserProfile?

    @Query("SELECT * FROM user_profiles WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun getUserByName(name: String): UserProfile?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserProfile): Long

    @Update
    suspend fun updateUser(user: UserProfile)

    @Query("DELETE FROM user_profiles WHERE id = :userId")
    suspend fun deleteUserById(userId: Long)
}

@Dao
interface LevelProgressDao {
    @Query("SELECT * FROM level_progress WHERE userId = :userId ORDER BY levelNumber ASC")
    fun observeLevelsForUser(userId: Long): Flow<List<LevelProgress>>

    @Query("SELECT * FROM level_progress WHERE userId = :userId AND levelNumber = :levelNumber LIMIT 1")
    suspend fun getLevel(userId: Long, levelNumber: Int): LevelProgress?

    @Query("SELECT COALESCE(SUM(stars), 0) FROM level_progress WHERE userId = :userId")
    suspend fun getTotalStars(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevel(progress: LevelProgress)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(levels: List<LevelProgress>)

    @Query("DELETE FROM level_progress WHERE userId = :userId")
    suspend fun deleteForUser(userId: Long)
}

@Dao
interface MistakeRecordDao {
    @Query("SELECT * FROM mistake_records WHERE userId = :userId ORDER BY reviewed ASC, timestamp DESC LIMIT 120")
    fun observeMistakesForUser(userId: Long): Flow<List<MistakeRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeRecord)

    @Query("UPDATE mistake_records SET reviewed = :reviewed WHERE id = :id")
    suspend fun setReviewed(id: Long, reviewed: Boolean)

    @Query("DELETE FROM mistake_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM mistake_records WHERE userId = :userId AND reviewed = 1")
    suspend fun clearReviewed(userId: Long)
}

@Dao
interface ExamResultDao {
    @Query("SELECT * FROM exam_results WHERE userId = :userId ORDER BY timestamp DESC LIMIT 50")
    fun observeResultsForUser(userId: Long): Flow<List<ExamResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: ExamResult)
}

@Dao
interface CustomQuestionDao {
    @Query("SELECT * FROM custom_questions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CustomQuestion>>

    @Query("SELECT * FROM custom_questions")
    suspend fun getAllOnce(): List<CustomQuestion>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(question: CustomQuestion): Long

    @Query("DELETE FROM custom_questions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
