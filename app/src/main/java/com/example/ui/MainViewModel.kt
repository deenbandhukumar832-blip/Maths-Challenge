package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CustomQuestion
import com.example.data.ExamResult
import com.example.data.LevelProgress
import com.example.data.MathsRepository
import com.example.data.MistakeRecord
import com.example.data.SessionPreferences
import com.example.data.UserProfile
import com.example.domain.ChallengeLevelCatalog
import com.example.domain.ChallengeLevelDef
import com.example.domain.Difficulty
import com.example.domain.GameMode
import com.example.domain.MathQuestion
import com.example.domain.MathQuestionEngine
import com.example.domain.MathTopic
import com.example.domain.SoundAndTtsManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    ACADEMY, LEARN, LEVELS, COMPETE, PROFILE
}

enum class SubScreen {
    NONE, QUIZ, DUEL, MISTAKES, TEACHER_STUDIO, TABLES_EXPLORER, ACHIEVEMENTS, EXAM_HISTORY
}

data class QuizAnswerRecord(
    val question: MathQuestion,
    val selectedIndex: Int?, // null if timed out
    val isCorrect: Boolean
)

data class QuizSessionState(
    val mode: GameMode,
    val titleEn: String,
    val titleHi: String,
    val questions: List<MathQuestion>,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val timedOut: Boolean = false,
    val isAnswered: Boolean = false,
    val showHint: Boolean = false,
    val score: Int = 0,
    val correctCount: Int = 0,
    val streak: Int = 0,
    val maxStreak: Int = 0,
    val secondsPerQuestion: Int? = null, // null = untimed
    val remainingSeconds: Int = 0,
    val totalElapsedSec: Int = 0,
    val challengeLevelNumber: Int? = null,
    val isDailyChallenge: Boolean = false,
    val xpRewardBase: Int = 40,
    val coinRewardBase: Int = 15,
    val isFinished: Boolean = false,
    val earnedXp: Int = 0,
    val earnedCoins: Int = 0,
    val earnedStars: Int = 0,
    val records: List<QuizAnswerRecord> = emptyList()
) {
    val currentQuestion: MathQuestion? get() = questions.getOrNull(currentIndex)
    val accuracyPercent: Int
        get() = if (questions.isEmpty()) 0 else ((correctCount * 100.0) / questions.size).toInt()
}

