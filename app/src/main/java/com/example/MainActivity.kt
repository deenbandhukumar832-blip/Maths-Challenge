package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.Difficulty
import com.example.domain.MathTopic
import com.example.domain.bi
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.ui.SubScreen
import com.example.ui.screens.AcademyHomeScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CompeteScreen
import com.example.ui.screens.DuelGameplayScreen
import com.example.ui.screens.ExamHistoryScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LevelsMapScreen
import com.example.ui.screens.MistakeReviewScreen
import com.example.ui.screens.ProfileAndSettingsScreen
import com.example.ui.screens.QuizGameplayScreen
import com.example.ui.screens.TablesExplorerScreen
import com.example.ui.screens.TeacherStudioScreen
import com.example.ui.theme.MathsChallengeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            MathsChallengeApp(vm)
        }
    }
}

private data class NavItem(
    val tab: MainTab,
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val PrimaryNavItems = listOf(
    NavItem(MainTab.ACADEMY, "Play", "होम", Icons.Rounded.Home, Icons.Outlined.Home, "nav_academy"),
    NavItem(MainTab.LEARN, "Learn", "सीखें", Icons.Rounded.School, Icons.Outlined.School, "nav_learn"),
    NavItem(MainTab.LEVELS, "Levels", "स्तर", Icons.Rounded.Bolt, Icons.Outlined.Bolt, "nav_levels"),
    NavItem(MainTab.COMPETE, "Arena", "अखाड़ा", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_compete"),
    NavItem(MainTab.PROFILE, "Profile", "प्रोफ़ाइल", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
fun MathsChallengeApp(vm: MainViewModel) {
    val context = LocalContext.current
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()
    val preferredLang by vm.preferredLanguage.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val subScreen by vm.subScreen.collectAsStateWithLifecycle()
    val levels by vm.levelProgress.collectAsStateWithLifecycle()
    val mistakes by vm.mistakes.collectAsStateWithLifecycle()
    val examResults by vm.examResults.collectAsStateWithLifecycle()
    val customQuestions by vm.customQuestions.collectAsStateWithLifecycle()
    val quizState by vm.quizState.collectAsStateWithLifecycle()
    val duelState by vm.duelState.collectAsStateWithLifecycle()
    val studioMessage by vm.studioMessage.collectAsStateWithLifecycle()

    var competeSubTab by remember { mutableIntStateOf(0) }

    val darkTheme = currentUser?.darkMode ?: false
    val lang = currentUser?.language ?: preferredLang

    MathsChallengeTheme(darkTheme = darkTheme) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                existingUsers = allUsers,
                language = preferredLang,
                authError = authError,
                onLanguageChange = { vm.setLanguage(it) },
                onRegister = { name, pin, cls, board, lng, avatar ->
                    vm.registerAccount(name, pin, cls, board, lng, avatar)
                },
                onSignIn = { uid, pin -> vm.signIn(uid, pin) },
                onClearError = { vm.clearAuthError() }
            )
            return@MathsChallengeTheme
        }

        // Full-screen secondary / gameplay routes
        when (subScreen) {
            SubScreen.QUIZ -> {
                quizState?.let { qs ->
                    QuizGameplayScreen(
                        state = qs,
                        lang = lang,
                        graphicsQuality = user.graphicsQuality,
                        onSelectOption = { vm.submitAnswer(it) },
                        onRevealHint = { vm.revealHint() },
                        onNext = { vm.nextQuestion() },
                        onSpeak = { vm.speakText(it) },
                        onShareReport = { shareText(context, vm.buildShareableProgressReport()) },
                        onClose = { vm.closeSubScreen() }
                    )
                    return@MathsChallengeTheme
                }
            }
            SubScreen.DUEL -> {
                duelState?.let { ds ->
                    DuelGameplayScreen(
                        state = ds,
                        lang = lang,
                        onSelectOption = { vm.submitDuelAnswer(it) },
                        onNextStep = { vm.nextDuelStep() },
                        onClose = { vm.closeSubScreen() }
                    )
                    return@MathsChallengeTheme
                }
            }
            SubScreen.MISTAKES -> {
                MistakeReviewScreen(
                    mistakes = mistakes,
                    lang = lang,
                    onToggleReviewed = { id, rev -> vm.toggleMistakeReviewed(id, rev) },
                    onDelete = { vm.deleteMistake(it) },
                    onClearReviewed = { vm.clearReviewedMistakes() },
                    onSpeak = { vm.speakText(it) },
                    onBack = { vm.closeSubScreen() }
                )
                return@MathsChallengeTheme
            }
            SubScreen.TABLES_EXPLORER -> {
                TablesExplorerScreen(
                    lang = lang,
                    onSpeak = { vm.speakText(it) },
                    onBack = { vm.closeSubScreen() }
                )
                return@MathsChallengeTheme
            }
            SubScreen.ACHIEVEMENTS -> {
                AchievementsScreen(
                    user = user,
                    completedExams = examResults.size,
                    lang = lang,
                    onBack = { vm.closeSubScreen() }
                )
                return@MathsChallengeTheme
            }
            SubScreen.EXAM_HISTORY -> {
                ExamHistoryScreen(
                    results = examResults,
                    lang = lang,
                    onShareReport = { shareText(context, vm.buildShareableProgressReport()) },
                    onBack = { vm.closeSubScreen() }
                )
                return@MathsChallengeTheme
            }
            SubScreen.TEACHER_STUDIO -> {
                TeacherStudioScreen(
                    customQuestions = customQuestions,
                    studioMessage = studioMessage,
                    lang = lang,
                    onAddQuestion = { t, c, d, qE, qH, a, b, cc, dd, ci, eE, eH ->
                        vm.addCustomQuestion(t, c, d, qE, qH, a, b, cc, dd, ci, eE, eH)
                    },
                    onDeleteQuestion = { vm.deleteCustomQuestion(it) },
                    onClearMessage = { vm.clearStudioMessage() },
                    onBack = { vm.closeSubScreen() }
                )
                return@MathsChallengeTheme
            }
            SubScreen.NONE -> Unit
        }

        // Responsive Adaptive Shell: NavigationRail on wide tablets/foldables, NavigationBar on phones
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            val contentSlot: @Composable (PaddingValues) -> Unit = { pad ->
                when (selectedTab) {
                    MainTab.ACADEMY -> AcademyHomeScreen(
                        user = user,
                        levels = levels,
                        unreviewedMistakes = mistakes.count { !it.reviewed },
                        onLanguageToggle = { vm.setLanguage(it) },
                        onClassSelected = { cls -> vm.updateUserProfile { it.copy(classLevel = cls) } },
                        onStartDaily = { vm.startDailyChallenge() },
                        onContinueLevel = { vm.startChallengeLevel(it) },
                        onOpenLearn = { vm.selectTab(MainTab.LEARN) },
                        onStartVerifiedBankPractice = {
                            vm.startPracticeSession(
                                topics = MathTopic.coreFive,
                                classLevel = user.classLevel,
                                difficulty = Difficulty.MEDIUM,
                                count = 15,
                                bankOnly = true
                            )
                        },
                        onOpenLevels = { vm.selectTab(MainTab.LEVELS) },
                        onOpenExams = {
                            competeSubTab = 1
                            vm.selectTab(MainTab.COMPETE)
                        },
                        onStartPuzzle = { vm.startPuzzleSession() },
                        onOpenDuel = {
                            competeSubTab = 3
                            vm.selectTab(MainTab.COMPETE)
                        },
                        onOpenMistakes = { vm.openSubScreen(SubScreen.MISTAKES) },
                        onQuickTopicPractice = { topic ->
                            vm.startPracticeSession(
                                topics = listOf(topic),
                                classLevel = user.classLevel,
                                difficulty = Difficulty.EASY,
                                count = 10,
                                bankOnly = true
                            )
                        },
                        contentPadding = pad
                    )
                    MainTab.LEARN -> LearnScreen(
                        user = user,
                        onStartLearnTopic = { t, d -> vm.startLearnSession(t, d) },
                        onOpenTablesExplorer = { vm.openSubScreen(SubScreen.TABLES_EXPLORER) },
                        onSpeakLesson = { vm.speakText(it) },
                        contentPadding = pad
                    )
                    MainTab.LEVELS -> LevelsMapScreen(
                        user = user,
                        progressList = levels,
                        onStartLevel = { vm.startChallengeLevel(it) },
                        contentPadding = pad
                    )
                    MainTab.COMPETE -> CompeteScreen(
                        user = user,
                        allUsers = allUsers,
                        initialSubTab = competeSubTab,
                        onStartPractice = { topics, cls, diff, cnt, bankOnly ->
                            vm.startPracticeSession(topics, cls, diff, cnt, bankOnly)
                        },
                        onStartExam = { tEn, tHi, topics, cls, diff, cnt, sec ->
                            vm.startExamSession(tEn, tHi, topics, cls, diff, cnt, sec)
                        },
                        onStartPuzzle = { vm.startPuzzleSession() },
                        onStartDuel = { p1, p2, t, d -> vm.startLocalDuel(p1, p2, t, d) },
                        onOpenExamHistory = { vm.openSubScreen(SubScreen.EXAM_HISTORY) },
                        contentPadding = pad
                    )
                    MainTab.PROFILE -> ProfileAndSettingsScreen(
                        user = user,
                        mistakeCount = mistakes.count { !it.reviewed },
                        examCount = examResults.size,
                        customQuestionCount = customQuestions.size,
                        onUpdateUser = { vm.updateUserProfile(it) },
                        onLanguageChange = { vm.setLanguage(it) },
                        onOpenAchievements = { vm.openSubScreen(SubScreen.ACHIEVEMENTS) },
                        onOpenMistakes = { vm.openSubScreen(SubScreen.MISTAKES) },
                        onOpenExamHistory = { vm.openSubScreen(SubScreen.EXAM_HISTORY) },
                        onOpenTeacherStudio = { vm.openSubScreen(SubScreen.TEACHER_STUDIO) },
                        onShareReport = { shareText(context, vm.buildShareableProgressReport()) },
                        onSignOut = { vm.signOut() },
                        contentPadding = pad
                    )
                }
            }

            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        PrimaryNavItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = bi(lang, item.labelEn, item.labelHi)
                                    )
                                },
                                label = { Text(bi(lang, item.labelEn, item.labelHi)) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                    Scaffold(
                        modifier = Modifier.weight(1f),
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { innerPadding ->
                        contentSlot(innerPadding)
                    }
                }
            } else {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            PrimaryNavItems.forEach { item ->
                                val selected = selectedTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = bi(lang, item.labelEn, item.labelHi)
                                        )
                                    },
                                    label = { Text(bi(lang, item.labelEn, item.labelHi)) },
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        contentSlot(innerPadding)
                    }
                }
            }
        }
    }
}

private fun shareText(context: Context, body: String) {
    if (body.isBlank()) return
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Maths Challenge Progress Report")
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, "Share Report"))
}
