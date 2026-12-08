package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.bi
import com.example.ui.QuizSessionState
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.MathAcademy3DCanvas
import com.example.ui.components.StarRatingRow
import com.example.ui.components.TactileButton
import com.example.ui.theme.AcademyIndigo
import com.example.ui.theme.AcademyIndigoMid
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint

@Composable
fun QuizGameplayScreen(
    state: QuizSessionState,
    lang: String,
    graphicsQuality: String,
    onSelectOption: (Int) -> Unit,
    onRevealHint: () -> Unit,
    onNext: () -> Unit,
    onSpeak: (String) -> Unit,
    onShareReport: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val haptic = LocalHapticFeedback.current

    if (state.isFinished) {
        QuizResultSummaryView(
            state = state,
            lang = lang,
            graphicsQuality = graphicsQuality,
            onShareReport = onShareReport,
            onDone = onClose
        )
        return
    }

    val question = state.currentQuestion ?: return
    val progress = ((state.currentIndex + if (state.isAnswered) 1 else 0).toFloat() / state.questions.size.coerceAtLeast(1))
    val optionLabels = listOf("A", "B", "C", "D")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top Bar: Close, Title, Progress, Streak, Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("quiz_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = bi(lang, "Exit session", "बाहर निकलें"))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bi(lang, state.titleEn, state.titleHi),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
                    )
                    Text(
                        text = "${bi(lang, "Question", "प्रश्न")} ${state.currentIndex + 1} / ${state.questions.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.streak >= 2) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CoralRose.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = CoralRose, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("${state.streak}×", style = MaterialTheme.typography.labelMedium, color = CoralRose)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${state.score} pts",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(50)),
                color = CobaltPrimary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            // Countdown Timer Bar (if timed mode)
            if (state.secondsPerQuestion != null) {
                Spacer(Modifier.height(10.dp))
                val isLow = state.remainingSeconds <= 5
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (isLow) CoralRose else AmberGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${state.remainingSeconds}s",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isLow) CoralRose else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = bi(lang, question.source.labelEn, question.source.labelHi),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = bi(lang, "Untimed • Learn freely", "बिना टाइमर • आराम से सीखें"),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldMint
                    )
                    Text(
                        text = bi(lang, question.source.labelEn, question.source.labelHi),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Question Stage Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = AcademyIndigo),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        MathAcademy3DCanvas(
                            modifier = Modifier
                                .matchParentSize(),
                            graphicsQuality = if (graphicsQuality == "HIGH") "MEDIUM" else "LOW"
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = question.topic.accent.copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = "${question.topic.symbol} ${bi(lang, question.topic.titleEn, question.topic.titleHi)} • ${bi(lang, question.difficulty.labelEn, question.difficulty.labelHi)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Row {
                                    if (!state.isAnswered && question.hint(lang).isNotBlank() && !state.showHint) {
                                        IconButton(
                                            onClick = onRevealHint,
                                            modifier = Modifier.testTag("quiz_hint_button")
                                        ) {
                                            Icon(
                                                Icons.Rounded.Lightbulb,
                                                contentDescription = bi(lang, "Show hint", "संकेत देखें"),
                                                tint = AmberGold
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onSpeak(question.text(lang)) },
                                        modifier = Modifier.testTag("quiz_speak_button")
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = bi(lang, "Read question aloud", "प्रश्न सुनें"),
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = question.text(lang),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                            AnimatedVisibility(visible = state.showHint && !state.isAnswered) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AmberGold.copy(alpha = 0.2f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    Text(
                                        text = "${bi(lang, "Hint", "संकेत")}: ${question.hint(lang)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AmberGold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4 Tactile Multiple-Choice Options
                question.options.forEachIndexed { idx, optText ->
                    val isSelected = state.selectedOptionIndex == idx
                    val isCorrect = idx == question.correctIndex
                    val borderColor = when {
                        !state.isAnswered -> MaterialTheme.colorScheme.outline
                        isCorrect -> EmeraldMint
                        isSelected && !isCorrect -> CoralRose
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }
                    val bgColor = when {
                        !state.isAnswered -> MaterialTheme.colorScheme.surface
                        isCorrect -> EmeraldMint.copy(alpha = 0.16f)
                        isSelected && !isCorrect -> CoralRose.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                    }
                    val badgeColor = when {
                        !state.isAnswered -> CobaltPrimary.copy(alpha = 0.14f)
                        isCorrect -> EmeraldMint
                        isSelected && !isCorrect -> CoralRose
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val badgeTextColor = when {
                        !state.isAnswered -> CobaltPrimary
                        isCorrect || isSelected -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .border(if (state.isAnswered && (isCorrect || isSelected)) 2.5.dp else 1.2.dp, borderColor, RoundedCornerShape(20.dp))
                            .clickable(enabled = !state.isAnswered) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelectOption(idx)
                            }
                            .testTag("quiz_option_$idx"),
                        color = bgColor,
                        shadowElevation = if (!state.isAnswered) 2.dp else 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = optionLabels[idx],
                                    style = MaterialTheme.typography.titleSmall,
                                    color = badgeTextColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            if (state.isAnswered && isCorrect) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldMint)
                            } else if (state.isAnswered && isSelected && !isCorrect) {
                                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = CoralRose)
                            }
                        }
                    }
                }

                // Detailed Bilingual Step-by-Step Explanation after Answering
                AnimatedVisibility(
                    visible = state.isAnswered,
                    enter = fadeIn() + expandVertically()
                ) {
                    val gotRight = state.selectedOptionIndex == question.correctIndex
                    val tone = if (gotRight) EmeraldMint else CoralRose
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = tone.copy(alpha = 0.12f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when {
                                        gotRight -> bi(lang, "Correct! Great job!", "सही उत्तर! शाबाश!")
                                        state.timedOut -> bi(lang, "Time's up! Answer: ${question.correctAnswer}", "समय समाप्त! उत्तर: ${question.correctAnswer}")
                                        else -> bi(lang, "Not quite! Answer: ${question.correctAnswer}", "गलत उत्तर! सही उत्तर: ${question.correctAnswer}")
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tone
                                )
                                IconButton(onClick = { onSpeak(question.explanation(lang)) }) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = bi(lang, "Listen to explanation", "व्याख्या सुनें"),
                                        tint = tone
                                    )
                                }
                            }
                            Text(
                                text = question.explanation(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Bottom Next Button
            if (state.isAnswered) {
                Spacer(Modifier.height(10.dp))
                val isLast = state.currentIndex + 1 >= state.questions.size
                TactileButton(
                    onClick = onNext,
                    containerColor = if (state.selectedOptionIndex == question.correctIndex) EmeraldMint else CobaltPrimary,
                    modifier = Modifier.testTag("quiz_next_button")
                ) {
                    Text(
                        text = if (isLast) bi(lang, "View Results", "परिणाम देखें")
                        else bi(lang, "Next Question", "अगला प्रश्न"),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun QuizResultSummaryView(
    state: QuizSessionState,
    lang: String,
    graphicsQuality: String,
    onShareReport: () -> Unit,
    onDone: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(AcademyIndigo, AcademyIndigoMid, MaterialTheme.colorScheme.background)
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        if (state.earnedStars >= 1 && graphicsQuality != "LOW") {
            ConfettiCelebrationOverlay(modifier = Modifier.fillMaxSize())
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(AmberGold.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = when (state.earnedStars) {
                    3 -> bi(lang, "Outstanding Mastery!", "शानदार प्रदर्शन!")
                    2 -> bi(lang, "Great Victory!", "बहुत बढ़िया जीत!")
                    1 -> bi(lang, "Level Cleared!", "स्तर पूरा हुआ!")
                    else -> bi(lang, "Keep Practicing!", "अभ्यास जारी रखें!")
                },
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            StarRatingRow(stars = state.earnedStars, starSize = 38.dp)
            Spacer(Modifier.height(18.dp))

            // Scorecard Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = bi(lang, state.titleEn, state.titleHi),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryMetric(bi(lang, "Score", "स्कोर"), "${state.score}", CobaltPrimary)
                        SummaryMetric(bi(lang, "Correct", "सही"), "${state.correctCount}/${state.questions.size}", EmeraldMint)
                        SummaryMetric(bi(lang, "Accuracy", "सटीकता"), "${state.accuracyPercent}%", AmberGold)
                        SummaryMetric(bi(lang, "Streak", "स्ट्रीक"), "${state.maxStreak}×", CoralRose)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = CobaltPrimary.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = CobaltPrimary)
                                Spacer(Modifier.width(4.dp))
                                Text("+${state.earnedXp} XP", style = MaterialTheme.typography.titleMedium, color = CobaltPrimary)
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = AmberGold.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = AmberGold)
                                Spacer(Modifier.width(4.dp))
                                Text("+${state.earnedCoins}", style = MaterialTheme.typography.titleMedium, color = AmberGold)
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = bi(lang, "Answer Review", "उत्तर समीक्षा"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    state.records.forEachIndexed { idx, rec ->
                        val c = if (rec.isCorrect) EmeraldMint else CoralRose
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = c.copy(alpha = 0.08f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (rec.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = null,
                                        tint = c,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "${idx + 1}. ${rec.question.text(lang)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (!rec.isCorrect) {
                                    val chosen = rec.selectedIndex?.let { rec.question.options.getOrNull(it) } ?: "Time Up"
                                    Text(
                                        text = "${bi(lang, "Your answer", "आपका उत्तर")}: $chosen  •  ${bi(lang, "Correct", "सही")}: ${rec.question.correctAnswer}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CoralRose,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                Text(
                                    text = rec.question.explanation(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onShareReport,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(bi(lang, "Share Progress Report", "प्रगति रिपोर्ट साझा करें"))
            }
            Spacer(Modifier.height(10.dp))
            TactileButton(
                onClick = onDone,
                containerColor = EmeraldMint,
                modifier = Modifier.testTag("quiz_done_button")
            ) {
                Text(
                    bi(lang, "Back to Academy", "अकादमी लौटें"),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
