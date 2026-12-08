package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserProfile
import com.example.domain.Difficulty
import com.example.domain.MathTopic
import com.example.domain.VerifiedArithmeticBank
import com.example.domain.bi
import com.example.ui.components.AvatarBadge
import com.example.ui.components.TactileButton
import com.example.ui.theme.AcademyIndigo
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VioletPrism

@Composable
fun CompeteScreen(
    user: UserProfile,
    allUsers: List<UserProfile>,
    initialSubTab: Int = 0,
    onStartPractice: (List<MathTopic>, Int, Difficulty, Int, Boolean) -> Unit,
    onStartExam: (String, String, List<MathTopic>, Int, Difficulty, Int, Int) -> Unit,
    onStartPuzzle: () -> Unit,
    onStartDuel: (String, String, MathTopic?, Difficulty) -> Unit,
    onOpenExamHistory: () -> Unit,
    contentPadding: PaddingValues
) {
    val lang = user.language
    var tabIndex by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }
    val tabs = listOf(
        bi(lang, "Practice", "अभ्यास"),
        bi(lang, "Exams", "परीक्षा"),
        bi(lang, "Puzzles", "पहेलियाँ"),
        bi(lang, "1v1 Duel", "1v1 मुकाबला"),
        bi(lang, "Ranks", "रैंक")
    )

    // Practice builder state
    var selectedTopics by remember { mutableStateOf(MathTopic.coreFive.toSet()) }
    var practiceDiff by remember { mutableStateOf(Difficulty.MEDIUM) }
    var practiceCount by remember { mutableIntStateOf(10) }
    var useVerifiedBankOnly by remember { mutableStateOf(false) }

    // Duel setup state
    var p1Name by remember(user.name) { mutableStateOf(user.name) }
    var p2Name by remember { mutableStateOf(bi(lang, "Friend", "मित्र")) }
    var duelTopic by remember { mutableStateOf<MathTopic?>(null) }
    var duelDiff by remember { mutableStateOf(Difficulty.EASY) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = bi(lang, "Practice, Exams & Arena", "अभ्यास, परीक्षा और अखाड़ा"),
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
                Spacer(Modifier.height(8.dp))
                ScrollableTabRow(
                    selectedTabIndex = tabIndex,
                    edgePadding = 16.dp,
                    containerColor = Color.Transparent
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = tabIndex == idx,
                            onClick = { tabIndex = idx },
                            modifier = Modifier.testTag("compete_tab_$idx"),
                            text = { Text(title, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }

            when (tabIndex) {
                0 -> {
                    // PRACTICE MODE
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = bi(lang, "Custom Practice Builder", "कस्टम अभ्यास सेटअप"),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = bi(
                                        lang,
                                        "Untimed practice with instant step-by-step explanations.",
                                        "बिना टाइमर के अभ्यास और तुरंत स्पष्ट व्याख्या।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bi(
                                                lang,
                                                "Verified 100-Q Arithmetic Bank Only",
                                                "केवल 100 सत्यापित अंकगणित बैंक"
                                            ),
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "${VerifiedArithmeticBank.questions.size} " + bi(lang, "curated verified questions", "चयनित सत्यापित प्रश्न"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldMint
                                        )
                                    }
                                    Switch(
                                        checked = useVerifiedBankOnly,
                                        onCheckedChange = {
                                            useVerifiedBankOnly = it
                                            if (it) selectedTopics = MathTopic.coreFive.toSet()
                                        }
                                    )
                                }

                                Spacer(Modifier.height(12.dp))
                                Text(bi(lang, "Select Topics", "विषय चुनें"), style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                val availableTopics = if (useVerifiedBankOnly) MathTopic.coreFive else MathTopic.entries
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    availableTopics.forEach { t ->
                                        val isSel = t in selectedTopics
                                        FilterChip(
                                            selected = isSel,
                                            onClick = {
                                                selectedTopics = if (isSel && selectedTopics.size > 1) {
                                                    selectedTopics - t
                                                } else {
                                                    selectedTopics + t
                                                }
                                            },
                                            label = { Text("${t.symbol} ${bi(lang, t.titleEn, t.titleHi)}") }
                                        )
                                    }
                                }

                                Spacer(Modifier.height(12.dp))
                                Text(bi(lang, "Difficulty", "कठिनाई स्तर"), style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Difficulty.entries.forEach { d ->
                                        FilterChip(
                                            selected = practiceDiff == d,
                                            onClick = { practiceDiff = d },
                                            label = { Text(bi(lang, d.labelEn, d.labelHi)) }
                                        )
                                    }
                                }

                                Spacer(Modifier.height(12.dp))
                                Text(bi(lang, "Number of Questions", "प्रश्नों की संख्या"), style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(10, 15, 20, 30).forEach { cnt ->
                                        FilterChip(
                                            selected = practiceCount == cnt,
                                            onClick = { practiceCount = cnt },
                                            label = { Text("$cnt Qs") }
                                        )
                                    }
                                }

                                Spacer(Modifier.height(18.dp))
                                TactileButton(
                                    onClick = {
                                        onStartPractice(
                                            selectedTopics.toList(),
                                            user.classLevel,
                                            practiceDiff,
                                            practiceCount,
                                            useVerifiedBankOnly
                                        )
                                    },
                                    containerColor = CobaltPrimary,
                                    modifier = Modifier.testTag("start_practice_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        bi(lang, "Start Practice ($practiceCount Qs)", "अभ्यास शुरू करें ($practiceCount प्रश्न)"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // EXAM MODE
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = bi(
                                            lang,
                                            "All exam papers below are generated practice mock tests — separate from official board examination papers.",
                                            "नीचे दिए गए सभी टेस्ट अभ्यास हेतु निर्मित मॉक टेस्ट हैं, आधिकारिक बोर्ड परीक्षा पत्र नहीं।"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }

                            ExamPresetCard(
                                title = bi(lang, "Class ${user.classLevel} Full Mock Test", "कक्षा ${user.classLevel} पूर्ण मॉक टेस्ट"),
                                subtitle = bi(lang, "20 questions • 25s each • ${user.board} level", "20 प्रश्न • 25 सेकंड प्रति प्रश्न • ${user.board}"),
                                accent = CoralRose,
                                onStart = {
                                    val topics = when {
                                        user.classLevel <= 5 -> MathTopic.coreFive
                                        user.classLevel <= 8 -> MathTopic.coreFive + listOf(MathTopic.FRACTIONS_PERCENT, MathTopic.ALGEBRA, MathTopic.GEOMETRY)
                                        else -> MathTopic.entries
                                    }
                                    onStartExam(
                                        "Class ${user.classLevel} Mock Test",
                                        "कक्षा ${user.classLevel} मॉक टेस्ट",
                                        topics,
                                        user.classLevel,
                                        Difficulty.MEDIUM,
                                        20,
                                        25
                                    )
                                }
                            )

                            ExamPresetCard(
                                title = bi(lang, "Fundamental Arithmetic Test", "मूल अंकगणित परीक्षा"),
                                subtitle = bi(lang, "15 questions • 20s each • +, −, ×, ÷ & Tables", "15 प्रश्न • 20 सेकंड प्रति प्रश्न • +, −, ×, ÷"),
                                accent = EmeraldMint,
                                onStart = {
                                    onStartExam(
                                        "Fundamental Arithmetic Test",
                                        "मूल अंकगणित परीक्षा",
                                        MathTopic.coreFive,
                                        user.classLevel,
                                        Difficulty.MEDIUM,
                                        15,
                                        20
                                    )
                                }
                            )

                            ExamPresetCard(
                                title = bi(lang, "Rapid Fire Speed Exam", "रैपिड फ़ायर स्पीड टेस्ट"),
                                subtitle = bi(lang, "12 hard questions • 15s each • High XP", "12 कठिन प्रश्न • 15 सेकंड प्रति प्रश्न"),
                                accent = AmberGold,
                                onStart = {
                                    onStartExam(
                                        "Rapid Fire Speed Exam",
                                        "रैपिड फ़ायर स्पीड टेस्ट",
                                        MathTopic.coreFive,
                                        user.classLevel,
                                        Difficulty.HARD,
                                        12,
                                        15
                                    )
                                }
                            )

                            OutlinedButton(
                                onClick = onOpenExamHistory,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("view_exam_history_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Rounded.History, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(bi(lang, "View Past Scorecards & Export Report", "पिछले परिणाम देखें व रिपोर्ट साझा करें"))
                            }
                        }
                    }
                }

                2 -> {
                    // PUZZLE LAB
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.img_puzzle_lab_1796724146701),
                                        contentDescription = "3D Puzzle Laboratory",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, AcademyIndigo.copy(alpha = 0.85f))
                                                )
                                            )
                                    )
                                    Text(
                                        text = bi(lang, "3D Puzzle Laboratory", "3D पहेली प्रयोगशाला"),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(16.dp)
                                    )
                                }
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = bi(
                                            lang,
                                            "Challenge your logical thinking with 3 puzzle formats: Missing Operators (+ − × ÷), Number & Square Sequences, and Star Balance Scale Equations!",
                                            "तर्क शक्ति बढ़ाएँ: लुप्त चिह्न (+ − × ÷), संख्या व वर्ग पैटर्न, और संतुलन समीकरण पहेलियाँ!"
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    TactileButton(
                                        onClick = onStartPuzzle,
                                        containerColor = VioletPrism,
                                        modifier = Modifier.testTag("start_puzzle_lab_button")
                                    ) {
                                        Icon(Icons.Rounded.Extension, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            bi(lang, "Launch 8 Brain Puzzles", "8 दिमागी पहेलियाँ शुरू करें"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // 1v1 LOCAL PASS-AND-PLAY DUEL
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = SkyCyan, modifier = Modifier.size(28.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            bi(lang, "1v1 Pass & Play Battle", "1v1 आमने-सामने मुकाबला"),
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            bi(lang, "5 timed rounds each on this device", "इसी डिवाइस पर 5-5 राउंड"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                OutlinedTextField(
                                    value = p1Name,
                                    onValueChange = { if (it.length <= 20) p1Name = it },
                                    label = { Text(bi(lang, "Player 1 Name", "खिलाड़ी 1 का नाम")) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = p2Name,
                                    onValueChange = { if (it.length <= 20) p2Name = it },
                                    label = { Text(bi(lang, "Player 2 Name", "खिलाड़ी 2 का नाम")) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(bi(lang, "Topic", "विषय"), style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = duelTopic == null,
                                        onClick = { duelTopic = null },
                                        label = { Text(bi(lang, "Mixed", "मिश्रित")) }
                                    )
                                    MathTopic.coreFive.forEach { t ->
                                        FilterChip(
                                            selected = duelTopic == t,
                                            onClick = { duelTopic = t },
                                            label = { Text(bi(lang, t.titleEn, t.titleHi)) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(bi(lang, "Difficulty", "कठिनाई"), style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Difficulty.entries.forEach { d ->
                                        FilterChip(
                                            selected = duelDiff == d,
                                            onClick = { duelDiff = d },
                                            label = { Text(bi(lang, d.labelEn, d.labelHi)) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(18.dp))
                                TactileButton(
                                    onClick = { onStartDuel(p1Name, p2Name, duelTopic, duelDiff) },
                                    containerColor = SkyCyan,
                                    modifier = Modifier.testTag("start_duel_button")
                                ) {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        bi(lang, "Start 1v1 Duel!", "1v1 मुकाबला शुरू करें!"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                4 -> {
                    // LOCAL LEADERBOARD HALL
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = bi(
                                        lang,
                                        "Device Hall of Fame — ranks all accounts saved locally on this device.",
                                        "डिवाइस लीडरबोर्ड — इस डिवाइस पर बने सभी खातों की रैंकिंग।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    itemsIndexed(allUsers) { idx, profile ->
                        val isMe = profile.id == user.id
                        val rankColor = when (idx) {
                            0 -> AmberGold
                            1 -> Color(0xFF94A3B8)
                            2 -> Color(0xFFCD7F32)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(rankColor.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = rankColor
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                AvatarBadge(profile.name, profile.avatarIndex, size = 40.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isMe) "${profile.name} (${bi(lang, "You", "आप")})" else profile.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = bi(
                                            lang,
                                            "Class ${profile.classLevel} • ${profile.accuracyPercent}% accuracy",
                                            "कक्षा ${profile.classLevel} • ${profile.accuracyPercent}% सटीकता"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${profile.xp} XP",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CobaltPrimary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                                        Text("${profile.totalStars}", style = MaterialTheme.typography.labelSmall)
                                    }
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
private fun ExamPresetCard(
    title: String,
    subtitle: String,
    accent: Color,
    onStart: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Assignment, contentDescription = null, tint = accent)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            TactileButton(
                onClick = onStart,
                containerColor = accent,
                contentColor = if (accent == AmberGold) AcademyIndigo else Color.White
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Start Timed Exam", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
