package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LevelProgress
import com.example.data.MathsRepository
import com.example.data.UserProfile
import com.example.domain.ChallengeLevelCatalog
import com.example.domain.ChallengeLevelDef
import com.example.domain.ClassTier
import com.example.domain.MathTopic
import com.example.domain.VerifiedArithmeticBank
import com.example.domain.bi
import com.example.ui.components.AvatarBadge
import com.example.ui.components.HudStatPill
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.MathAcademy3DCanvas
import com.example.ui.components.TactileButton
import com.example.ui.theme.AcademyIndigo
import com.example.ui.theme.AcademyIndigoMid
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.VioletPrism

@Composable
fun AcademyHomeScreen(
    user: UserProfile,
    levels: List<LevelProgress>,
    unreviewedMistakes: Int,
    onLanguageToggle: (String) -> Unit,
    onClassSelected: (Int) -> Unit,
    onStartDaily: () -> Unit,
    onContinueLevel: (ChallengeLevelDef) -> Unit,
    onOpenLearn: () -> Unit,
    onStartVerifiedBankPractice: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenExams: () -> Unit,
    onStartPuzzle: () -> Unit,
    onOpenDuel: () -> Unit,
    onOpenMistakes: () -> Unit,
    onQuickTopicPractice: (MathTopic) -> Unit,
    contentPadding: PaddingValues
) {
    val lang = user.language
    val dailyDone = user.lastDailyDate == MathsRepository.todayDateKey()
    val nextLevelNum = levels.filter { it.unlocked }.maxOfOrNull { it.levelNumber } ?: 1
    val nextLevelDef = ChallengeLevelCatalog.levels.firstOrNull { it.number == nextLevelNum }
        ?: ChallengeLevelCatalog.levels.first()
    val tier = ClassTier.forClass(user.classLevel)
    val xpInRank = user.xp % 250

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. 3D Mathematics Academy Hero Stage
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_academy_hero_1796724145868),
                        contentDescription = "Mathematics Academy 3D Campus",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        AcademyIndigo.copy(alpha = 0.72f),
                                        AcademyIndigo.copy(alpha = 0.30f),
                                        AcademyIndigo.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    MathAcademy3DCanvas(
                        modifier = Modifier.fillMaxSize(),
                        graphicsQuality = user.graphicsQuality
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = contentPadding.calculateTopPadding() + 12.dp,
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 16.dp
                            ),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Greeting + Language Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarBadge(user.name, user.avatarIndex, size = 44.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = bi(lang, "Welcome, ${user.name}!", "स्वागत है, ${user.name}!"),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                    Text(
                                        text = bi(
                                            lang,
                                            "Rank Lv.${user.academyRankLevel} • Class ${user.classLevel} (${user.board})",
                                            "रैंक स्तर ${user.academyRankLevel} • कक्षा ${user.classLevel} (${user.board})"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            LanguageTogglePill(
                                language = lang,
                                onToggle = onLanguageToggle,
                                modifier = Modifier.testTag("home_language_toggle")
                            )
                        }

                        // HUD Pills Row
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HudStatPill(Icons.Rounded.Bolt, "${user.xp} XP", CobaltPrimary)
                            HudStatPill(Icons.Rounded.MonetizationOn, "${user.coins}", AmberGold)
                            HudStatPill(Icons.Rounded.Star, "${user.totalStars}/${ChallengeLevelCatalog.levels.size * 3}", AmberGold)
                            HudStatPill(Icons.Rounded.LocalFireDepartment, "${user.currentStreak}", CoralRose)
                        }

                        // Next Level Quick Continue CTA
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = bi(lang, "Next Rank Progress", "अगले रैंक की प्रगति"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "$xpInRank / 250 XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (xpInRank / 250f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = AmberGold,
                                trackColor = Color.White.copy(alpha = 0.22f)
                            )
                            Spacer(Modifier.height(12.dp))
                            TactileButton(
                                onClick = { onContinueLevel(nextLevelDef) },
                                containerColor = AmberGold,
                                contentColor = AcademyIndigo,
                                modifier = Modifier.testTag("home_continue_level_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = AcademyIndigo)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = bi(
                                        lang,
                                        "Play Level ${nextLevelDef.number}: ${nextLevelDef.nameEn}",
                                        "खेलें स्तर ${nextLevelDef.number}: ${nextLevelDef.nameHi}"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AcademyIndigo
                                )
                            }
                        }
                    }
                }
            }

            // 2. Daily Challenge Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onStartDaily() }
                        .testTag("daily_challenge_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (dailyDone) EmeraldMint.copy(alpha = 0.14f) else AcademyIndigoMid
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(if (dailyDone) EmeraldMint else AmberGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (dailyDone) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (dailyDone) Color.White else AcademyIndigo,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bi(lang, "Daily Challenge", "दैनिक चुनौती"),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (dailyDone) MaterialTheme.colorScheme.onSurface else Color.White
                            )
                            Text(
                                text = if (dailyDone) {
                                    bi(lang, "Completed today! Tap to replay for practice.", "आज पूरा हुआ! अभ्यास के लिए फिर खेलें।")
                                } else {
                                    bi(lang, "8 timed questions • +160 XP & +65 Coins", "8 प्रश्न • +160 XP और +65 सिक्के")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (dailyDone) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (dailyDone) EmeraldMint else AmberGold
                        )
                    }
                }
            }

            // 3. Class-Wise Quick Selector (Class 1–12)
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bi(lang, "Your Class Level", "आपकी कक्षा"),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = bi(lang, tier.subtitleEn, tier.subtitleHi),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 1..12) {
                            FilterChip(
                                selected = user.classLevel == c,
                                onClick = { onClassSelected(c) },
                                label = { Text(bi(lang, "Class $c", "कक्षा $c")) }
                            )
                        }
                    }
                }
            }

            // 4. Fundamental Arithmetic 5 Core Topics Strip
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bi(lang, "Fundamental Arithmetic", "मूल अंकगणित"),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = bi(lang, "${VerifiedArithmeticBank.questions.size} Verified Qs", "${VerifiedArithmeticBank.questions.size} सत्यापित प्रश्न"),
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldMint
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MathTopic.coreFive.forEach { topic ->
                            Surface(
                                modifier = Modifier
                                    .width(126.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onQuickTopicPractice(topic) }
                                    .testTag("quick_topic_${topic.id}"),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 3.dp,
                                shadowElevation = 2.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(topic.accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = topic.symbol,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = topic.accent
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = bi(lang, topic.titleEn, topic.titleHi),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = bi(lang, "Quick Practice", "त्वरित अभ्यास"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Academy Worlds / All Game Modes Grid
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = bi(lang, "Explore Academy Modes", "अकादमी मोड चुनें"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModeTileCard(
                            title = bi(lang, "Learning", "सीखें"),
                            subtitle = bi(lang, "Step-by-step untimed", "बिना टाइमर सीखें"),
                            icon = Icons.Rounded.School,
                            accent = EmeraldMint,
                            onClick = onOpenLearn,
                            modifier = Modifier.weight(1f).testTag("mode_learn_card")
                        )
                        ModeTileCard(
                            title = bi(lang, "100 Bank", "100 प्रश्न बैंक"),
                            subtitle = bi(lang, "Verified arithmetic", "सत्यापित अंकगणित"),
                            icon = Icons.Rounded.Calculate,
                            accent = CobaltPrimary,
                            onClick = onStartVerifiedBankPractice,
                            modifier = Modifier.weight(1f).testTag("mode_bank_card")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModeTileCard(
                            title = bi(lang, "Challenge", "चुनौती स्तर"),
                            subtitle = bi(lang, "12 timed 3D levels", "12 स्तर और सितारे"),
                            icon = Icons.Rounded.Bolt,
                            accent = AmberGold,
                            onClick = onOpenLevels,
                            modifier = Modifier.weight(1f).testTag("mode_levels_card")
                        )
                        ModeTileCard(
                            title = bi(lang, "Exam Hall", "परीक्षा कक्ष"),
                            subtitle = bi(lang, "Mock & topic tests", "मॉक टेस्ट व रिपोर्ट"),
                            icon = Icons.Rounded.Assignment,
                            accent = CoralRose,
                            onClick = onOpenExams,
                            modifier = Modifier.weight(1f).testTag("mode_exams_card")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModeTileCard(
                            title = bi(lang, "Puzzle Lab", "पहेली लैब"),
                            subtitle = bi(lang, "Patterns & logic", "पैटर्न और तर्क"),
                            icon = Icons.Rounded.Extension,
                            accent = VioletPrism,
                            onClick = onStartPuzzle,
                            modifier = Modifier.weight(1f).testTag("mode_puzzle_card")
                        )
                        ModeTileCard(
                            title = bi(lang, "1v1 Duel", "1v1 मुकाबला"),
                            subtitle = bi(lang, "Pass & play battle", "दोस्तों से खेलें"),
                            icon = Icons.Rounded.Groups,
                            accent = SkyCyan,
                            onClick = onOpenDuel,
                            modifier = Modifier.weight(1f).testTag("mode_duel_card")
                        )
                    }

                    // Mistake Review Quick Bar
                    if (unreviewedMistakes > 0) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenMistakes() }
                                .testTag("home_mistakes_banner"),
                            color = CoralRose.copy(alpha = 0.10f)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.HistoryEdu, contentDescription = null, tint = CoralRose)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bi(
                                            lang,
                                            "Review $unreviewedMistakes saved mistake(s)",
                                            "$unreviewedMistakes गलतियों की समीक्षा करें"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CoralRose
                                    )
                                    Text(
                                        text = bi(lang, "Turn past errors into mastery!", "गलतियों से सीखकर निपुण बनें!"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = CoralRose)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeTileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
