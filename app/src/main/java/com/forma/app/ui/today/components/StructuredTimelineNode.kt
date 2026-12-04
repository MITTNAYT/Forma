package com.forma.app.ui.today.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.motion.FormaMotion
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.domain.model.TimeOfDay
import com.forma.app.domain.model.TodayScheduleItem
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Helper to resolve sort/display minutes from midnight for a schedule item.
 */
fun TodayScheduleItem.resolveMinutesFromMidnight(): Int? {
    return when (this) {
        is TodayScheduleItem.HabitItem -> {
            habit.reminderTimeMinutes ?: when (habit.timeOfDay) {
                TimeOfDay.MORNING -> 8 * 60
                TimeOfDay.AFTERNOON -> 13 * 60
                TimeOfDay.EVENING -> 19 * 60
                TimeOfDay.ANYTIME -> null
            }
        }
        is TodayScheduleItem.TimelineBlock -> {
            val st = item.startTime
            if (st.isNullOrBlank()) null
            else try {
                val t = LocalTime.parse(st)
                t.hour * 60 + t.minute
            } catch (_: Exception) { null }
        }
    }
}

private fun formatShortTime(minutesFromMidnight: Int?): String {
    if (minutesFromMidnight == null) return "Any"
    val h = (minutesFromMidnight / 60).coerceIn(0, 23)
    val m = (minutesFromMidnight % 60).coerceIn(0, 59)
    return String.format(Locale.getDefault(), "%02d:%02d", h, m)
}

