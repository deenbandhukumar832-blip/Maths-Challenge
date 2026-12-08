package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.domain.AchievementEvaluator
import com.example.domain.BoardCatalog
import com.example.domain.bi
import com.example.ui.components.AvatarBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.VioletPrism

@Composable
fun ProfileAndSettingsScreen(
    user: UserProfile,
    mistakeCount: Int,
    examCount: Int,
    customQuestionCount: Int,
    onUpdateUser: ((UserProfile) -> UserProfile) -> Unit,
    onLanguageChange: (String) -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenExamHistory: () -> Unit,
    onOpenTeacherStudio: () -> Unit,
    onShareReport: () -> Unit,
    onSignOut: () -> Unit,
    contentPadding: PaddingValues
) {
    val lang = user.language
    val unlockedBadges = AchievementEvaluator.evaluate(user, examCount).count { it.unlocked }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = bi(lang, "Profile & Settings", "प्रोफ़ाइल और सेटिंग्स"),
                    style = MaterialTheme.typography.headlineLarge
                )
            }

            // Student Identity & Stats Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarBadge(user.name, user.avatarIndex, size = 60.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.name, style = MaterialTheme.typography.headlineMedium)
                                Text(
                                    bi(
                                        lang,
                                        "Class ${user.classLevel} • ${user.board} • Rank Lv.${user.academyRankLevel}",
                                        "कक्षा ${user.classLevel} • ${user.board} • रैंक स्तर ${user.academyRankLevel}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatCol("${user.xp}", "XP", CobaltPrimary)
                            StatCol("${user.totalAnswered}", bi(lang, "Solved", "हल किए"), EmeraldMint)
                            StatCol("${user.accuracyPercent}%", bi(lang, "Accuracy", "सटीकता"), AmberGold)
                            StatCol("${user.bestStreak}×", bi(lang, "Best Streak", "स्ट्रीक"), CoralRose)
                        }
                    }
                }
            }

            // Navigation Tools Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        ProfileActionRow(
                            icon = Icons.Rounded.EmojiEvents,
                            tint = AmberGold,
                            title = bi(lang, "Achievements & Badges", "उपलब्धियाँ और बैज"),
                            subtitle = "$unlockedBadges / 8 ${bi(lang, "unlocked", "अनलॉक")}",
                            onClick = onOpenAchievements,
                            tag = "profile_achievements_row"
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        ProfileActionRow(
                            icon = Icons.Rounded.HistoryEdu,
                            tint = CoralRose,
                            title = bi(lang, "Mistake Review Notebook", "गलती समीक्षा पुस्तिका"),
                            subtitle = "$mistakeCount ${bi(lang, "items to review", "समीक्षा हेतु प्रश्न")}",
                            onClick = onOpenMistakes,
                            tag = "profile_mistakes_row"
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        ProfileActionRow(
                            icon = Icons.Rounded.History,
                            tint = CobaltPrimary,
                            title = bi(lang, "Exam & Session History", "परीक्षा व सत्र इतिहास"),
                            subtitle = "$examCount ${bi(lang, "completed sessions", "पूर्ण सत्र")}",
                            onClick = onOpenExamHistory,
                            tag = "profile_history_row"
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        ProfileActionRow(
                            icon = Icons.Rounded.Create,
                            tint = VioletPrism,
                            title = bi(lang, "Teacher Question Studio", "शिक्षक प्रश्न स्टूडियो"),
                            subtitle = "$customQuestionCount ${bi(lang, "custom questions added", "कस्टम प्रश्न")}",
                            onClick = onOpenTeacherStudio,
                            tag = "profile_studio_row"
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        ProfileActionRow(
                            icon = Icons.Rounded.Share,
                            tint = EmeraldMint,
                            title = bi(lang, "Export Progress Report", "प्रगति रिपोर्ट साझा करें"),
                            subtitle = bi(lang, "Share summary via text/email", "टेक्स्ट या ईमेल से भेजें"),
                            onClick = onShareReport,
                            tag = "profile_share_row"
                        )
                    }
                }
            }

            // Academic Preferences Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(bi(lang, "Language / भाषा", "भाषा / Language"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = lang == "en", onClick = { onLanguageChange("en") }, label = { Text("English") })
                            FilterChip(selected = lang == "hi", onClick = { onLanguageChange("hi") }, label = { Text("हिन्दी (Hindi)") })
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(bi(lang, "Class (1–12)", "कक्षा (1–12)"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 1..12) {
                                FilterChip(
                                    selected = user.classLevel == c,
                                    onClick = { onUpdateUser { it.copy(classLevel = c) } },
                                    label = { Text("$c") }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(bi(lang, "Board / Syllabus", "बोर्ड / पाठ्यक्रम"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BoardCatalog.boards.forEach { b ->
                                FilterChip(
                                    selected = user.board == b,
                                    onClick = { onUpdateUser { it.copy(board = b) } },
                                    label = { Text(b) }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(bi(lang, "3D Graphics Quality", "3D ग्राफ़िक्स गुणवत्ता"), style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("LOW" to bi(lang, "Low", "कम"), "MEDIUM" to bi(lang, "Medium", "मध्यम"), "HIGH" to bi(lang, "High", "उच्च")).forEach { (key, label) ->
                                FilterChip(
                                    selected = user.graphicsQuality == key,
                                    onClick = { onUpdateUser { it.copy(graphicsQuality = key) } },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
            }

            // Audio & Theme Toggles
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        ToggleRow(
                            icon = Icons.Rounded.MusicNote,
                            title = bi(lang, "Sound Effects", "ध्वनि प्रभाव"),
                            checked = user.soundEnabled,
                            onCheckedChange = { enabled -> onUpdateUser { it.copy(soundEnabled = enabled) } }
                        )
                        HorizontalDivider()
                        ToggleRow(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            title = bi(lang, "Auto Voice Narration (TTS)", "ऑटो वॉइस वाचन (TTS)"),
                            checked = user.ttsEnabled,
                            onCheckedChange = { enabled -> onUpdateUser { it.copy(ttsEnabled = enabled) } }
                        )
                        HorizontalDivider()
                        ToggleRow(
                            icon = Icons.Rounded.DarkMode,
                            title = bi(lang, "Starlight Dark Mode", "डार्क मोड"),
                            checked = user.darkMode,
                            onCheckedChange = { enabled -> onUpdateUser { it.copy(darkMode = enabled) } }
                        )
                    }
                }
            }

            // Switch Account / Sign Out
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CoralRose)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        bi(lang, "Switch Account / Sign Out", "खाता बदलें / लॉग आउट"),
                        color = CoralRose,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCol(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
