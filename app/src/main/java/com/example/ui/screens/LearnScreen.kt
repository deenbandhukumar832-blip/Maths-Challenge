package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.domain.ConceptLessonCatalog
import com.example.domain.Difficulty
import com.example.domain.MathTopic
import com.example.domain.bi
import com.example.ui.components.TactileButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.VioletPrism

@Composable
fun LearnScreen(
    user: UserProfile,
    onStartLearnTopic: (MathTopic, Difficulty) -> Unit,
    onOpenTablesExplorer: () -> Unit,
    onSpeakLesson: (String) -> Unit,
    contentPadding: PaddingValues
) {
    val lang = user.language
    var expandedTopic by remember { mutableStateOf<MathTopic?>(MathTopic.ADDITION) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = bi(lang, "3D Learning Classroom", "3D शिक्षण कक्षा"),
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = bi(
                        lang,
                        "Untimed, step-by-step explanations with English & Hindi voice narration.",
                        "बिना टाइमर के चरण-दर-चरण सीखें और हिंदी/अंग्रेज़ी में सुनें।"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Interactive Tables 1-20 Shortcut Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenTablesExplorer() }
                        .testTag("open_tables_explorer_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = VioletPrism)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.GridOn, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bi(lang, "Times Tables Lab (1 – 20)", "पहाड़ा प्रयोगशाला (1 – 20)"),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = bi(lang, "Tap any table to read & listen aloud", "किसी भी पहाड़े को पढ़ें और सुनें"),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = AmberGold)
                    }
                }
            }

            item {
                Text(
                    text = bi(lang, "Core Fundamental Arithmetic (5 Topics)", "मूल अंकगणित (5 मुख्य विषय)"),
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldMint,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(MathTopic.coreFive) { topic ->
                TopicLessonCard(
                    topic = topic,
                    lang = lang,
                    isExpanded = expandedTopic == topic,
                    onToggleExpand = { expandedTopic = if (expandedTopic == topic) null else topic },
                    onStart = { diff -> onStartLearnTopic(topic, diff) },
                    onSpeak = onSpeakLesson
                )
            }

            item {
                Text(
                    text = bi(lang, "Intermediate, Secondary & Advanced (Class 4–12)", "माध्यमिक और उच्च गणित (कक्षा 4–12)"),
                    style = MaterialTheme.typography.titleMedium,
                    color = CobaltPrimary,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            items(MathTopic.entries.filter { !it.isCoreArithmetic }) { topic ->
                TopicLessonCard(
                    topic = topic,
                    lang = lang,
                    isExpanded = expandedTopic == topic,
                    onToggleExpand = { expandedTopic = if (expandedTopic == topic) null else topic },
                    onStart = { diff -> onStartLearnTopic(topic, diff) },
                    onSpeak = onSpeakLesson
                )
            }
        }
    }
}

@Composable
private fun TopicLessonCard(
    topic: MathTopic,
    lang: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onStart: (Difficulty) -> Unit,
    onSpeak: (String) -> Unit
) {
    val lesson = remember(topic) { ConceptLessonCatalog.forTopic(topic) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(topic.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(topic.symbol, style = MaterialTheme.typography.headlineMedium, color = topic.accent)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bi(lang, topic.titleEn, topic.titleHi),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = bi(lang, topic.descEn, topic.descHi),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = bi(lang, "Expand lesson", "पाठ खोलें")
                )
            }

            if (isExpanded) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = topic.accent.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bi(lang, lesson.ruleTitleEn, lesson.ruleTitleHi),
                                style = MaterialTheme.typography.titleSmall,
                                color = topic.accent
                            )
                            IconButton(
                                onClick = {
                                    val spoken = bi(
                                        lang,
                                        "${lesson.ruleTitleEn}. ${lesson.stepsEn.joinToString(" ")} ${lesson.tipEn}",
                                        "${lesson.ruleTitleHi}। ${lesson.stepsHi.joinToString(" ")} ${lesson.tipHi}"
                                    )
                                    onSpeak(spoken)
                                }
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = bi(lang, "Listen to explanation", "व्याख्या सुनें"),
                                    tint = topic.accent
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = lesson.formula,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        val steps = if (lang == "hi") lesson.stepsHi else lesson.stepsEn
                        steps.forEachIndexed { i, step ->
                            Text(
                                text = "${i + 1}. $step",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = bi(lang, lesson.tipEn, lesson.tipHi),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TactileButton(
                        onClick = { onStart(Difficulty.EASY) },
                        containerColor = topic.accent,
                        modifier = Modifier.weight(1f).testTag("learn_start_${topic.id}")
                    ) {
                        Text(bi(lang, "Start Guided (Easy)", "सीखना शुरू करें"), color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                    TactileButton(
                        onClick = { onStart(Difficulty.MEDIUM) },
                        containerColor = CobaltPrimary,
                        modifier = Modifier.weight(0.75f)
                    ) {
                        Text(bi(lang, "Medium", "मध्यम"), color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