private fun resolveDurationLabel(item: TodayScheduleItem): String {
    return when (item) {
        is TodayScheduleItem.HabitItem -> when (item.habit.timeOfDay) {
            TimeOfDay.MORNING -> "15m"
            TimeOfDay.AFTERNOON -> "25m"
            TimeOfDay.EVENING -> "20m"
            TimeOfDay.ANYTIME -> "10m"
        }
        is TodayScheduleItem.TimelineBlock -> {
            val st = try { item.item.startTime?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
            val et = try { item.item.endTime?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
            if (st != null && et != null) {
                val mins = ChronoUnit.MINUTES.between(st, et).toInt().coerceAtLeast(5)
                if (mins >= 60) "${mins / 60}h${if (mins % 60 > 0) " ${mins % 60}m" else ""}" else "${mins}m"
            } else "25m"
        }
    }
}

/**
 * Structured-inspired Anytime Pill Tray displayed above the chronological timeline
 * for unscheduled tasks and ANYTIME habits.
 */
@Composable
fun AnytimeTray(
    items: List<TodayScheduleItem>,
    isReadOnly: Boolean,
    onReadOnlyAttempt: () -> Unit,
    onToggle: (TodayScheduleItem) -> Unit,
    onClick: (TodayScheduleItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 10.dp)
    ) {
        Text(
            text = "ANYTIME",
            style = FormaTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textTertiary,
            letterSpacing = 1.2.sp,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { item ->
                val title = when (item) {
                    is TodayScheduleItem.HabitItem -> item.habit.name
                    is TodayScheduleItem.TimelineBlock -> item.item.title
                }
                val iconKey = when (item) {
                    is TodayScheduleItem.HabitItem -> item.habit.icon
                    is TodayScheduleItem.TimelineBlock -> item.item.icon ?: "target"
                }
                val isDone = item.isCompleted

                val pillBg by animateColorAsState(
                    targetValue = if (isDone) colors.accentSoft else colors.surface,
                    animationSpec = tween(200),
                    label = "anytime_bg"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (isDone) colors.accent.copy(alpha = 0.4f) else colors.border.copy(alpha = 0.6f),
                    animationSpec = tween(200),
                    label = "anytime_border"
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(pillBg)
                        .border(1.dp, pillBorder, RoundedCornerShape(14.dp))
                        .formaPressEffect(targetScale = 0.95f) {
                            onClick(item)
                        }
                        .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    FormaIcon(
                        iconKey = iconKey,
                        contentDescription = title,
                        tint = if (isDone) colors.accent else colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = title,
                        color = if (isDone) colors.textSecondary else colors.textPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isDone) colors.accent else colors.surfaceVariant)
                            .formaPressEffect(targetScale = 0.85f) {
                                if (isReadOnly) {
                                    onReadOnlyAttempt()
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggle(item)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Done",
                                tint = colors.onAccent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Structured-style live "Now" pulse hairline rendered along the timeline spine.
 */
@Composable
fun NowTimelineMarker(
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    val infiniteTransition = rememberInfiniteTransition(label = "now_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "now_alpha"
    )
    val currentTimeStr = remember {
        LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = currentTimeStr,
            style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = colors.accent,
            fontSize = 10.5.sp,
            modifier = Modifier.width(46.dp)
        )
        Box(
            modifier = Modifier.width(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(colors.accent.copy(alpha = pulseAlpha))
                    .border(2.dp, colors.background, CircleShape)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.5.dp)
                .background(colors.accent.copy(alpha = 0.35f * pulseAlpha))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "NOW",
            style = FormaTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = colors.accent,
            fontSize = 9.sp,
            letterSpacing = 0.9.sp
        )
    }
}

/**
 * Structured-inspired Visual Timeline Row:
 * Left: Time & duration rail
 * Center: Continuous vertical spine + 44dp rounded-squircle icon node
 * Right: Clean interactive card with 1-tap Focus + spring completion toggle
 */
@Composable
fun StructuredTimelineNode(
    item: TodayScheduleItem,
    isFirst: Boolean,
    isLast: Boolean,
    isNextUp: Boolean,
    isReadOnly: Boolean,
    onReadOnlyAttempt: () -> Unit,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onStartFocus: () -> Unit,
    onRideUrge: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val isHabit = item is TodayScheduleItem.HabitItem
    val habit = (item as? TodayScheduleItem.HabitItem)?.habit
    val task = (item as? TodayScheduleItem.TimelineBlock)?.item

    val title = habit?.name ?: task?.title ?: ""
    val iconKey = habit?.icon ?: task?.icon ?: "target"
    val isNegative = habit?.isNegative == true
    val isWintering = habit?.isWintering == true
    val isSkipped = (item as? TodayScheduleItem.HabitItem)?.isSkippedToday == true
    val isDone = item.isCompleted
    val currentStreak = (item as? TodayScheduleItem.HabitItem)?.currentStreak ?: 0
    val subtasks = habit?.subtasks ?: task?.subtasks ?: emptyList()
    val doneSubtasks = subtasks.count { it.completed }

    val customColor = remember(habit?.colorTag, task?.colorTag) {
        val tag = habit?.colorTag ?: task?.colorTag
        if (!tag.isNullOrBlank()) {
            try { Color(android.graphics.Color.parseColor(tag)) } catch (_: Exception) { null }
        } else null
    }
    val nodeAccent = customColor ?: if (isNegative) colors.accentMuted else colors.accent

    val timeMinutes = remember(item) { item.resolveMinutesFromMidnight() }
    val timeLabel = remember(timeMinutes) { formatShortTime(timeMinutes) }
    val durationLabel = remember(item) { resolveDurationLabel(item) }

    var localIsDone by remember(item.id, isDone) { mutableStateOf(isDone) }
    LaunchedEffect(isDone) { localIsDone = isDone }

    val checkScale = remember { Animatable(1f) }

    val nodeBg by animateColorAsState(
        targetValue = when {
            localIsDone -> nodeAccent
            isSkipped -> colors.surfaceVariant
            isNextUp -> nodeAccent.copy(alpha = 0.16f)
            else -> colors.surface
        },
        animationSpec = tween(220),
        label = "node_bg"
    )
    val nodeBorder by animateColorAsState(
        targetValue = when {
            localIsDone -> nodeAccent
            isNextUp -> nodeAccent
            else -> colors.border.copy(alpha = 0.75f)
        },
        animationSpec = tween(220),
        label = "node_border"
    )
    val cardBg by animateColorAsState(
        targetValue = when {
            localIsDone -> colors.surfaceVariant.copy(alpha = 0.42f)
            isNextUp -> colors.surface
            else -> colors.surface
        },
        animationSpec = tween(220),
        label = "tl_card_bg"
    )
    val cardBorder by animateColorAsState(
        targetValue = when {
            isNextUp && !localIsDone -> nodeAccent.copy(alpha = 0.55f)
            localIsDone -> colors.border.copy(alpha = 0.30f)
            else -> colors.border.copy(alpha = 0.55f)
        },
        animationSpec = tween(220),
        label = "tl_card_border"
    )

    val lineColor = if (localIsDone) nodeAccent.copy(alpha = 0.45f) else colors.timelineLine.copy(alpha = 0.75f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Left Time & Duration Rail
        Column(
            modifier = Modifier
                .width(46.dp)
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = timeLabel,
                style = FormaTheme.typography.labelSmall.copy(
                    fontFeatureSettings = "tnum",
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                fontWeight = if (isNextUp && !localIsDone) FontWeight.Bold else FontWeight.SemiBold,
                color = if (localIsDone) colors.textTertiary else if (isNextUp) nodeAccent else colors.textSecondary,
                fontSize = 11.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = durationLabel,
                style = FormaTheme.typography.labelSmall.copy(
                    fontFeatureSettings = "tnum",
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = colors.textTertiary,
                fontSize = 10.sp
            )
        }

        // 2. Continuous Vertical Timeline Spine + 44dp Squircle Icon Node
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            // Top segment of timeline rail
            if (!isFirst) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .width(2.dp)
                        .fillMaxHeight(0.5f)
                        .background(lineColor)
                )
            }
            // Bottom segment of timeline rail
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .width(2.dp)
                        .fillMaxHeight(0.5f)
                        .background(lineColor)
                )
            }

            // Central 44dp Structured Squircle Node
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .graphicsLayer {
                        scaleX = checkScale.value
                        scaleY = checkScale.value
                    }
                    .clip(RoundedCornerShape(15.dp))
                    .background(nodeBg)
                    .border(if (isNextUp && !localIsDone) 1.5.dp else 1.dp, nodeBorder, RoundedCornerShape(15.dp))
                    .formaPressEffect(targetScale = 0.90f) {
                        if (isReadOnly) {
                            onReadOnlyAttempt()
                        } else {
                            localIsDone = !localIsDone
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch {
                                checkScale.snapTo(0.84f)
                                checkScale.animateTo(1.16f, FormaMotion.bouncyFloat)
                                checkScale.animateTo(1f, FormaMotion.snappyFloat)
                            }
                            onToggle()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (localIsDone && !isNegative) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = colors.onAccent,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    FormaIcon(
                        iconKey = iconKey,
                        contentDescription = title,
                        tint = if (isSkipped) colors.textTertiary else nodeAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // 3. Tactile Structured Timeline Card
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 5.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(cardBg)
                .border(if (isNextUp && !localIsDone) 1.5.dp else 1.dp, cardBorder, RoundedCornerShape(18.dp))
                .formaPressEffect(targetScale = 0.98f, onLongClick = onLongClick) {
                    onClick()
                }
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isNextUp && !localIsDone) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(nodeAccent.copy(alpha = 0.14f))
                                    .padding(horizontal = 5.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = "NOW",
                                    color = nodeAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp,
                                    letterSpacing = 0.6.sp
                                )
                            }
                        } else if (isWintering) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = "Resting",
                                tint = colors.textTertiary,
                                modifier = Modifier.size(12.dp)
                            )
                        } else if (isNegative) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Break Habit",
                                tint = nodeAccent,
                                modifier = Modifier.size(12.dp)
                            )
                        }

                        Text(
                            text = title,
                            style = FormaTheme.typography.titleMedium.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            fontWeight = FontWeight.Bold,
                            color = if (localIsDone || isSkipped) colors.textTertiary else colors.textPrimary,
                            fontSize = 15.sp,
                            textDecoration = if (localIsDone && !isNegative) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Concise metadata line (streak / steps / clean state)
                    val metaParts = buildList {
                        if (isSkipped) {
                            add("Resting today")
                        } else if (isNegative && habit != null) {
                            val diff = (System.currentTimeMillis() - (habit.quitTimestamp ?: habit.createdAt)).coerceAtLeast(0L)
                            val days = (diff / (1000L * 60 * 60 * 24)).toInt()
                            add(if (days > 0) "${days}d clean" else "Clean today")
                        } else {
                            if (currentStreak > 0) add("${currentStreak}d streak")
                            if (subtasks.isNotEmpty()) add("$doneSubtasks/${subtasks.size} steps")
                            if (isEmpty()) add(if (isHabit) habit?.timeOfDay?.displayName ?: "Habit" else "Task")
                        }
                    }

                    if (metaParts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = metaParts.joinToString(" · "),
                            style = FormaTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = if (localIsDone) colors.textTertiary else colors.textSecondary,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Quick actions on the right: Lock icon / Ride Urge / Focus Play + Completion Ring
                if (isReadOnly) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = colors.textTertiary,
                        modifier = Modifier.size(15.dp)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isNegative && !localIsDone) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.accentSoft)
                                    .formaPressEffect(targetScale = 0.90f) { onRideUrge() }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Calm",
                                    color = colors.accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        } else if (!localIsDone && !isSkipped && !isWintering) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceVariant)
                                    .formaPressEffect(targetScale = 0.88f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onStartFocus()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Focus",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Compact tactile completion ring
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .graphicsLayer {
                                    scaleX = checkScale.value
                                    scaleY = checkScale.value
                                }
                                .clip(CircleShape)
                                .background(if (localIsDone) nodeAccent else Color.Transparent)
                                .border(
                                    width = if (localIsDone) 0.dp else 1.8.dp,
                                    color = if (localIsDone) nodeAccent else colors.border,
                                    shape = CircleShape
                                )
                                .formaPressEffect(targetScale = 0.85f) {
                                    localIsDone = !localIsDone
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        checkScale.snapTo(0.84f)
                                        checkScale.animateTo(1.18f, FormaMotion.bouncyFloat)
                                        checkScale.animateTo(1f, FormaMotion.snappyFloat)
                                    }
                                    onToggle()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (localIsDone) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Done",
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
