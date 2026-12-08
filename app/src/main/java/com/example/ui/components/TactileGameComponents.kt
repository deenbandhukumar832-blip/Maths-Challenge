package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.VioletPrism

/**
 * Tactile 3D game button with a solid bottom bevel lip and spring-animated press depression.
 */
@Composable
fun TactileButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = Color.White,
    lipColor: Color = darken(containerColor, 0.24f),
    cornerRadius: Dp = 18.dp,
    lipHeight: Dp = 5.dp,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val offsetY by animateDpAsState(
        targetValue = if (pressed || !enabled) lipHeight else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "tactile_press"
    )
    val effectiveBg = if (enabled) containerColor else containerColor.copy(alpha = 0.45f)
    val effectiveLip = if (enabled) lipColor else lipColor.copy(alpha = 0.35f)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .padding(bottom = lipHeight)
    ) {
        // 3D Bottom Lip Shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(shape)
                .background(effectiveLip)
        )
        // Main Button Face
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .offset(y = offsetY)
                .clip(shape)
                .background(effectiveBg)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.28f)),
                    onClick = onClick
                )
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides contentColor
            ) {
                content()
            }
        }
    }
}

@Composable
fun HudStatPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun LanguageTogglePill(
    language: String,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi = language == "hi"
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(50))
            .clickable { onToggle(if (isHindi) "en" else "hi") }
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (!isHindi) Color.White else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = "EN",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (!isHindi) CobaltPrimary else Color.White
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (isHindi) AmberGold else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = "हिं",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isHindi) Color(0xFF1E1B4B) else Color.White
            )
        }
    }
}

@Composable
fun AvatarBadge(
    name: String,
    avatarIndex: Int,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val bg = AvatarPalette[avatarIndex.coerceIn(0, AvatarPalette.lastIndex)]
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "M" }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(2.dp, Color.White.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = if (size >= 56.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StarRatingRow(
    stars: Int,
    starSize: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 1..3) {
            Icon(
                imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = null,
                tint = if (i <= stars) AmberGold else Color.Gray.copy(alpha = 0.45f),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun ConfettiCelebrationOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600)),
        label = "confetti_fall"
    )
    val colors = listOf(AmberGold, EmeraldMint, CobaltPrimary, CoralRose, VioletPrism)
    Canvas(modifier = modifier) {
        for (i in 0 until 24) {
            val x = ((i * 0.043f + 0.02f) % 1f) * size.width
            val y = ((progress + i * 0.13f) % 1f) * size.height
            val c = colors[i % colors.size]
            drawCircle(
                color = c.copy(alpha = 0.72f),
                radius = if (i % 2 == 0) 6f else 4f,
                center = Offset(x, y)
            )
        }
    }
}

fun darken(color: Color, factor: Float): Color = Color(
    red = (color.red * (1f - factor)).coerceIn(0f, 1f),
    green = (color.green * (1f - factor)).coerceIn(0f, 1f),
    blue = (color.blue * (1f - factor)).coerceIn(0f, 1f),
    alpha = color.alpha
)
