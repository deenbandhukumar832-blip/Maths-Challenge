package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.LevelProgress
import com.example.data.UserProfile
import com.example.domain.ChallengeLevelCatalog
import com.example.domain.ChallengeLevelDef
import com.example.domain.bi
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.AcademyIndigo
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.VioletPrism

@Composable
fun LevelsMapScreen(
    user: UserProfile,
    progressList: List<LevelProgress>,
    onStartLevel: (ChallengeLevelDef) -> Unit,
    contentPadding: PaddingValues
) {
    val lang = user.language
    val progressMap = progressList.associateBy { it.levelNumber }
    val totalStars = progressList.sumOf { it.stars }
    val maxStars = ChallengeLevelCatalog.levels.size * 3

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3D Challenge Arena Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_arena_challenge_1796724144822),
                        contentDescription = "3D Challenge Arena",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        AcademyIndigo.copy(alpha = 0.55f),
                                        AcademyIndigo.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(
                                top = contentPadding.calculateTopPadding() + 12.dp,
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 16.dp
                            )
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = AmberGold
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = AcademyIndigo, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$totalStars / $maxStars ${bi(lang, "Stars", "सितारे")}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AcademyIndigo,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = bi(lang, "Challenge Arena", "चुनौती अखाड़ा"),
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Text(
                            text = bi(
                                lang,
                                "Score 50%+ to earn a star and unlock the next 3D level.",
                                "अगला स्तर खोलने के लिए कम से कम 50% (1 सितारा) प्राप्त करें।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                    }
                }
            }

            itemsIndexed(ChallengeLevelCatalog.levels) { idx, levelDef ->
                val prog = progressMap[levelDef.number]
                val unlocked = levelDef.number == 1 || (prog?.unlocked == true)
                val stars = prog?.stars ?: 0
                val zoneColor = when (levelDef.number) {
                    in 1..3 -> EmeraldMint
                    in 4..6 -> CobaltPrimary
                    in 7..9 -> VioletPrism
                    else -> AmberGold
                }

                // Zone Header Divider
                if (idx == 0 || ChallengeLevelCatalog.levels[idx - 1].zoneEn != levelDef.zoneEn) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(zoneColor)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = bi(lang, levelDef.zoneEn, levelDef.zoneHi).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = zoneColor
                        )
                    }
                }

                // Subtle alternating horizontal indentation for a winding map feel
                val startPad = if (idx % 2 == 0) 16.dp else 30.dp
                val endPad = if (idx % 2 == 0) 30.dp else 16.dp

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = startPad, end = endPad)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(enabled = unlocked) { onStartLevel(levelDef) }
                        .testTag("challenge_level_${levelDef.number}"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (unlocked) 4.dp else 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Tactile 3D Level Node Circle
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(if (unlocked) zoneColor else Color.Gray.copy(alpha = 0.4f))
                                .border(3.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (unlocked) {
                                Text(
                                    text = "${levelDef.number}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (zoneColor == AmberGold) AcademyIndigo else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White)
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = bi(lang, levelDef.nameEn, levelDef.nameHi),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (unlocked) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${levelDef.questionCount} Qs • ${levelDef.secondsPerQuestion}s • +${levelDef.rewardXp} XP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StarRatingRow(stars = stars, starSize = 18.dp)
                                if ((prog?.bestScore ?: 0) > 0) {
                                    Text(
                                        text = "${bi(lang, "Best", "सर्वश्रेष्ठ")}: ${prog?.bestScore}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = zoneColor
                                    )
                                }
                            }
                        }

                        if (unlocked) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(zoneColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = bi(lang, "Play level", "स्तर खेलें"), tint = zoneColor)
                            }
                        }
                    }
                }
            }
        }
    }
}
