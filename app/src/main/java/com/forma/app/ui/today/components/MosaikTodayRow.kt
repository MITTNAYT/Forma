package com.forma.app.ui.today.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.component.MiniHabitGlassGrid
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.motion.FormaMotion
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.domain.model.TimeOfDay
import com.forma.app.domain.model.TodayScheduleItem
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.util.Locale

private fun resolveTimeAndDuration(item: TodayScheduleItem): Pair<String, String> {
    return when (item) {
        is TodayScheduleItem.HabitItem -> {
            val mins = item.habit.reminderTimeMinutes
            val timeStr = if (mins != null) {
                String.format(Locale.getDefault(), "%02d:%02d", mins / 60, mins % 60)
            } else {
                when (item.habit.timeOfDay) {
                    TimeOfDay.MORNING -> "08:00"
                    TimeOfDay.AFTERNOON -> "13:00"
                    TimeOfDay.EVENING -> "20:00"
                    TimeOfDay.ANYTIME -> "Any"
                }
            }
            val durStr = when (item.habit.timeOfDay) {
                TimeOfDay.MORNING -> "15m"
                TimeOfDay.AFTERNOON -> "25m"
                TimeOfDay.EVENING -> "20m"
                TimeOfDay.ANYTIME -> "10m"
            }
            timeStr to durStr
        }
        is TodayScheduleItem.TimelineBlock -> {
            val st = item.item.startTime
            val timeStr = if (!st.isNullOrBlank()) st.take(5) else "Any"
            val startParsed = try { st?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
            val endParsed = try { item.item.endTime?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
            val durStr = if (startParsed != null && endParsed != null) {
                val m = ChronoUnit.MINUTES.between(startParsed, endParsed).toInt().coerceAtLeast(5)
                if (m >= 60) "${m / 60}h" else "${m}m"
            } else "25m"
            timeStr to durStr
        }
    }
}

/**
 * Collapsible Time-of-Day section holding elevated Mosaik x Structured habit cards.
 */
@Composable
fun MosaikTimeSection(
    timeOfDay: TimeOfDay,
    items: List<TodayScheduleItem>,
    habitHistory28Map: Map<String, List<Boolean>>,
    nextUpId: String?,
    isReadOnly: Boolean,
    onReadOnlyAttempt: () -> Unit,
    onToggleItem: (TodayScheduleItem) -> Unit,
    onClickItem: (TodayScheduleItem) -> Unit,
    onLongClickItem: (TodayScheduleItem) -> Unit,
    onStartFocus: (TodayScheduleItem) -> Unit,
    onRideUrge: (TodayScheduleItem) -> Unit,
    onToggleSubtask: ((TodayScheduleItem, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    var isExpanded by remember(timeOfDay) { mutableStateOf(true) }
    val doneCount = items.count { it.isCompleted }

    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 0f else 180f,
        animationSpec = FormaMotion.snappyFloat,
        label = "section_chevron_${timeOfDay.name}"
    )

    val sectionIcon = when (timeOfDay) {
        TimeOfDay.MORNING -> Icons.Rounded.WbSunny
        TimeOfDay.AFTERNOON -> Icons.Rounded.WbTwilight
        TimeOfDay.EVENING -> Icons.Rounded.Bedtime
        TimeOfDay.ANYTIME -> Icons.Rounded.AutoAwesome
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .formaPressEffect(targetScale = 0.98f) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isExpanded = !isExpanded
                }
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = sectionIcon,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = timeOfDay.displayName,
                    style = FormaTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 14.5.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceVariant)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$doneCount/${items.size}",
                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = if (doneCount == items.size) colors.accent else colors.textSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = colors.textTertiary,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
            exit = shrinkVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) + fadeOut(tween(140))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items.forEachIndexed { idx, item ->
                    val history28 = if (item is TodayScheduleItem.HabitItem) {
                        habitHistory28Map[item.habit.id] ?: emptyList()
                    } else emptyList()

                    MosaikHabitRow(
                        item = item,
                        history28 = history28,
                        isFirst = idx == 0,
                        isLast = idx == items.lastIndex,
                        isNextUp = item.id == nextUpId,
                        isReadOnly = isReadOnly,
                        onReadOnlyAttempt = onReadOnlyAttempt,
                        onToggle = { onToggleItem(item) },
                        onClick = { onClickItem(item) },
                        onLongClick = { onLongClickItem(item) },
                        onStartFocus = { onStartFocus(item) },
                        onRideUrge = { onRideUrge(item) },
                        onToggleSubtask = onToggleSubtask?.let { handler -> { subId -> handler(item, subId) } }
                    )
                }
            }
        }
    }
}

