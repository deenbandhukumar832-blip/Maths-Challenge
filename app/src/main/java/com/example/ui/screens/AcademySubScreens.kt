package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CustomQuestion
import com.example.data.ExamResult
import com.example.data.MistakeRecord
import com.example.data.UserProfile
import com.example.domain.AchievementEvaluator
import com.example.domain.Difficulty
import com.example.domain.MathTopic
import com.example.domain.bi
import com.example.ui.components.TactileButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.VioletPrism
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun SubScreenHeader(
    title: String,
    onBack: () -> Unit,
    action: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}

@Composable
fun MistakeReviewScreen(
    mistakes: List<MistakeRecord>,
    lang: String,
    onToggleReviewed: (Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    onClearReviewed: () -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).navigationBarsPadding()) {
            SubScreenHeader(
                title = bi(lang, "Mistake Review", "गलती समीक्षा"),
                onBack = onBack,
                action = {
                    if (mistakes.any { it.reviewed }) {
                        TextButton(onClick = onClearReviewed) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(bi(lang, "Clear Done", "हटाएं"))
                        }
                    }
                }
            )
            if (mistakes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                        Icon(Icons.Rounded.HistoryEdu, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(bi(lang, "Zero mistakes waiting!", "कोई गलती बाकी नहीं!"), style = MaterialTheme.typography.titleLarge)
                        Text(
                            bi(lang, "Any incorrect answers from quizzes or exams will appear here with step-by-step explanations.", "क्विज़ या परीक्षा में गलत हुए प्रश्न यहाँ व्याख्या सहित सहेजे जाएंगे।"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(mistakes, key = { it.id }) { m ->
                        val topic = MathTopic.fromId(m.topicId)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (m.reviewed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(50), color = topic.accent.copy(alpha = 0.16f)) {
                                        Text(
                                            "${topic.symbol} ${bi(lang, topic.titleEn, topic.titleHi)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = topic.accent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.weight(1f))
                                    IconButton(onClick = { onSpeak(if (lang == "hi") m.explanationHi else m.explanationEn) }) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen")
                                    }
                                    IconButton(onClick = { onToggleReviewed(m.id, !m.reviewed) }) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "Mark reviewed",
                                            tint = if (m.reviewed) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDelete(m.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CoralRose)
                                    }
                                }
                                Text(if (lang == "hi") m.questionHi else m.questionEn, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "${bi(lang, "Chosen", "चुना")}: ${m.chosenAnswer}   •   ${bi(lang, "Correct", "सही")}: ${m.correctAnswer}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CoralRose
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (lang == "hi") m.explanationHi else m.explanationEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TablesExplorerScreen(
    lang: String,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedTable by remember { mutableIntStateOf(7) }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).navigationBarsPadding()) {
            SubScreenHeader(
                title = bi(lang, "Times Tables Lab (1–20)", "पहाड़ा लैब (1–20)"),
                onBack = onBack,
                action = {
                    IconButton(onClick = {
                        val chant = (1..10).joinToString(". ") { i ->
                            if (lang == "hi") "$selectedTable गुणा $i बराबर ${selectedTable * i}"
                            else "$selectedTable times $i equals ${selectedTable * i}"
                        }
                        onSpeak(chant)
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak table", tint = VioletPrism)
                    }
                }
            )
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (n in 1..20) {
                    FilterChip(
                        selected = selectedTable == n,
                        onClick = { selectedTable = n },
                        label = { Text("$n") }
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items((1..12).toList()) { mult ->
                    val prod = selectedTable * mult
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$selectedTable  ×  $mult  =  $prod",
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (mult % 2 == 0) CobaltPrimary else VioletPrism
                            )
                            IconButton(onClick = {
                                val text = if (lang == "hi") "$selectedTable गुणा $mult बराबर $prod"
                                else "$selectedTable times $mult equals $prod"
                                onSpeak(text)
                            }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak row")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsScreen(
    user: UserProfile,
    completedExams: Int,
    lang: String,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val badges = remember(user, completedExams) { AchievementEvaluator.evaluate(user, completedExams) }
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).navigationBarsPadding()) {
            SubScreenHeader(title = bi(lang, "Achievements & Badges", "उपलब्धियाँ और बैज"), onBack = onBack)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(badges) { b ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (b.unlocked) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(if (b.unlocked) AmberGold else Color.Gray.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    b.iconGlyph,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (b.unlocked) Color(0xFF1E1B4B) else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bi(lang, b.titleEn, b.titleHi), style = MaterialTheme.typography.titleMedium)
                                Text(bi(lang, b.descEn, b.descHi), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (b.unlocked) EmeraldMint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = if (b.unlocked) bi(lang, "Unlocked", "प्राप्त") else b.progressText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (b.unlocked) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExamHistoryScreen(
    results: List<ExamResult>,
    lang: String,
    onShareReport: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).navigationBarsPadding()) {
            SubScreenHeader(
                title = bi(lang, "Session & Exam History", "परीक्षा व सत्र इतिहास"),
                onBack = onBack,
                action = {
                    IconButton(onClick = onShareReport) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share progress report")
                    }
                }
            )
            if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        bi(lang, "Complete a quiz, level, or mock exam to see your scorecards here.", "अपना स्कोरकार्ड देखने के लिए कोई क्विज़ या परीक्षा पूरी करें।"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(results, key = { it.id }) { r ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bi(lang, r.titleEn, r.titleHi), style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${r.mode} • ${fmt.format(Date(r.timestamp))} • +${r.xpEarned} XP",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${r.accuracy}%",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (r.accuracy >= 70) EmeraldMint else AmberGold
                                    )
                                    Text("${r.correctCount}/${r.totalCount} • ${r.score} pts", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherStudioScreen(
    customQuestions: List<CustomQuestion>,
    studioMessage: String?,
    lang: String,
    onAddQuestion: (MathTopic, Int, Difficulty, String, String, String, String, String, String, Int, String, String) -> Unit,
    onDeleteQuestion: (Long) -> Unit,
    onClearMessage: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var topic by remember { mutableStateOf(MathTopic.ADDITION) }
    var difficulty by remember { mutableStateOf(Difficulty.EASY) }
    var cls by remember { mutableIntStateOf(5) }
    var qEn by remember { mutableStateOf("") }
    var qHi by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var expEn by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).navigationBarsPadding()) {
            SubScreenHeader(title = bi(lang, "Teacher Question Studio", "शिक्षक प्रश्न स्टूडियो"), onBack = onBack)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(bi(lang, "Add Verified Practice Question", "नया सत्यापित प्रश्न जोड़ें"), style = MaterialTheme.typography.titleLarge)
                            if (studioMessage != null) {
                                val ok = studioMessage == "SAVED"
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = (if (ok) EmeraldMint else CoralRose).copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = when (studioMessage) {
                                            "SAVED" -> bi(lang, "Question saved to local database!", "प्रश्न सुरक्षित किया गया!")
                                            "DUPLICATE_OPTIONS" -> bi(lang, "All 4 options must be filled and unique.", "सभी 4 विकल्प अलग और भरे होने चाहिए।")
                                            "EMPTY_EXPLANATION" -> bi(lang, "Please include a clear explanation.", "कृपया स्पष्ट व्याख्या लिखें।")
                                            else -> bi(lang, "Please enter a valid question.", "कृपया मान्य प्रश्न दर्ज करें।")
                                        },
                                        color = if (ok) EmeraldMint else CoralRose,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MathTopic.entries.forEach { t ->
                                    FilterChip(selected = topic == t, onClick = { topic = t; onClearMessage() }, label = { Text(bi(lang, t.titleEn, t.titleHi)) })
                                }
                            }
                            OutlinedTextField(value = qEn, onValueChange = { qEn = it; onClearMessage() }, label = { Text("Question (English)*") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = qHi, onValueChange = { qHi = it }, label = { Text("प्रश्न (हिन्दी - optional)") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A*") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B*") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C*") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D*") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                            Text(bi(lang, "Correct Answer", "सही विकल्प"), style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("A", "B", "C", "D").forEachIndexed { i, lbl ->
                                    FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text(lbl) })
                                }
                            }
                            OutlinedTextField(value = expEn, onValueChange = { expEn = it }, label = { Text("Step-by-step Explanation*") }, modifier = Modifier.fillMaxWidth())
                            TactileButton(
                                onClick = {
                                    onAddQuestion(topic, cls, difficulty, qEn, qHi, optA, optB, optC, optD, correctIdx, expEn, expEn)
                                    if (qEn.length >= 3 && listOf(optA, optB, optC, optD).all { it.isNotBlank() } && expEn.length >= 3) {
                                        qEn = ""; qHi = ""; optA = ""; optB = ""; optC = ""; optD = ""; expEn = ""
                                    }
                                },
                                containerColor = VioletPrism
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(bi(lang, "Validate & Save Question", "सत्यापित करें और सहेजें"), color = Color.White, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }

                items(customQuestions, key = { it.id }) { cq ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cq.questionEn, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Ans: ${listOf(cq.optionA, cq.optionB, cq.optionC, cq.optionD)[cq.correctIndex.coerceIn(0, 3)]} • ${cq.topicId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldMint
                                )
                            }
                            IconButton(onClick = { onDeleteQuestion(cq.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete question", tint = CoralRose)
                            }
                        }
                    }
                }
            }
        }
    }
}
