package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.bi
import com.example.ui.DuelSessionState
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.TactileButton
import com.example.ui.theme.AcademyIndigo
import com.example.ui.theme.AcademyIndigoMid
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.SkyCyan

@Composable
fun DuelGameplayScreen(
    state: DuelSessionState,
    lang: String,
    onSelectOption: (Int) -> Unit,
    onNextStep: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    if (state.isFinished) {
        val winner = when {
            state.p1Score > state.p2Score -> "${state.player1Name} ${bi(lang, "Wins!", "विजेता!")}"
            state.p2Score > state.p1Score -> "${state.player2Name} ${bi(lang, "Wins!", "विजेता!")}"
            else -> bi(lang, "It's a Draw!", "मुकाबला बराबर!")
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(AcademyIndigo, AcademyIndigoMid))),
            contentAlignment = Alignment.Center
        ) {
            ConfettiCelebrationOverlay(modifier = Modifier.fillMaxSize())
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .padding(24.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(winner, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DuelScoreTile(state.player1Name, state.p1Score, state.p1Correct, state.totalPerPlayer, CobaltPrimary, Modifier.weight(1f))
                        DuelScoreTile(state.player2Name, state.p2Score, state.p2Correct, state.totalPerPlayer, SkyCyan, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(22.dp))
                    TactileButton(onClick = onClose, containerColor = EmeraldMint) {
                        Text(bi(lang, "Finish Duel", "समाप्त करें"), color = Color.White, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        return
    }

    if (state.waitingForHandoff) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(AcademyIndigo, SkyCyan.copy(alpha = 0.7f)))),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(24.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(SkyCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = SkyCyan, modifier = Modifier.size(36.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = bi(lang, "${state.player1Name} finished!", "${state.player1Name} की बारी पूरी!"),
                        style = MaterialTheme.typography.titleMedium,
                        color = CobaltPrimary
                    )
                    Text(
                        text = "${state.p1Score} pts (${state.p1Correct}/${state.totalPerPlayer})",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = bi(
                            lang,
                            "Pass the device to ${state.player2Name}!",
                            "अब डिवाइस ${state.player2Name} को दें!"
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    TactileButton(onClick = onNextStep, containerColor = SkyCyan) {
                        Text(
                            bi(lang, "Start ${state.player2Name}'s Turn", "${state.player2Name} की बारी शुरू करें"),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
        return
    }

    val q = state.currentQuestion ?: return
    val activeColor = if (state.activePlayer == 1) CobaltPrimary else SkyCyan
    val activeName = if (state.activePlayer == 1) state.player1Name else state.player2Name

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = bi(lang, "Close duel", "बंद करें"))
                }
                Text(
                    text = "$activeName • ${state.currentIndex + 1}/${state.totalPerPlayer}",
                    style = MaterialTheme.typography.titleLarge,
                    color = activeColor,
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = RoundedCornerShape(50), color = if (state.remainingSeconds <= 5) CoralRose.copy(alpha = 0.16f) else AmberGold.copy(alpha = 0.18f)) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = if (state.remainingSeconds <= 5) CoralRose else AmberGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${state.remainingSeconds}s", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = CobaltPrimary.copy(alpha = if (state.activePlayer == 1) 0.18f else 0.06f)
                ) {
                    Text(
                        "${state.player1Name}: ${state.p1Score}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(10.dp),
                        textAlign = TextAlign.Center
                    )
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = SkyCyan.copy(alpha = if (state.activePlayer == 2) 0.18f else 0.06f)
                ) {
                    Text(
                        "${state.player2Name}: ${state.p2Score}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(10.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = activeColor)
            ) {
                Text(
                    text = q.text(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            q.options.forEachIndexed { idx, opt ->
                val isSel = state.selectedOption == idx
                val isRight = idx == q.correctIndex
                val bg = when {
                    !state.isAnswered -> MaterialTheme.colorScheme.surface
                    isRight -> EmeraldMint.copy(alpha = 0.18f)
                    isSel -> CoralRose.copy(alpha = 0.18f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val stroke = when {
                    !state.isAnswered -> MaterialTheme.colorScheme.outline
                    isRight -> EmeraldMint
                    isSel -> CoralRose
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, stroke, RoundedCornerShape(18.dp))
                        .clickable(enabled = !state.isAnswered) { onSelectOption(idx) },
                    color = bg
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            if (state.isAnswered) {
                TactileButton(onClick = onNextStep, containerColor = activeColor) {
                    Text(
                        bi(lang, "Continue", "आगे बढ़ें"),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun DuelScoreTile(
    name: String,
    score: Int,
    correct: Int,
    total: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text("$score", style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
            Text("$correct / $total", style = MaterialTheme.typography.labelSmall)
        }
    }
}
