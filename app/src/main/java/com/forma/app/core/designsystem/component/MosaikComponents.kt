package com.forma.app.core.designsystem.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.StructuredColorScheme
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.domain.model.MosaikTileState

/**
 * Resolves the 5 frosted sea-glass tones for the 66-day Mosaik canvas, harmonized
 * to the active theme palette (Matcha Oat, Lavender, or Monochrome).
 */
@Composable
fun rememberSeaGlassTones(colors: StructuredColorScheme = FormaTheme.colors): List<Color> {
    return remember(colors.accent, colors.isDark) {
        val accent = colors.accent
        val muted = colors.accentMuted
        // Blend theme accent smoothly with sea-glass slate, honey amber, and misty coastal tones
        if (accent == Color(0xFF111111) || accent == Color(0xFFFFFFFF)) {
            // Monochrome mineral glass tones
            if (colors.isDark) {
                listOf(
                    Color(0xFF8C8C8C),
                    Color(0xFFB5B5B5),
                    Color(0xFFDADADA),
                    Color(0xFF6B6B6B),
                    Color(0xFFFFFFFF)
                )
            } else {
                listOf(
                    Color(0xFF2B2D2F),
                    Color(0xFF5A5E63),
                    Color(0xFF8A8F96),
                    Color(0xFF43474D),
                    Color(0xFFB0B5BC)
                )
            }
        } else if (accent == Color(0xFF7C6BA1) || accent == Color(0xFFA493CC)) {
            // Lavender iris, dusk periwinkle, rose quartz, sage mist
            if (colors.isDark) {
                listOf(
                    Color(0xFF7D93AC),
                    Color(0xFFA493CC),
                    Color(0xFFD0A39A),
                    Color(0xFF6E779A),
                    Color(0xFF9AC2B7)
                )
            } else {
                listOf(
                    Color(0xFF5C758E),
                    Color(0xFF7C6BA1),
                    Color(0xFFC4926B),
                    Color(0xFF8B99AF),
                    Color(0xFF7FA699)
                )
            }
        } else {
            // Matcha Oat (#A8C686) coastal sea-glass harmony
            if (colors.isDark) {
                listOf(
                    Color(0xFF5B8FA3),
                    Color(0xFFA8C686),
                    Color(0xFFD4A359),
                    Color(0xFF7EA698),
                    Color(0xFFC2DAA6)
                )
            } else {
                listOf(
                    Color(0xFF5C8896),
                    Color(0xFFA8C686),
                    Color(0xFFC89652),
                    Color(0xFF7D9E64),
                    Color(0xFF8AA899)
                )
            }
        }
    }
}

/**
 * Rounded frosted sea-glass 6x11 mosaic grid (66 days).
 * Completed days shine with subtle top-lit frosted glass gradients matching the Mosaik picture.
 */
@Composable
fun SeaGlassMosaicCanvas(
    tiles: List<MosaikTileState>,
    modifier: Modifier = Modifier,
    columns: Int = 11,
    rows: Int = 6,
    tileSize: Dp = 9.dp,
    tileSpacing: Dp = 2.5.dp,
    cornerRadius: Dp = 3.dp,
    onTileClick: ((MosaikTileState) -> Unit)? = null
) {
    val colors = FormaTheme.colors
    val tones = rememberSeaGlassTones(colors)
    val infiniteTransition = rememberInfiniteTransition(label = "seaglass_today_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    // Ensure 66 tiles exist cleanly even on first render frame
    val resolvedTiles = remember(tiles) {
        if (tiles.size >= columns * rows) tiles.take(columns * rows)
        else List(columns * rows) { idx ->
            tiles.getOrNull(idx) ?: MosaikTileState(
                dayNumber = idx + 1,
                dateIso = "",
                completedCount = 0,
                intensity = 0f,
                isToday = idx == 0,
                isFuture = idx > 0,
                toneSlot = idx % 5
            )
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(tileSpacing)
    ) {
        for (rowIdx in 0 until rows) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(tileSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (colIdx in 0 until columns) {
                    val tileIdx = rowIdx * columns + colIdx
                    val tile = resolvedTiles[tileIdx]
                    val tone = tones[tile.toneSlot % tones.size]
                    val isFilled = tile.intensity > 0f

                    val tileShape = RoundedCornerShape(cornerRadius)
                    val baseModifier = Modifier
                        .size(tileSize)
                        .clip(tileShape)
                        .then(
                            if (isFilled) {
                                Modifier.background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            tone.copy(alpha = (0.55f + 0.45f * tile.intensity).coerceIn(0f, 1f)),
                                            tone.copy(alpha = (0.38f + 0.45f * tile.intensity).coerceIn(0f, 1f))
                                        )
                                    )
                                )
                            } else {
                                Modifier.background(
                                    if (tile.isFuture) colors.border.copy(alpha = 0.35f)
                                    else colors.border.copy(alpha = 0.55f)
                                )
                            }
                        )
                        .then(
                            if (tile.isToday && !isFilled) {
                                Modifier.border(1.dp, colors.accent.copy(alpha = pulseAlpha), tileShape)
                            } else if (isFilled) {
                                Modifier.border(0.5.dp, Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.35f), tileShape)
                            } else Modifier
                        )
                        .let { mod ->
                            if (onTileClick != null && tile.dateIso.isNotBlank() && !tile.isFuture) {
                                mod.formaPressEffect(targetScale = 0.86f) { onTileClick(tile) }
                            } else mod
                        }

                    Box(modifier = baseModifier)
                }
            }
        }
    }
}

