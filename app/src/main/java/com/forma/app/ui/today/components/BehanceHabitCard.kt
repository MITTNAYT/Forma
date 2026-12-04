package com.forma.app.ui.today.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BehanceHabitCard(
    item: TodayScheduleItem,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onStartFocus: () -> Unit,
    onSkip: () -> Unit = {},
    onUnskip: () -> Unit = {},
    onRideUrge: () -> Unit = {},
    onSlip: () -> Unit = {},
    onLongClick: () -> Unit = {},
    isReadOnly: Boolean = false,
    onReadOnlyAttempt: () -> Unit = {},
    modifier: Modifier = Modifier,
    index: Int = 0
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var showSlipConfirmation by remember { mutableStateOf(false) }

    // ── Extract Item Properties ──────────────────────────────────────────
    val isHabit = item is TodayScheduleItem.HabitItem
    val habit = (item as? TodayScheduleItem.HabitItem)?.habit
    val task = (item as? TodayScheduleItem.TimelineBlock)?.item

    val title = habit?.name ?: task?.title ?: ""
    val iconKey = habit?.icon ?: task?.icon ?: "target"
    val isNegative = habit?.isNegative == true
    val isWintering = habit?.isWintering == true
    val isSkipped = (item as? TodayScheduleItem.HabitItem)?.isSkippedToday == true
    val isDone = when (item) {
        is TodayScheduleItem.HabitItem -> item.isDoneToday
        is TodayScheduleItem.TimelineBlock -> item.item.completed
    }
    val currentStreak = (item as? TodayScheduleItem.HabitItem)?.currentStreak ?: 0
    val subtasks = habit?.subtasks ?: task?.subtasks ?: emptyList()
    val totalSubtasks = subtasks.size
    val doneSubtasks = subtasks.count { it.completed }
    val cueText = habit?.stackedCueText

    // Palette-derived accents: Break habit uses colors.accentMuted; Build habit uses custom colorTag or colors.accent
    val customColor = remember(habit?.colorTag, task?.colorTag) {
        val tag = habit?.colorTag ?: task?.colorTag
        if (!tag.isNullOrBlank()) {
            try { Color(android.graphics.Color.parseColor(tag)) } catch (_: Exception) { null }
        } else null
    }

    val cardAccent = if (isNegative) {
        customColor ?: colors.accentMuted
    } else {
        customColor ?: colors.accent
    }

    // Dynamic clean time calculation for break habits
    val cleanTimeFormatted = remember(habit?.quitTimestamp, isNegative) {
        if (habit == null || !isNegative) ""
        else {
            val start = habit.quitTimestamp ?: habit.createdAt
            val diff = (System.currentTimeMillis() - start).coerceAtLeast(0L)
            val d = (diff / (1000L * 60 * 60 * 24)).toInt()
            val h = ((diff / (1000L * 60 * 60)) % 24).toInt()
            when {
                d > 0 && h > 0 -> "${d}d ${h}h clean"
                d > 0 -> "${d}d clean"
                h > 0 -> "${h}h clean"
                else -> "Clean · Just started"
            }
        }
    }

    // Schedule / timing subtitle for build habits
    val scheduleSubtitle = remember(habit, task) {
        if (habit != null) {
            val remMinutes = habit.reminderTimeMinutes
            if (remMinutes != null) {
                val h = remMinutes / 60
                val m = remMinutes % 60
                val amPm = if (h < 12) "AM" else "PM"
                val h12 = if (h % 12 == 0) 12 else h % 12
                String.format(Locale.getDefault(), "%d:%02d %s · %s", h12, m, amPm, habit.timeOfDay.displayName)
            } else {
                when (habit.timeOfDay) {
                    TimeOfDay.MORNING -> "Morning rhythm"
                    TimeOfDay.AFTERNOON -> "Afternoon rhythm"
                    TimeOfDay.EVENING -> "Evening reflection"
                    TimeOfDay.ANYTIME -> "Anytime today"
                }
            }
        } else if (task != null) {
            formatBehanceTiming(task.startTime, task.endTime)
        } else ""
    }

    // Optimistic toggle feedback
    var localIsDone: Boolean by remember(isDone) { mutableStateOf(isDone) }
    val checkScale = remember { Animatable(1f) }
    val cardScale = remember { Animatable(1f) }
    val sparkProgress = remember { Animatable(0f) }
    val completionFlash = remember { Animatable(0f) }

    val handleToggleWithBurst = {
        val nextState = !localIsDone
        localIsDone = nextState
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

        scope.launch {
            checkScale.snapTo(0.85f)
            checkScale.animateTo(targetValue = 1.25f, animationSpec = FormaMotion.bouncyFloat)
            checkScale.animateTo(targetValue = 1f, animationSpec = FormaMotion.snappyFloat)
        }
        if (nextState) {
            scope.launch {
                cardScale.snapTo(0.985f)
                cardScale.animateTo(1f, animationSpec = FormaMotion.snappyFloat)
            }
            scope.launch {
                completionFlash.snapTo(1f)
                completionFlash.animateTo(0f, animationSpec = tween(durationMillis = 450, easing = FormaMotion.naturalDecelerate))
            }
            scope.launch {
                sparkProgress.snapTo(0f)
                sparkProgress.animateTo(1f, animationSpec = tween(durationMillis = 350, easing = FormaMotion.naturalDecelerate))
                sparkProgress.snapTo(0f)
            }
        }
        onToggle()
    }

    val isHero = (index == 0 && !localIsDone && !isSkipped && !isWintering)

    // Card border and background
    val flashValue = completionFlash.value
    val animatedBorderColor by animateColorAsState(
        targetValue = when {
            flashValue > 0f -> cardAccent.copy(alpha = (0.4f + 0.6f * flashValue).coerceIn(0f, 1f))
            isHero -> cardAccent.copy(alpha = 0.55f)
            localIsDone -> colors.border.copy(alpha = 0.35f)
            isSkipped -> colors.border.copy(alpha = 0.30f)
            else -> colors.border.copy(alpha = 0.60f)
        },
        label = "card_border_c"
    )

    val cardBg = when {
        localIsDone -> colors.surfaceVariant.copy(alpha = 0.40f)
        isSkipped -> colors.surfaceVariant.copy(alpha = 0.30f)
        else -> colors.surface
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .graphicsLayer {
                scaleX = cardScale.value
                scaleY = cardScale.value
            }
            .clip(RoundedCornerShape(22.dp))
            .background(cardBg)
            .border(
                width = if (isHero || flashValue > 0f) 1.5.dp else 1.dp,
                color = animatedBorderColor,
                shape = RoundedCornerShape(22.dp)
            )
            .formaPressEffect(targetScale = 0.985f, onLongClick = { onLongClick() }) { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // ── Top Metadata Bar: Kicker & Status ───────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Category / Rhythm Kicker
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when {
                        isWintering -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.surfaceVariant)
                                    .border(1.dp, colors.border.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AcUnit,
                                        contentDescription = "Wintering",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "WINTERING REST",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textSecondary,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                            }
                        }
                        isSkipped -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.surfaceVariant)
                                    .border(1.dp, colors.border.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.FastForward,
                                        contentDescription = "Skipped",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "RESTED TODAY",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textSecondary,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                            }
                        }
                        isNegative -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cardAccent.copy(alpha = 0.12f))
                                    .border(1.dp, cardAccent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = "Break Habit",
                                        tint = cardAccent,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "CLEAN STREAK",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = cardAccent,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (localIsDone) colors.surfaceVariant else cardAccent.copy(alpha = 0.10f))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (localIsDone) "COMPLETED" else scheduleSubtitle.uppercase(),
                                    style = FormaTheme.typography.labelSmall.copy(
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        fontFeatureSettings = "tnum"
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = if (localIsDone) colors.textTertiary else cardAccent,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.6.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Status tag or Read-Only Lock on the right
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isReadOnly) {
                        Box(
                            modifier = Modifier
                                .height(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.surfaceVariant)
                                .border(1.dp, colors.border.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Past record locked",
                                    tint = colors.textTertiary,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "LOCKED",
                                    style = FormaTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textTertiary,
                                    fontSize = 8.5.sp
                                )
                            }
                        }
                    } else if (isHero) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(cardAccent.copy(alpha = 0.12f))
                                .padding(horizontal = 7.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = "NEXT UP",
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = cardAccent,
                                fontSize = 9.sp,
                                letterSpacing = 0.6.sp
                            )
                        }
                    } else if (currentStreak > 0 && !isNegative && !localIsDone && !isSkipped) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE5B842).copy(alpha = 0.14f))
                                .padding(horizontal = 7.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = "${currentStreak}d streak",
                                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC4971A),
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Core Habit Row: Icon + Title/Context + Primary Action ────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sculptural Icon Squircle
                    val iconBg = if (localIsDone || isSkipped) colors.surfaceVariant else cardAccent.copy(alpha = 0.12f)
                    val iconTint = if (localIsDone || isSkipped) colors.textTertiary else cardAccent

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(iconBg)
                            .border(1.dp, cardAccent.copy(alpha = 0.25f), RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        FormaIcon(
                            iconKey = iconKey,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(13.dp))

                    // Title & Context Line
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = FormaTheme.typography.titleMedium.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            fontWeight = FontWeight.Bold,
                            color = when {
                                localIsDone -> colors.textTertiary
                                isSkipped -> colors.textTertiary
                                isWintering -> colors.textSecondary
                                else -> colors.textPrimary
                            },
                            fontSize = 16.sp,
                            lineHeight = 21.sp,
                            textDecoration = if (localIsDone && !isNegative) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        // Context Info Line
                        if (isNegative) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = cleanTimeFormatted,
                                    style = FormaTheme.typography.bodySmall.copy(
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        fontFeatureSettings = "tnum"
                                    ),
                                    fontWeight = FontWeight.SemiBold,
                                    color = cardAccent,
                                    fontSize = 12.sp
                                )
                                if (habit?.urgesDeflected != null && habit.urgesDeflected > 0) {
                                    Text(
                                        text = " · ${habit.urgesDeflected} deflected",
                                        style = FormaTheme.typography.bodySmall.copy(
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isSkipped) {
                                    Text(
                                        text = "Streak preserved · Resting today",
                                        style = FormaTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                } else if (!cueText.isNullOrBlank()) {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = colors.textTertiary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = cueText,
                                        style = FormaTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                } else {
                                    Text(
                                        text = scheduleSubtitle,
                                        style = FormaTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                            }
                        }

                        // Slim progress bar for multi-step habits
                        if (totalSubtasks > 0) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceVariant)
                                ) {
                                    val progressFraction = doneSubtasks.toFloat() / totalSubtasks.toFloat()
                                    val animatedProgressFraction by animateFloatAsState(
                                        targetValue = progressFraction,
                                        animationSpec = FormaMotion.snappyFloat,
                                        label = "subtask_p_anim"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction = animatedProgressFraction)
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(cardAccent)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$doneSubtasks/$totalSubtasks",
                                    style = FormaTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textSecondary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // ── Primary Action on Right ──────────────────────────────
                if (isNegative) {
                    // Break Habit: "Stayed clean" primary button
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (localIsDone) cardAccent.copy(alpha = 0.16f) else cardAccent)
                            .border(
                                1.dp,
                                if (localIsDone) cardAccent.copy(alpha = 0.4f) else cardAccent,
                                RoundedCornerShape(10.dp)
                            )
                            .formaPressEffect(targetScale = 0.92f) {
                                if (isReadOnly) {
                                    onReadOnlyAttempt()
                                } else {
                                    handleToggleWithBurst()
                                }
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (localIsDone) cardAccent else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Defended",
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (localIsDone) cardAccent else Color.White,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                } else if (isWintering) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.accentSoft)
                            .border(1.dp, colors.accent.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AcUnit,
                            contentDescription = "Frozen",
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else if (isSkipped) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.accentSoft)
                            .border(1.dp, colors.accent.copy(alpha = 0.30f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "Skipped",
                            tint = colors.accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                } else {
                    // Build Habit: Animated Spring Toggle Checkbox with Spark Burst & 48dp Touch Target
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (isReadOnly) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onReadOnlyAttempt()
                                } else {
                                    handleToggleWithBurst()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (sparkProgress.value > 0f) {
                            Canvas(modifier = Modifier.size(52.dp)) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val progress = sparkProgress.value
                                val radius = 13.dp.toPx() + (progress * 11.dp.toPx())
                                val alpha = (1f - progress).coerceIn(0f, 1f)
                                val particleCount = 8
                                for (i in 0 until particleCount) {
                                    val angle = (i * (360.0 / particleCount) + 12.0) * (Math.PI / 180.0)
                                    val x = center.x + (radius * cos(angle)).toFloat()
                                    val y = center.y + (radius * sin(angle)).toFloat()
                                    val particleColor = if (i % 2 == 0) cardAccent.copy(alpha = alpha) else Color(0xFFE5B842).copy(alpha = alpha)
                                    val particleRadius = if (i % 2 == 0) (2.8.dp.toPx() * (1f - progress)).coerceAtLeast(1f) else (2.0.dp.toPx() * (1f - progress)).coerceAtLeast(1f)
                                    drawCircle(
                                        color = particleColor,
                                        radius = particleRadius,
                                        center = Offset(x, y)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = checkScale.value
                                    scaleY = checkScale.value
                                }
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (localIsDone) cardAccent else Color.Transparent)
                                .border(
                                    width = 1.5.dp,
                                    color = if (localIsDone) cardAccent else colors.border.copy(alpha = 0.8f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (localIsDone) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Completed",
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ── Contextual Micro-Tray (Focus, Skip, Ride Urge, Undo) ──────
            if (!localIsDone && !isSkipped && !isWintering && !isReadOnly) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isNegative) {
                        // Focus timer button (48dp touch target)
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .formaPressEffect(targetScale = 0.90f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onStartFocus()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cardAccent.copy(alpha = 0.10f))
                                    .border(1.dp, cardAccent.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Focus Timer",
                                        tint = cardAccent,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Focus",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = cardAccent,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        if (isHabit) {
                            Spacer(modifier = Modifier.width(4.dp))
                            // Skip button (48dp touch target)
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .formaPressEffect(targetScale = 0.90f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSkip()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.surfaceVariant.copy(alpha = 0.6f))
                                        .border(1.dp, colors.border.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.SkipNext,
                                            contentDescription = "Skip today",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "Skip",
                                            style = FormaTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textSecondary,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Negative habit actions: "Ride Urge" and "I slipped"
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .formaPressEffect(targetScale = 0.90f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onRideUrge()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cardAccent.copy(alpha = 0.12f))
                                    .border(1.dp, cardAccent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = "Ride Urge",
                                        tint = cardAccent,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Ride Urge",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = cardAccent,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showSlipConfirmation = true }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "I slipped",
                                style = FormaTheme.typography.labelSmall,
                                color = colors.textTertiary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            } else if (isSkipped && !isReadOnly) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .formaPressEffect(targetScale = 0.90f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUnskip()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.surfaceVariant)
                                .border(1.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                                    contentDescription = "Undo Rest",
                                    tint = colors.accent,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Undo",
                                    style = FormaTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accent,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Gentle, non-shaming Slip Confirmation Dialog
    if (showSlipConfirmation) {
        AlertDialog(
            onDismissRequest = { showSlipConfirmation = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Starting again",
                    style = FormaTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Every moment is a chance to begin again. Resetting your current streak timer honors your courage and keeps your longest run recorded.",
                    style = FormaTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSlipConfirmation = false
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSlip()
                    }
                ) {
                    Text(
                        text = "Reset Timer",
                        fontWeight = FontWeight.Bold,
                        color = cardAccent
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showSlipConfirmation = false }) {
                    Text(
                        text = "Cancel",
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                }
            }
        )
    }
}

private val Timing12HourFormatter: DateTimeFormatter by lazy {
    DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
}

private fun formatBehanceTiming(startTimeStr: String?, endTimeStr: String?): String {
    if (startTimeStr == null) return "Anytime today"
    val startParsed = try { LocalTime.parse(startTimeStr) } catch (_: Exception) { null }
    val endParsed = try { endTimeStr?.let { LocalTime.parse(it) } } catch (_: Exception) { null }

    val formattedStart = startParsed?.format(Timing12HourFormatter) ?: startTimeStr

    if (endParsed != null && startParsed != null) {
        val minutes = ChronoUnit.MINUTES.between(startParsed, endParsed)
        return "$formattedStart · ${minutes} min"
    }

    return formattedStart
}
