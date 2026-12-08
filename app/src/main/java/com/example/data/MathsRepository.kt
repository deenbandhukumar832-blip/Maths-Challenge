package com.example.data

import com.example.domain.ChallengeLevelCatalog
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MathsRepository(
    private val db: AppDatabase,
    private val sessionPrefs: SessionPreferences
) {
    private val userDao = db.userProfileDao()
    private val levelDao = db.levelProgressDao()
    private val mistakeDao = db.mistakeRecordDao()
    private val examDao = db.examResultDao()
    private val customDao = db.customQuestionDao()

    val activeUserIdFlow: Flow<Long?> = sessionPrefs.activeUserIdFlow
    val preferredLangFlow: Flow<String> = sessionPrefs.preferredLangFlow
    val allUsersFlow: Flow<List<UserProfile>> = userDao.observeAllUsers()
    val allCustomQuestionsFlow: Flow<List<CustomQuestion>> = customDao.observeAll()

    fun observeUser(userId: Long): Flow<UserProfile?> = userDao.observeUserById(userId)
    fun observeLevels(userId: Long): Flow<List<LevelProgress>> = levelDao.observeLevelsForUser(userId)
    fun observeMistakes(userId: Long): Flow<List<MistakeRecord>> = mistakeDao.observeMistakesForUser(userId)
    fun observeResults(userId: Long): Flow<List<ExamResult>> = examDao.observeResultsForUser(userId)

    suspend fun getCustomQuestionsOnce(): List<CustomQuestion> = customDao.getAllOnce()

    suspend fun setPreferredLanguage(lang: String) {
        sessionPrefs.setPreferredLanguage(lang)
    }

    suspend fun registerAccount(
        name: String,
        pin: String,
        classLevel: Int,
        board: String,
        language: String,
        avatarIndex: Int
    ): Result<UserProfile> {
        val trimmed = name.trim()
        if (trimmed.length < 2 || trimmed.length > 24) {
            return Result.failure(IllegalArgumentException("INVALID_NAME"))
        }
        if (pin.length != 4 || !pin.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("INVALID_PIN"))
        }
        val existing = userDao.getUserByName(trimmed)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("NAME_TAKEN"))
        }
        val salt = PinHasher.generateSalt()
        val hash = PinHasher.hashPin(pin, salt)
        val user = UserProfile(
            name = trimmed,
            pinHash = hash,
            pinSalt = salt,
            classLevel = classLevel.coerceIn(1, 12),
            board = board,
            language = if (language == "hi") "hi" else "en",
            avatarIndex = avatarIndex.coerceIn(0, 5)
        )
        val newId = userDao.insertUser(user)
        val initialLevels = ChallengeLevelCatalog.levels.map { def ->
            LevelProgress(
                userId = newId,
                levelNumber = def.number,
                unlocked = def.number == 1
            )
        }
        levelDao.insertAll(initialLevels)
        sessionPrefs.setActiveUserId(newId)
        sessionPrefs.setPreferredLanguage(user.language)
        return Result.success(user.copy(id = newId))
    }

    suspend fun signIn(userId: Long, pin: String): Result<UserProfile> {
        val user = userDao.getUserById(userId)
            ?: return Result.failure(IllegalArgumentException("USER_NOT_FOUND"))
        if (!PinHasher.verifyPin(pin, user.pinSalt, user.pinHash)) {
            return Result.failure(IllegalArgumentException("WRONG_PIN"))
        }
        ensureLevelsSeeded(user.id)
        sessionPrefs.setActiveUserId(user.id)
        sessionPrefs.setPreferredLanguage(user.language)
        return Result.success(user)
    }

    suspend fun ensureLevelsSeeded(userId: Long) {
        val first = levelDao.getLevel(userId, 1)
        if (first == null) {
            val initialLevels = ChallengeLevelCatalog.levels.map { def ->
                LevelProgress(
                    userId = userId,
                    levelNumber = def.number,
                    unlocked = def.number == 1
                )
            }
            levelDao.insertAll(initialLevels)
        }
    }

    suspend fun signOut() {
        sessionPrefs.setActiveUserId(null)
    }

    suspend fun updateProfile(user: UserProfile) {
        userDao.updateUser(user)
        sessionPrefs.setPreferredLanguage(user.language)
    }

    suspend fun recordSessionCompletion(
        userId: Long,
        mode: String,
        titleEn: String,
        titleHi: String,
        score: Int,
        correctCount: Int,
        totalCount: Int,
        maxStreakInSession: Int,
        durationSec: Int,
        xpEarned: Int,
        coinsEarned: Int,
        challengeLevelNumber: Int? = null,
        isDailyChallenge: Boolean = false
    ) {
        val user = userDao.getUserById(userId) ?: return
        val accuracy = if (totalCount == 0) 0 else ((correctCount * 100.0) / totalCount).toInt()

        if (challengeLevelNumber != null) {
            val earnedStars = when {
                accuracy >= 90 -> 3
                accuracy >= 70 -> 2
                accuracy >= 50 -> 1
                else -> 0
            }
            val current = levelDao.getLevel(userId, challengeLevelNumber)
                ?: LevelProgress(userId = userId, levelNumber = challengeLevelNumber, unlocked = true)
            levelDao.upsertLevel(
                current.copy(
                    stars = maxOf(current.stars, earnedStars),
                    bestScore = maxOf(current.bestScore, score),
                    bestAccuracy = maxOf(current.bestAccuracy, accuracy),
                    unlocked = true,
                    attempts = current.attempts + 1,
                    updatedAt = System.currentTimeMillis()
                )
            )
            val nextLevelNum = challengeLevelNumber + 1
            if (earnedStars >= 1 && nextLevelNum <= ChallengeLevelCatalog.levels.size) {
                val next = levelDao.getLevel(userId, nextLevelNum)
                    ?: LevelProgress(userId = userId, levelNumber = nextLevelNum, unlocked = true)
                levelDao.upsertLevel(next.copy(unlocked = true))
            }
        }

        val totalStars = levelDao.getTotalStars(userId)
        val todayKey = todayDateKey()
        val updatedDailyDate = if (isDailyChallenge && accuracy >= 50) todayKey else user.lastDailyDate
        val updatedDailyCount = if (isDailyChallenge && accuracy >= 50 && user.lastDailyDate != todayKey) {
            user.dailyCompletedCount + 1
        } else {
            user.dailyCompletedCount
        }
        val newCurrentStreak = if (correctCount > 0 && accuracy >= 60) {
            user.currentStreak + 1
        } else {
            0
        }

        userDao.updateUser(
            user.copy(
                xp = user.xp + xpEarned,
                coins = user.coins + coinsEarned,
                totalStars = totalStars,
                totalAnswered = user.totalAnswered + totalCount,
                totalCorrect = user.totalCorrect + correctCount,
                currentStreak = newCurrentStreak,
                bestStreak = maxOf(user.bestStreak, maxStreakInSession, newCurrentStreak),
                bestScore = maxOf(user.bestScore, score),
                lastDailyDate = updatedDailyDate,
                dailyCompletedCount = updatedDailyCount
            )
        )

        examDao.insertResult(
            ExamResult(
                userId = userId,
                mode = mode,
                titleEn = titleEn,
                titleHi = titleHi,
                score = score,
                correctCount = correctCount,
                totalCount = totalCount,
                accuracy = accuracy,
                durationSec = durationSec,
                xpEarned = xpEarned,
                coinsEarned = coinsEarned
            )
        )
    }

    suspend fun saveMistake(mistake: MistakeRecord) {
        mistakeDao.insertMistake(mistake)
    }

    suspend fun toggleMistakeReviewed(id: Long, reviewed: Boolean) {
        mistakeDao.setReviewed(id, reviewed)
    }

    suspend fun deleteMistake(id: Long) {
        mistakeDao.deleteById(id)
    }

    suspend fun clearReviewedMistakes(userId: Long) {
        mistakeDao.clearReviewed(userId)
    }

    suspend fun addCustomQuestion(question: CustomQuestion): Result<Long> {
        val opts = listOf(question.optionA, question.optionB, question.optionC, question.optionD)
            .map { it.trim() }
        if (question.questionEn.trim().length < 3) {
            return Result.failure(IllegalArgumentException("EMPTY_QUESTION"))
        }
        if (opts.any { it.isEmpty() } || opts.distinct().size < 4) {
            return Result.failure(IllegalArgumentException("DUPLICATE_OPTIONS"))
        }
        if (question.correctIndex !in 0..3) {
            return Result.failure(IllegalArgumentException("INVALID_CORRECT"))
        }
        if (question.explanationEn.trim().length < 3) {
            return Result.failure(IllegalArgumentException("EMPTY_EXPLANATION"))
        }
        val clean = question.copy(
            questionEn = question.questionEn.trim(),
            questionHi = question.questionHi.trim().ifEmpty { question.questionEn.trim() },
            optionA = opts[0],
            optionB = opts[1],
            optionC = opts[2],
            optionD = opts[3],
            explanationEn = question.explanationEn.trim(),
            explanationHi = question.explanationHi.trim().ifEmpty { question.explanationEn.trim() }
        )
        return Result.success(customDao.insert(clean))
    }

    suspend fun deleteCustomQuestion(id: Long) {
        customDao.deleteById(id)
    }

    companion object {
        fun todayDateKey(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        }
    }
}