data class DuelSessionState(
    val player1Name: String,
    val player2Name: String,
    val topic: MathTopic?,
    val difficulty: Difficulty,
    val p1Questions: List<MathQuestion>,
    val p2Questions: List<MathQuestion>,
    val activePlayer: Int = 1, // 1 or 2
    val waitingForHandoff: Boolean = false,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val isAnswered: Boolean = false,
    val p1Score: Int = 0,
    val p2Score: Int = 0,
    val p1Correct: Int = 0,
    val p2Correct: Int = 0,
    val remainingSeconds: Int = 15,
    val isFinished: Boolean = false
) {
    val currentQuestion: MathQuestion?
        get() = (if (activePlayer == 1) p1Questions else p2Questions).getOrNull(currentIndex)
    val totalPerPlayer: Int get() = p1Questions.size
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    private val repo = MathsRepository(db, prefs)
    val audio = SoundAndTtsManager(application)

    val allUsers: StateFlow<List<UserProfile>> = repo.allUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeUserId: StateFlow<Long?> = repo.activeUserIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val preferredLanguage: StateFlow<String> = repo.preferredLangFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en")

    val currentUser: StateFlow<UserProfile?> = activeUserId
        .flatMapLatest { id -> if (id != null) repo.observeUser(id) else flowOf(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val levelProgress: StateFlow<List<LevelProgress>> = activeUserId
        .flatMapLatest { id -> if (id != null) repo.observeLevels(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mistakes: StateFlow<List<MistakeRecord>> = activeUserId
        .flatMapLatest { id -> if (id != null) repo.observeMistakes(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examResults: StateFlow<List<ExamResult>> = activeUserId
        .flatMapLatest { id -> if (id != null) repo.observeResults(id) else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customQuestions: StateFlow<List<CustomQuestion>> = repo.allCustomQuestionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTab = MutableStateFlow(MainTab.ACADEMY)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _subScreen = MutableStateFlow(SubScreen.NONE)
    val subScreen: StateFlow<SubScreen> = _subScreen.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _quizState = MutableStateFlow<QuizSessionState?>(null)
    val quizState: StateFlow<QuizSessionState?> = _quizState.asStateFlow()

    private val _duelState = MutableStateFlow<DuelSessionState?>(null)
    val duelState: StateFlow<DuelSessionState?> = _duelState.asStateFlow()

    private val _studioMessage = MutableStateFlow<String?>(null)
    val studioMessage: StateFlow<String?> = _studioMessage.asStateFlow()

    private var timerJob: Job? = null
    private var duelTimerJob: Job? = null

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _subScreen.value = SubScreen.NONE
    }

    fun openSubScreen(screen: SubScreen) {
        _subScreen.value = screen
    }

    fun closeSubScreen() {
        timerJob?.cancel()
        duelTimerJob?.cancel()
        audio.stopSpeaking()
        _quizState.value = null
        _duelState.value = null
        _subScreen.value = SubScreen.NONE
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            val clean = if (lang == "hi") "hi" else "en"
            repo.setPreferredLanguage(clean)
            currentUser.value?.let { user ->
                repo.updateProfile(user.copy(language = clean))
            }
        }
    }

    fun registerAccount(
        name: String,
        pin: String,
        classLevel: Int,
        board: String,
        language: String,
        avatarIndex: Int
    ) {
        viewModelScope.launch {
            _authError.value = null
            val res = repo.registerAccount(name, pin, classLevel, board, language, avatarIndex)
            res.onFailure { err ->
                _authError.value = err.message ?: "REGISTER_ERROR"
            }
        }
    }

    fun signIn(userId: Long, pin: String) {
        viewModelScope.launch {
            _authError.value = null
            val res = repo.signIn(userId, pin)
            res.onFailure { err ->
                _authError.value = err.message ?: "WRONG_PIN"
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            closeSubScreen()
            _selectedTab.value = MainTab.ACADEMY
            repo.signOut()
        }
    }

    fun updateUserProfile(transform: (UserProfile) -> UserProfile) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repo.updateProfile(transform(user))
        }
    }

    // ---- Session Launchers ----

    fun startLearnSession(topic: MathTopic, difficulty: Difficulty = Difficulty.EASY) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val custom = repo.getCustomQuestionsOnce()
            val qs = MathQuestionEngine.generateSession(
                topics = listOf(topic),
                classLevel = user.classLevel,
                difficulty = difficulty,
                count = 8,
                includeVerifiedBank = true,
                customQuestions = custom
            )
            launchQuiz(
                QuizSessionState(
                    mode = GameMode.LEARN,
                    titleEn = "Learn: ${topic.titleEn}",
                    titleHi = "सीखें: ${topic.titleHi}",
                    questions = qs,
                    secondsPerQuestion = null, // Untimed pressure-free learning!
                    xpRewardBase = 45,
                    coinRewardBase = 15
                )
            )
        }
    }

    fun startPracticeSession(
        topics: List<MathTopic>,
        classLevel: Int,
        difficulty: Difficulty,
        count: Int,
        bankOnly: Boolean = false
    ) {
        viewModelScope.launch {
            val custom = repo.getCustomQuestionsOnce()
            val qs = if (bankOnly) {
                com.example.domain.VerifiedArithmeticBank.questions
                    .filter { it.topic in topics.ifEmpty { MathTopic.coreFive } }
                    .shuffled()
                    .take(count)
            } else {
                MathQuestionEngine.generateSession(
                    topics = topics,
                    classLevel = classLevel,
                    difficulty = difficulty,
                    count = count,
                    includeVerifiedBank = true,
                    customQuestions = custom
                )
            }
            val labelEn = if (topics.size == 1) "Practice: ${topics.first().titleEn}" else "Mixed Arithmetic Practice"
            val labelHi = if (topics.size == 1) "अभ्यास: ${topics.first().titleHi}" else "मिश्रित गणित अभ्यास"
            launchQuiz(
                QuizSessionState(
                    mode = GameMode.PRACTICE,
                    titleEn = labelEn,
                    titleHi = labelHi,
                    questions = qs,
                    secondsPerQuestion = null,
                    xpRewardBase = count * 5,
                    coinRewardBase = count * 2
                )
            )
        }
    }

    fun startChallengeLevel(levelDef: ChallengeLevelDef) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val custom = repo.getCustomQuestionsOnce()
            val qs = MathQuestionEngine.generateSession(
                topics = levelDef.topics,
                classLevel = maxOf(user.classLevel, levelDef.recommendedClass).coerceAtMost(12),
                difficulty = levelDef.difficulty,
                count = levelDef.questionCount,
                includeVerifiedBank = true,
                customQuestions = custom
            )
            launchQuiz(
                QuizSessionState(
                    mode = GameMode.CHALLENGE,
                    titleEn = "Level ${levelDef.number}: ${levelDef.nameEn}",
                    titleHi = "स्तर ${levelDef.number}: ${levelDef.nameHi}",
                    questions = qs,
                    secondsPerQuestion = levelDef.secondsPerQuestion,
                    remainingSeconds = levelDef.secondsPerQuestion,
                    challengeLevelNumber = levelDef.number,
                    xpRewardBase = levelDef.rewardXp,
                    coinRewardBase = levelDef.rewardCoins
                )
            )
        }
    }

    fun startExamSession(
        titleEn: String,
        titleHi: String,
        topics: List<MathTopic>,
        classLevel: Int,
        difficulty: Difficulty,
        count: Int,
        secondsPerQuestion: Int
    ) {
        viewModelScope.launch {
            val custom = repo.getCustomQuestionsOnce()
            val qs = MathQuestionEngine.generateSession(
                topics = topics,
                classLevel = classLevel,
                difficulty = difficulty,
                count = count,
                includeVerifiedBank = true,
                customQuestions = custom
            )
            launchQuiz(
                QuizSessionState(
                    mode = GameMode.EXAM,
                    titleEn = titleEn,
                    titleHi = titleHi,
                    questions = qs,
                    secondsPerQuestion = secondsPerQuestion,
                    remainingSeconds = secondsPerQuestion,
                    xpRewardBase = count * 10,
                    coinRewardBase = count * 4
                )
            )
        }
    }

    fun startPuzzleSession() {
        val user = currentUser.value ?: return
        val qs = MathQuestionEngine.generatePuzzleSession(user.classLevel, count = 8)
        launchQuiz(
            QuizSessionState(
                mode = GameMode.PUZZLE,
                titleEn = "3D Puzzle Lab",
                titleHi = "3D पहेली प्रयोगशाला",
                questions = qs,
                secondsPerQuestion = 35,
                remainingSeconds = 35,
                xpRewardBase = 110,
                coinRewardBase = 40
            )
        )
    }

    fun startDailyChallenge() {
        val user = currentUser.value ?: return
        val today = MathsRepository.todayDateKey()
        val qs = MathQuestionEngine.generateDailyChallenge(user.classLevel, today)
        launchQuiz(
            QuizSessionState(
                mode = GameMode.DAILY,
                titleEn = "Daily Challenge ($today)",
                titleHi = "दैनिक चुनौती ($today)",
                questions = qs,
                secondsPerQuestion = 22,
                remainingSeconds = 22,
                isDailyChallenge = true,
                xpRewardBase = 160,
                coinRewardBase = 65
            )
        )
    }

    private fun launchQuiz(state: QuizSessionState) {
        timerJob?.cancel()
        _quizState.value = state
        _subScreen.value = SubScreen.QUIZ
        startQuestionTimer()
        maybeSpeakCurrentQuestion(state)
    }

    private fun maybeSpeakCurrentQuestion(state: QuizSessionState) {
        val user = currentUser.value ?: return
        if (user.ttsEnabled) {
            state.currentQuestion?.let { q ->
                audio.speak(q.text(user.language), user.language)
            }
        }
    }

    fun speakText(text: String) {
        val lang = currentUser.value?.language ?: preferredLanguage.value
        audio.speak(text, lang)
    }

    private fun startQuestionTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val st = _quizState.value ?: break
                if (st.isFinished) break
                if (st.isAnswered) continue

                val nextElapsed = st.totalElapsedSec + 1
                if (st.secondsPerQuestion != null) {
                    val nextRem = st.remainingSeconds - 1
                    if (nextRem <= 0) {
                        handleTimeOut(nextElapsed)
                    } else {
                        _quizState.update { it?.copy(remainingSeconds = nextRem, totalElapsedSec = nextElapsed) }
                    }
                } else {
                    _quizState.update { it?.copy(totalElapsedSec = nextElapsed) }
                }
            }
        }
    }

    private fun handleTimeOut(elapsed: Int) {
        val st = _quizState.value ?: return
        val q = st.currentQuestion ?: return
        val user = currentUser.value
        audio.playWrong(user?.soundEnabled ?: true)
        if (user != null) {
            viewModelScope.launch {
                repo.saveMistake(
                    MistakeRecord(
                        userId = user.id,
                        topicId = q.topic.id,
                        classLevel = q.classLevel,
                        questionEn = q.questionEn,
                        questionHi = q.questionHi,
                        chosenAnswer = "Time Up",
                        correctAnswer = q.correctAnswer,
                        explanationEn = q.explanationEn,
                        explanationHi = q.explanationHi
                    )
                )
            }
        }
        _quizState.value = st.copy(
            remainingSeconds = 0,
            totalElapsedSec = elapsed,
            selectedOptionIndex = null,
            timedOut = true,
            isAnswered = true,
            streak = 0,
            records = st.records + QuizAnswerRecord(q, null, false)
        )
    }

    fun revealHint() {
        _quizState.update { it?.copy(showHint = true) }
    }

    fun submitAnswer(optionIndex: Int) {
        val st = _quizState.value ?: return
        if (st.isAnswered || st.isFinished) return
        val q = st.currentQuestion ?: return
        val user = currentUser.value
        val isCorrect = optionIndex == q.correctIndex

        val newStreak = if (isCorrect) st.streak + 1 else 0
        val newMaxStreak = maxOf(st.maxStreak, newStreak)
        val timeBonus = if (isCorrect && st.secondsPerQuestion != null) st.remainingSeconds * 3 else 0
        val streakBonus = if (isCorrect && newStreak >= 2) newStreak * 15 else 0
        val basePoints = if (isCorrect) 100 * q.difficulty.xpMultiplier else 0
        val newScore = st.score + basePoints + timeBonus + streakBonus

        if (isCorrect) {
            audio.playCorrect(user?.soundEnabled ?: true)
        } else {
            audio.playWrong(user?.soundEnabled ?: true)
            if (user != null) {
                viewModelScope.launch {
                    repo.saveMistake(
                        MistakeRecord(
                            userId = user.id,
                            topicId = q.topic.id,
                            classLevel = q.classLevel,
                            questionEn = q.questionEn,
                            questionHi = q.questionHi,
                            chosenAnswer = q.options.getOrElse(optionIndex) { "-" },
                            correctAnswer = q.correctAnswer,
                            explanationEn = q.explanationEn,
                            explanationHi = q.explanationHi
                        )
                    )
                }
            }
        }

        _quizState.value = st.copy(
            selectedOptionIndex = optionIndex,
            timedOut = false,
            isAnswered = true,
            score = newScore,
            correctCount = st.correctCount + if (isCorrect) 1 else 0,
            streak = newStreak,
            maxStreak = newMaxStreak,
            records = st.records + QuizAnswerRecord(q, optionIndex, isCorrect)
        )
    }

    fun nextQuestion() {
        val st = _quizState.value ?: return
        if (st.currentIndex + 1 >= st.questions.size) {
            finishQuiz(st)
        } else {
            val nextIdx = st.currentIndex + 1
            val updated = st.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = null,
                timedOut = false,
                isAnswered = false,
                showHint = false,
                remainingSeconds = st.secondsPerQuestion ?: 0
            )
            _quizState.value = updated
            maybeSpeakCurrentQuestion(updated)
        }
    }

    private fun finishQuiz(st: QuizSessionState) {
        timerJob?.cancel()
        audio.stopSpeaking()
        val user = currentUser.value
        val accuracy = st.accuracyPercent
        val stars = when {
            accuracy >= 90 -> 3
            accuracy >= 70 -> 2
            accuracy >= 50 -> 1
            else -> 0
        }
        val xpEarned = maxOf(10, (st.xpRewardBase * (0.35 + 0.65 * (accuracy / 100.0))).toInt() + st.maxStreak * 5)
        val coinsEarned = maxOf(5, (st.coinRewardBase * (0.3 + 0.7 * (accuracy / 100.0))).toInt() + stars * 5)

        if (stars >= 1) {
            audio.playVictory(user?.soundEnabled ?: true)
        }

        _quizState.value = st.copy(
            isFinished = true,
            earnedXp = xpEarned,
            earnedCoins = coinsEarned,
            earnedStars = stars
        )

        if (user != null) {
            viewModelScope.launch {
                repo.recordSessionCompletion(
                    userId = user.id,
                    mode = st.mode.name,
                    titleEn = st.titleEn,
                    titleHi = st.titleHi,
                    score = st.score,
                    correctCount = st.correctCount,
                    totalCount = st.questions.size,
                    maxStreakInSession = st.maxStreak,
                    durationSec = st.totalElapsedSec,
                    xpEarned = xpEarned,
                    coinsEarned = coinsEarned,
                    challengeLevelNumber = st.challengeLevelNumber,
                    isDailyChallenge = st.isDailyChallenge
                )
            }
        }
    }

    // ---- 1v1 Local Pass-and-Play Duel ----

    fun startLocalDuel(player1: String, player2: String, topic: MathTopic?, difficulty: Difficulty) {
        val user = currentUser.value
        val cls = user?.classLevel ?: 5
        val topics = if (topic != null) listOf(topic) else MathTopic.coreFive
        val p1Qs = MathQuestionEngine.generateSession(topics, cls, difficulty, count = 5, seed = System.nanoTime())
        val p2Qs = MathQuestionEngine.generateSession(topics, cls, difficulty, count = 5, seed = System.nanoTime() + 7919)
        duelTimerJob?.cancel()
        _duelState.value = DuelSessionState(
            player1Name = player1.trim().ifEmpty { "Player 1" },
            player2Name = player2.trim().ifEmpty { "Player 2" },
            topic = topic,
            difficulty = difficulty,
            p1Questions = p1Qs,
            p2Questions = p2Qs,
            remainingSeconds = 15
        )
        _subScreen.value = SubScreen.DUEL
        startDuelTimer()
    }

    private fun startDuelTimer() {
        duelTimerJob?.cancel()
        duelTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val ds = _duelState.value ?: break
                if (ds.isFinished || ds.waitingForHandoff || ds.isAnswered) continue
                if (ds.remainingSeconds <= 1) {
                    audio.playWrong(currentUser.value?.soundEnabled ?: true)
                    _duelState.update { it?.copy(remainingSeconds = 0, isAnswered = true, selectedOption = null) }
                } else {
                    _duelState.update { it?.copy(remainingSeconds = ds.remainingSeconds - 1) }
                }
            }
        }
    }

    fun submitDuelAnswer(optionIndex: Int) {
        val ds = _duelState.value ?: return
        if (ds.isAnswered || ds.waitingForHandoff || ds.isFinished) return
        val q = ds.currentQuestion ?: return
        val correct = optionIndex == q.correctIndex
        val pts = if (correct) 100 + ds.remainingSeconds * 5 else 0
        if (correct) audio.playCorrect(currentUser.value?.soundEnabled ?: true)
        else audio.playWrong(currentUser.value?.soundEnabled ?: true)

        _duelState.value = ds.copy(
            selectedOption = optionIndex,
            isAnswered = true,
            p1Score = if (ds.activePlayer == 1) ds.p1Score + pts else ds.p1Score,
            p2Score = if (ds.activePlayer == 2) ds.p2Score + pts else ds.p2Score,
            p1Correct = if (ds.activePlayer == 1 && correct) ds.p1Correct + 1 else ds.p1Correct,
            p2Correct = if (ds.activePlayer == 2 && correct) ds.p2Correct + 1 else ds.p2Correct
        )
    }

    fun nextDuelStep() {
        val ds = _duelState.value ?: return
        if (ds.waitingForHandoff) {
            _duelState.value = ds.copy(
                activePlayer = 2,
                waitingForHandoff = false,
                currentIndex = 0,
                selectedOption = null,
                isAnswered = false,
                remainingSeconds = 15
            )
            return
        }
        if (ds.currentIndex + 1 < ds.totalPerPlayer) {
            _duelState.value = ds.copy(
                currentIndex = ds.currentIndex + 1,
                selectedOption = null,
                isAnswered = false,
                remainingSeconds = 15
            )
        } else if (ds.activePlayer == 1) {
            _duelState.value = ds.copy(
                waitingForHandoff = true,
                selectedOption = null,
                isAnswered = false
            )
        } else {
            duelTimerJob?.cancel()
            audio.playVictory(currentUser.value?.soundEnabled ?: true)
            _duelState.value = ds.copy(isFinished = true)
        }
    }

    // ---- Mistake Notebook & Teacher Studio ----

    fun toggleMistakeReviewed(id: Long, reviewed: Boolean) {
        viewModelScope.launch { repo.toggleMistakeReviewed(id, reviewed) }
    }

    fun deleteMistake(id: Long) {
        viewModelScope.launch { repo.deleteMistake(id) }
    }

    fun clearReviewedMistakes() {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch { repo.clearReviewedMistakes(uid) }
    }

    fun addCustomQuestion(
        topic: MathTopic,
        classLevel: Int,
        difficulty: Difficulty,
        qEn: String,
        qHi: String,
        optA: String,
        optB: String,
        optC: String,
        optD: String,
        correctIndex: Int,
        expEn: String,
        expHi: String
    ) {
        val author = currentUser.value?.name ?: "Teacher"
        viewModelScope.launch {
            val res = repo.addCustomQuestion(
                CustomQuestion(
                    authorName = author,
                    topicId = topic.id,
                    classLevel = classLevel,
                    difficulty = difficulty.name,
                    questionEn = qEn,
                    questionHi = qHi,
                    optionA = optA,
                    optionB = optB,
                    optionC = optC,
                    optionD = optD,
                    correctIndex = correctIndex,
                    explanationEn = expEn,
                    explanationHi = expHi
                )
            )
            _studioMessage.value = res.fold(
                onSuccess = { "SAVED" },
                onFailure = { it.message ?: "ERROR" }
            )
        }
    }

    fun deleteCustomQuestion(id: Long) {
        viewModelScope.launch { repo.deleteCustomQuestion(id) }
    }

    fun clearStudioMessage() {
        _studioMessage.value = null
    }

    fun buildShareableProgressReport(): String {
        val user = currentUser.value ?: return ""
        val results = examResults.value.take(5)
        val sb = StringBuilder()
        sb.appendLine("MATHS CHALLENGE – PROGRESS REPORT")
        sb.appendLine("Student: ${user.name} | Class ${user.classLevel} (${user.board})")
        sb.appendLine("Academy Rank: Lv.${user.academyRankLevel} | XP: ${user.xp} | Coins: ${user.coins}")
        sb.appendLine("Challenge Stars: ${user.totalStars}/${ChallengeLevelCatalog.levels.size * 3}")
        sb.appendLine("Questions Solved: ${user.totalAnswered} | Correct: ${user.totalCorrect} (${user.accuracyPercent}%)")
        sb.appendLine("Best Streak: ${user.bestStreak} | Personal Best Score: ${user.bestScore}")
        if (results.isNotEmpty()) {
            sb.appendLine("\nRecent Sessions:")
            for (r in results) {
                sb.appendLine("- ${r.titleEn}: ${r.correctCount}/${r.totalCount} (${r.accuracy}%) | Score ${r.score}")
            }
        }
        sb.appendLine("\n(Note: Practice questions are generated/curated for study and are not official board exam papers.)")
        return sb.toString()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        duelTimerJob?.cancel()
        audio.release()
    }
}