/**
 * Signature Mosaik "Day X of 66" Canvas Hero Card pairing the 6x11 sea-glass picture
 * on the left with gentle, encouraging progress copy on the right.
 */
@Composable
fun Canvas66HeroCard(
    dayOf66: Int,
    remainingToday: Int,
    hasHabits: Boolean,
    tiles: List<MosaikTileState>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
            .formaPressEffect(targetScale = 0.98f) { onClick() }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: 6x11 Sea-Glass Picture
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.45f))
                    .padding(7.dp)
            ) {
                SeaGlassMosaicCanvas(
                    tiles = tiles,
                    tileSize = 8.5.dp,
                    tileSpacing = 2.dp,
                    cornerRadius = 2.5.dp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Right: Gentle Narrative Copy
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CANVAS",
                    style = FormaTheme.typography.labelSmall.copy(
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    fontWeight = FontWeight.Bold,
                    color = colors.textTertiary,
                    letterSpacing = 1.2.sp,
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Day $dayOf66 of 66",
                    style = FormaTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 19.sp,
                    letterSpacing = (-0.4).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                val prompt = when {
                    !hasHabits -> "Add a habit to paint your first piece."
                    remainingToday == 0 -> "Today's sea-glass piece is placed."
                    remainingToday == 1 -> "1 habit left to reveal today's piece."
                    else -> "$remainingToday habits left to reveal today's piece."
                }
                Text(
                    text = prompt,
                    style = FormaTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Signature Mosaik Momentum Card featuring the soft 0-100 momentum score,
 * monthly trend delta, and animated 14-day vertical slim equalizer bars.
 */
@Composable
fun MomentumEqualizerCard(
    score: Int,
    deltaPercent: Int,
    bars: List<Float>,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    var mounted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mounted = true }

    val cardMod = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(colors.surface)
        .border(1.dp, colors.border.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
        .let { if (onClick != null) it.formaPressEffect(targetScale = 0.98f) { onClick() } else it }
        .padding(horizontal = 16.dp, vertical = 14.dp)

    Box(modifier = cardMod) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Score Readout
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Spa,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "MOMENTUM",
                        style = FormaTheme.typography.labelSmall.copy(
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        fontWeight = FontWeight.Bold,
                        color = colors.textTertiary,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$score",
                        style = FormaTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary,
                        fontSize = 34.sp,
                        letterSpacing = (-1.2).sp
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "/100",
                        style = FormaTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Medium,
                        color = colors.textTertiary,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }

            // Right: Delta Label + Slim 14-Bar Vertical Equalizer
            Column(horizontalAlignment = Alignment.End) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(13.dp)
                    )
                    val deltaLabel = when {
                        deltaPercent > 0 -> "+$deltaPercent% this month"
                        deltaPercent < 0 -> "${deltaPercent}% vs last"
                        else -> "Steady rhythm"
                    }
                    Text(
                        text = deltaLabel,
                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.height(34.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    bars.takeLast(14).forEachIndexed { idx, targetRatio ->
                        val animH by animateFloatAsState(
                            targetValue = if (mounted) targetRatio.coerceIn(0.16f, 1f) else 0.16f,
                            animationSpec = tween(durationMillis = 420, delayMillis = idx * 20, easing = FastOutSlowInEasing),
                            label = "eq_bar_$idx"
                        )
                        val isRecent = idx >= bars.size - 3
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight(animH)
                                .clip(CircleShape)
                                .background(
                                    if (targetRatio > 0.25f) {
                                        if (isRecent) colors.accent else colors.accent.copy(alpha = 0.5f)
                                    } else {
                                        colors.border.copy(alpha = 0.8f)
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

/**
 * 2-row x 14-column (28 days) mini sea-glass consistency strip rendered directly
 * beneath each habit title on Today and Goals, inspired by Mosaik.
 */
@Composable
fun MiniHabitGlassGrid(
    history28: List<Boolean>,
    accentColor: Color,
    columns: Int = 14,
    cellSize: Dp = 8.dp,
    gap: Dp = 3.dp,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    val padded = remember(history28) {
        if (history28.size >= columns * 2) history28.takeLast(columns * 2)
        else List(columns * 2 - history28.size) { false } + history28
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        for (row in 0 until 2) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (col in 0 until columns) {
                    val done = padded[row * columns + col]
                    val tileShape = RoundedCornerShape(3.dp)
                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .clip(tileShape)
                            .then(
                                if (done) {
                                    Modifier
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    accentColor,
                                                    accentColor.copy(alpha = 0.74f)
                                                )
                                            )
                                        )
                                        .border(0.5.dp, Color.White.copy(alpha = if (colors.isDark) 0.18f else 0.4f), tileShape)
                                } else {
                                    Modifier.background(colors.border.copy(alpha = if (colors.isDark) 0.48f else 0.55f))
                                }
                            )
                    )
                }
            }
        }
    }
}
