package com.forma.app.ui.today.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.motion.formaPressEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Editorial inline Streak Celebration Ribbon placed directly under the Today header.
 * Expands cleanly into layout flow without sitting at the bottom or overlapping the title.
 */
@Composable
fun DynamicStreakIsland(
    visible: Boolean,
    habitTitle: String,
    streakCount: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    val safeStreak = streakCount.coerceAtLeast(1)
    val (nextMilestone, phaseName) = when {
        safeStreak < 7 -> 7 to "Week"
        safeStreak < 21 -> 21 to "Spark"
        safeStreak < 44 -> 44 to "Groove"
        else -> 66 to "Formed"
    }
    val ringTarget = (safeStreak.toFloat() / nextMilestone.toFloat()).coerceIn(0.14f, 1f)
    val ringProgress = remember { Animatable(0f) }
    val crestScale = remember { Animatable(0.84f) }

    LaunchedEffect(visible, habitTitle, safeStreak) {
        if (visible) {
            ringProgress.snapTo(0f)
            crestScale.snapTo(0.84f)
            launch {
                ringProgress.animateTo(
                    targetValue = ringTarget,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                )
            }
            launch {
                crestScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            delay(2600)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(
            expandFrom = Alignment.Top,
            animationSpec = spring(
                dampingRatio = 0.82f,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(animationSpec = tween(220)),
        exit = shrinkVertically(
            shrinkTowards = Alignment.Top,
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
        ) + fadeOut(animationSpec = tween(160)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.accentSoft,
                            colors.surface
                        )
                    )
                )
                .border(1.dp, colors.accent.copy(alpha = 0.48f), RoundedCornerShape(20.dp))
                .formaPressEffect(targetScale = 0.98f) { onDismiss() }
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Flame Crest Icon
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        scaleX = crestScale.value
                        scaleY = crestScale.value
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Headline + Segmented Milestone Step Trail
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$safeStreak-Day Flow",
                        style = FormaTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 14.5.sp
                    )
                    Text(
                        text = "·",
                        color = colors.textTertiary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = habitTitle,
                        style = FormaTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Visual 7-step progress segments + next milestone text
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val segmentCount = 7
                    val filledSegments = (ringTarget * segmentCount).toInt().coerceIn(1, segmentCount)
                    for (seg in 1..segmentCount) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (seg <= filledSegments) colors.accent
                                    else colors.border.copy(alpha = 0.55f)
                                )
                        )
                    }
                    val remaining = (nextMilestone - safeStreak).coerceAtLeast(0)
                    Text(
                        text = if (remaining == 0) "$phaseName reached" else "${remaining}d to $phaseName",
                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                        color = colors.readableAccent,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            // Compact Circular Goal Progress Ring
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                val track = colors.border.copy(alpha = 0.5f)
                val arc = colors.accent
                Canvas(modifier = Modifier.size(38.dp)) {
                    drawArc(
                        color = track,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = arc,
                        startAngle = -90f,
                        sweepAngle = 360f * ringProgress.value,
                        useCenter = false,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${safeStreak}d",
                    style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = colors.readableAccent,
                    fontSize = 10.sp
                )
            }
        }
    }
}