/**
 * Elevated Structured x Mosaik Time-Block Habit Card:
 * - Left: Structured clock time + duration + vertical timeline rail
 * - Right: Elevated surface card with rounded-squircle sea-glass icon, bold title,
 *   streak pill, Play Focus button, 28-day frosted sea-glass consistency strip, and tactile check circle.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MosaikHabitRow(
    item: TodayScheduleItem,
    history28: List<Boolean>,
    isFirst: Boolean,
    isLast: Boolean,
    isNextUp: Boolean,
    isReadOnly: Boolean,
    onReadOnlyAttempt: () -> Unit,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onStartFocus: () -> Unit,
    onRideUrge: () -> Unit,
    onToggleSubtask: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val habit = (item as? TodayScheduleItem.HabitItem)?.habit
    val task = (item as? TodayScheduleItem.TimelineBlock)?.item

    val title = habit?.name ?: task?.title ?: ""
    val iconKey = habit?.icon ?: task?.icon ?: "target"
    val isNegative = habit?.isNegative == true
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
    val rowAccent = customColor ?: if (isNegative) colors.accentMuted else colors.accent
    val (timeText, durationText) = remember(item) { resolveTimeAndDuration(item) }

    var localIsDone by remember(item.id, isDone) { mutableStateOf(isDone) }
    LaunchedEffect(isDone) { localIsDone = isDone }

    val checkScale = remember { Animatable(1f) }
    val cardBg by animateColorAsState(
        targetValue = when {
            localIsDone -> if (colors.isDark) colors.surfaceVariant.copy(alpha = 0.36f) else colors.surfaceVariant.copy(alpha = 0.55f)
            else -> colors.surface
        },
        animationSpec = tween(220),
        label = "card_bg"
    )
    val cardBorder by animateColorAsState(
        targetValue = when {
            isNextUp && !localIsDone -> rowAccent.copy(alpha = if (colors.isDark) 0.75f else 0.65f)
            localIsDone -> colors.border.copy(alpha = if (colors.isDark) 0.45f else 0.40f)
            else -> colors.border.copy(alpha = if (colors.isDark) 0.92f else 0.72f)
        },
        animationSpec = tween(220),
        label = "card_border"
    )
    val checkBg by animateColorAsState(
        targetValue = when {
            localIsDone -> rowAccent
            isSkipped -> colors.surfaceVariant
            else -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "row_check_bg"
    )
    val checkBorder by animateColorAsState(
        targetValue = when {
            localIsDone -> rowAccent
            isNextUp -> rowAccent.copy(alpha = 0.8f)
            else -> colors.border
        },
        animationSpec = tween(200),
        label = "row_check_border"
    )

    val subtitleText = remember(habit, task, doneSubtasks, subtasks.size, isSkipped, isNegative) {
        when {
            isSkipped -> "RESTING TODAY"
            habit != null && isNegative -> {
                val diff = (System.currentTimeMillis() - (habit.quitTimestamp ?: habit.createdAt)).coerceAtLeast(0L)
                val days = (diff / (1000L * 60 * 60 * 24)).toInt()
                if (days > 0) "CLEAN · ${days}D" else "CLEAN TODAY"
            }
            habit != null -> {
                val freq = if (habit.repeatDays.isEmpty() || habit.repeatDays.size == 7) "EVERY DAY" else "${habit.repeatDays.size}×/WEEK"
                if (subtasks.isNotEmpty()) "$freq · $doneSubtasks/${subtasks.size} STEPS" else freq
            }
            task != null -> if (subtasks.isNotEmpty()) "$doneSubtasks/${subtasks.size} STEPS" else "SCHEDULED"
            else -> ""
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Structured Time Rail + Continuous Timeline Node
        Box(
            modifier = Modifier
                .width(50.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.CenterStart
        ) {
            // Vertical spine aligned behind center-right of time column
            if (!isFirst) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 7.dp)
                        .width(1.8.dp)
                        .fillMaxHeight(0.38f)
                        .background(if (localIsDone) rowAccent.copy(alpha = 0.45f) else colors.timelineLine.copy(alpha = 0.7f))
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 7.dp)
                        .width(1.8.dp)
                        .fillMaxHeight(0.38f)
                        .background(if (localIsDone) rowAccent.copy(alpha = 0.45f) else colors.timelineLine.copy(alpha = 0.7f))
                )
            }

            Column(
                modifier = Modifier.padding(end = 14.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = timeText,
                    style = FormaTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    fontWeight = if (isNextUp && !localIsDone) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isNextUp && !localIsDone) rowAccent else colors.textPrimary,
                    fontSize = 11.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = durationText,
                    style = FormaTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = colors.textTertiary,
                    fontSize = 9.5.sp
                )
            }

            // Timeline Dot Node
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 4.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            localIsDone -> rowAccent
                            isNextUp -> rowAccent
                            else -> colors.surface
                        }
                    )
                    .border(
                        width = if (localIsDone || isNextUp) 0.dp else 1.5.dp,
                        color = colors.border,
                        shape = CircleShape
                    )
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // 2. Elevated Structured x Mosaik Habit Card
        val shape = RoundedCornerShape(20.dp)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 5.dp)
                .shadow(
                    elevation = if (localIsDone) 0.dp else if (isNextUp) 4.dp else 1.5.dp,
                    shape = shape,
                    ambientColor = rowAccent.copy(alpha = 0.14f),
                    spotColor = rowAccent.copy(alpha = 0.14f)
                )
                .clip(shape)
                .background(cardBg)
                .border(if (isNextUp && !localIsDone) 1.5.dp else 1.dp, cardBorder, shape)
                .formaPressEffect(targetScale = 0.985f, onLongClick = onLongClick) {
                    onClick()
                }
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Top Row: Squircle Sea-Glass Icon + Title + Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rounded-squircle frosted sea-glass icon badge
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        rowAccent.copy(alpha = if (localIsDone) 0.12f else 0.22f),
                                        rowAccent.copy(alpha = if (localIsDone) 0.06f else 0.11f)
                                    )
                                )
                            )
                            .border(0.75.dp, rowAccent.copy(alpha = 0.28f), RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        FormaIcon(
                            iconKey = iconKey,
                            contentDescription = title,
                            tint = if (localIsDone || isSkipped) colors.textSecondary else rowAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = FormaTheme.typography.titleMedium.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            fontWeight = FontWeight.Bold,
                            color = if (localIsDone || isSkipped) colors.textSecondary else colors.textPrimary,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = subtitleText,
                                modifier = Modifier.weight(1f, fill = false),
                                style = FormaTheme.typography.labelSmall.copy(
                                    fontFeatureSettings = "tnum",
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                fontWeight = FontWeight.Medium,
                                color = colors.textTertiary,
                                fontSize = 9.5.sp,
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (currentStreak > 0 && !isNegative) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(rowAccent.copy(alpha = 0.12f))
                                        .padding(horizontal = 5.dp, vertical = 1.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = rowAccent,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = "${currentStreak}d",
                                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = rowAccent,
                                        fontSize = 9.5.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (isReadOnly) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = colors.textTertiary,
                            modifier = Modifier.size(16.dp)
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
                                        .padding(horizontal = 9.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Calm",
                                        color = colors.accent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            } else if (!localIsDone && !isSkipped) {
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

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .graphicsLayer {
                                        scaleX = checkScale.value
                                        scaleY = checkScale.value
                                    }
                                    .clip(CircleShape)
                                    .background(checkBg)
                                    .border(
                                        width = if (localIsDone) 0.dp else 1.6.dp,
                                        color = checkBorder,
                                        shape = CircleShape
                                    )
                                    .formaPressEffect(targetScale = 0.84f) {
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
                                    val checkInk = if (rowAccent.luminance() > 0.42f) Color(0xFF1A2416) else Color.White
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Done",
                                        tint = checkInk,
                                        modifier = Modifier.size(17.dp)
                                    )
                                } else if (subtasks.isNotEmpty() && doneSubtasks > 0) {
                                    Text(
                                        text = "$doneSubtasks",
                                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = rowAccent,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Unique Inline Subtask Domino Stepper Strip inside the Habit Card
                if (subtasks.isNotEmpty()) {
                    val stepFraction = (doneSubtasks.toFloat() / subtasks.size.toFloat()).coerceIn(0f, 1f)
                    val animatedStepFill by animateFloatAsState(
                        targetValue = stepFraction,
                        animationSpec = FormaMotion.snappyFloat,
                        label = "card_subtask_progress"
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceVariant.copy(alpha = 0.45f))
                            .border(0.65.dp, colors.border.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(colors.border.copy(alpha = 0.55f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedStepFill)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(rowAccent)
                                )
                            }
                            Text(
                                text = "$doneSubtasks/${subtasks.size}",
                                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = rowAccent,
                                fontSize = 10.sp
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            subtasks.forEachIndexed { idx, subtask ->
                                val stepBg by animateColorAsState(
                                    targetValue = if (subtask.completed) rowAccent.copy(alpha = 0.16f) else colors.surface,
                                    label = "step_chip_bg_${subtask.id}"
                                )
                                val stepBorder by animateColorAsState(
                                    targetValue = if (subtask.completed) rowAccent.copy(alpha = 0.6f) else colors.border.copy(alpha = 0.55f),
                                    label = "step_chip_border_${subtask.id}"
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(stepBg)
                                        .border(0.8.dp, stepBorder, RoundedCornerShape(10.dp))
                                        .formaPressEffect(targetScale = 0.97f) {
                                            if (isReadOnly) {
                                                onReadOnlyAttempt()
                                            } else {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onToggleSubtask?.invoke(subtask.id) ?: onClick()
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(if (subtask.completed) rowAccent else colors.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (subtask.completed) {
                                            val pipInk = if (rowAccent.luminance() > 0.42f) Color(0xFF1A2416) else Color.White
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = pipInk,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "${idx + 1}",
                                                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textTertiary,
                                                fontSize = 8.5.sp
                                            )
                                        }
                                    }
                                    Text(
                                        text = subtask.title,
                                        color = if (subtask.completed) colors.textTertiary else colors.textPrimary,
                                        textDecoration = if (subtask.completed) TextDecoration.LineThrough else TextDecoration.None,
                                        fontWeight = if (subtask.completed) FontWeight.Medium else FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom inside card: Crisp 2x14 Mosaik Sea-Glass Consistency Strip
                if (habit != null && history28.isNotEmpty()) {
                    MiniHabitGlassGrid(
                        history28 = history28,
                        accentColor = rowAccent,
                        columns = 14,
                        cellSize = 8.5.dp,
                        gap = 3.dp
                    )
                }
            }
        }
    }
}
