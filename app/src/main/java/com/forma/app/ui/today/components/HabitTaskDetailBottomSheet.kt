package com.forma.app.ui.today.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.core.share.MilestoneCardExporter
import com.forma.app.domain.model.Subtask
import com.forma.app.domain.model.TodayScheduleItem
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitTaskDetailBottomSheet(
    item: TodayScheduleItem,
    onDismiss: () -> Unit,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onStartFocus: () -> Unit,
    onToggleSubtask: (subtaskId: String) -> Unit = {},
    onRideUrge: () -> Unit = {},
    onResetCleanStreak: () -> Unit = {},
    isReadOnly: Boolean = false,
    history28: List<Boolean> = emptyList(),
    isArchived: Boolean = false,
    onArchiveToggle: (() -> Unit)? = null
) {
    val colors = FormaTheme.colors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val details = when (item) {
        is TodayScheduleItem.HabitItem -> {
            val habit = item.habit
            val defaultTime = when (habit.timeOfDay) {
                com.forma.app.domain.model.TimeOfDay.MORNING -> "Morning · 7:00 AM"
                com.forma.app.domain.model.TimeOfDay.AFTERNOON -> "Afternoon · 1:00 PM"
                com.forma.app.domain.model.TimeOfDay.EVENING -> "Evening · 6:00 PM"
                com.forma.app.domain.model.TimeOfDay.ANYTIME -> "Anytime"
            }
            val timeFormatted = habit.reminderTimeMinutes?.let { minutes ->
                val h = minutes / 60
                val m = minutes % 60
                val amPm = if (h < 12) "AM" else "PM"
                val h12 = if (h % 12 == 0) 12 else h % 12
                String.format("%d:%02d %s", h12, m, amPm)
            } ?: defaultTime

            val daysMap = mapOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
            val repeatStr = if (habit.isNegative) {
                "Clean streak"
            } else if (habit.repeatDays.size == 7 || habit.repeatDays.isEmpty()) {
                "Every day"
            } else {
                habit.repeatDays.sorted().mapNotNull { daysMap[it] }.joinToString(" · ")
            }

            val subtitleFormatted = if (habit.isNegative) {
                if (habit.cleanDaysCount > 0) "${habit.cleanDaysCount}d clean · ${habit.urgesDeflected} deflected"
                else "${habit.cleanHoursCount}h clean · Fresh start"
            } else {
                "$repeatStr · $timeFormatted"
            }

            HabitTaskDetails(
                title = habit.name,
                iconKey = habit.icon,
                subtitle = subtitleFormatted,
                isDone = item.isDoneToday,
                repeatLabel = repeatStr,
                subtasks = habit.subtasks,
                notes = habit.stackedCueText ?: "",
                streakCount = if (habit.isNegative) habit.cleanDaysCount else item.currentStreak,
                isHabit = true,
                isSkipped = item.isSkippedToday,
                isNegative = habit.isNegative,
                cleanDays = habit.cleanDaysCount,
                cleanHours = habit.cleanHoursCount,
                urgesDeflected = habit.urgesDeflected
            )
        }
        is TodayScheduleItem.TimelineBlock -> {
            val task = item.item
            val timing = formatDetailTiming(task.startTime, task.endTime)

            val daysMap = mapOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
            val repeatStr = if (!task.isRecurring) {
                "Single block"
            } else if (task.repeatDays.size == 7) {
                "Every day"
            } else {
                task.repeatDays.sorted().mapNotNull { daysMap[it] }.joinToString(" · ")
            }

            HabitTaskDetails(
                title = task.title,
                iconKey = task.icon,
                subtitle = "$timing · $repeatStr",
                isDone = task.completed,
                repeatLabel = repeatStr,
                subtasks = task.subtasks,
                notes = task.notes,
                streakCount = 0,
                isHabit = false,
                isSkipped = false
            )
        }
    }

    val title = details.title
    val iconKey = details.iconKey
    val subtitle = details.subtitle
    val notes = details.notes
    val streakCount = details.streakCount

    var localIsDone by remember(details.isDone) { mutableStateOf(details.isDone) }
    var localSubtasks by remember(details.subtasks) { mutableStateOf(details.subtasks) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.background,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.border)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── 1. Clean Hero Row ──────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
                    .border(0.75.dp, colors.border.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(
                                        colors.accent.copy(alpha = 0.28f),
                                        colors.accentSoft
                                    )
                                )
                            )
                            .border(0.75.dp, colors.accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        FormaIcon(
                            iconKey = iconKey,
                            contentDescription = title,
                            tint = colors.readableAccent,
                            modifier = Modifier.size(25.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = FormaTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 19.sp,
                            lineHeight = 23.sp,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subtitle,
                            style = FormaTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Circular Spring Completion Toggle
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (localIsDone) colors.accent else colors.surfaceVariant)
                        .border(
                            1.5.dp,
                            if (localIsDone) colors.accent else colors.border,
                            CircleShape
                        )
                        .formaPressEffect(targetScale = if (isReadOnly) 1f else 0.88f) {
                            if (isReadOnly) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                android.widget.Toast.makeText(context, "Past days are locked to maintain honest momentum.", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                localIsDone = !localIsDone
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleComplete()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = if (localIsDone) "Completed" else "Complete",
                        tint = if (localIsDone) colors.onAccent else colors.textTertiary.copy(alpha = 0.45f),
                        modifier = Modifier.size(if (localIsDone) 22.dp else 19.dp)
                    )
                }
            }

            // ── 2. Unified Streak & Consistency Card (No Share / No Rest) ─
            if (item is TodayScheduleItem.HabitItem) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.surface)
                        .border(0.75.dp, colors.border.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (details.isNegative) "CLEAN STREAK" else "STREAK & RHYTHM",
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textTertiary,
                                letterSpacing = 1.1.sp,
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${streakCount}d",
                                    style = FormaTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.textPrimary,
                                    fontSize = 26.sp
                                )
                                Text(
                                    text = if (streakCount > 0) "current streak" else "ready for day 1",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        if (onArchiveToggle != null && !isReadOnly) {
                            DetailMiniActionPill(
                                icon = if (isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                label = if (isArchived) "Restore" else "Archive",
                                isActive = isArchived,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDismiss()
                                    onArchiveToggle()
                                }
                            )
                        }
                    }

                    // Embedded 28-Day Habit Mosaic Matrix
                    if (!details.isNegative && history28.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LAST 28 DAYS",
                                    color = colors.textTertiary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.0.sp
                                )
                                Text(
                                    text = "${history28.count { it }}/28 days",
                                    style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = colors.readableAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            com.forma.app.core.designsystem.component.MiniHabitGlassGrid(
                                history28 = history28,
                                accentColor = colors.accent,
                                columns = 14,
                                cellSize = 11.5.dp,
                                gap = 4.dp
                            )
                        }
                    }

                    if (details.isNegative && !isReadOnly) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentSoft)
                                    .border(1.dp, colors.accent.copy(alpha = 0.45f), CircleShape)
                                    .formaPressEffect(targetScale = 0.96f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDismiss()
                                        onRideUrge()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.readableAccent, modifier = Modifier.size(15.dp))
                                    Text("Ride Urge", fontWeight = FontWeight.Bold, color = colors.readableAccent, fontSize = 12.sp)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceVariant)
                                    .formaPressEffect(targetScale = 0.96f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onDismiss()
                                        onResetCleanStreak()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Undo, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(14.dp))
                                    Text("Record Slip", fontWeight = FontWeight.SemiBold, color = colors.textSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // ── 3. Unique Connected Orbital Subtask Stepper Track ──────────
            if (localSubtasks.isNotEmpty()) {
                val doneSubtasks = localSubtasks.count { it.completed }
                val stepProgress by animateFloatAsState(
                    targetValue = (doneSubtasks.toFloat() / localSubtasks.size.toFloat()).coerceIn(0f, 1f),
                    label = "detail_subtask_progress"
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surface)
                        .border(0.75.dp, colors.border.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STEP SEQUENCE",
                            color = colors.textTertiary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                            fontSize = 10.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.accentSoft)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "$doneSubtasks of ${localSubtasks.size}",
                                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = colors.readableAccent,
                                fontSize = 10.5.sp
                            )
                        }
                    }

                    // Slim Animated Stepper Track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(stepProgress)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(colors.accent)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        localSubtasks.forEachIndexed { idx, subtask ->
                            val isLastStep = idx == localSubtasks.lastIndex
                            val nodeBg by animateColorAsState(
                                targetValue = if (subtask.completed) colors.accent else colors.surfaceVariant,
                                label = "node_bg_${subtask.id}"
                            )
                            val rowBg by animateColorAsState(
                                targetValue = if (subtask.completed) colors.accentSoft.copy(alpha = 0.45f) else colors.surfaceVariant.copy(alpha = 0.35f),
                                label = "step_row_${subtask.id}"
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .formaPressEffect(targetScale = if (isReadOnly) 1f else 0.98f) {
                                        if (isReadOnly) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            android.widget.Toast.makeText(context, "Past days are locked to maintain honest momentum.", android.widget.Toast.LENGTH_SHORT).show()
                                        } else {
                                            localSubtasks = localSubtasks.map {
                                                if (it.id == subtask.id) it.copy(completed = !it.completed) else it
                                            }
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleSubtask(subtask.id)
                                        }
                                    }
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left Orbital Node + Connector Rail
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(28.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(nodeBg)
                                            .border(
                                                1.dp,
                                                if (subtask.completed) colors.accent else colors.border.copy(alpha = 0.7f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (subtask.completed) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = colors.onAccent,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        } else {
                                            Text(
                                                text = String.format(java.util.Locale.getDefault(), "%02d", idx + 1),
                                                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textTertiary,
                                                fontSize = 9.5.sp
                                            )
                                        }
                                    }
                                    if (!isLastStep) {
                                        Box(
                                            modifier = Modifier
                                                .width(1.5.dp)
                                                .height(10.dp)
                                                .background(
                                                    if (subtask.completed) colors.accent.copy(alpha = 0.6f)
                                                    else colors.border.copy(alpha = 0.45f)
                                                )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(rowBg)
                                        .padding(horizontal = 13.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = subtask.title,
                                        color = if (subtask.completed) colors.textTertiary else colors.textPrimary,
                                        textDecoration = if (subtask.completed) TextDecoration.LineThrough else TextDecoration.None,
                                        fontWeight = if (subtask.completed) FontWeight.Medium else FontWeight.SemiBold,
                                        fontSize = 13.5.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 4. Quiet Cue / Notes Callout ───────────────────────────────
            if (notes.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(0.75.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .clip(CircleShape)
                            .background(colors.accent)
                    )
                    Column {
                        Text("CUE & NOTES", color = colors.textTertiary, fontWeight = FontWeight.Bold, fontSize = 9.5.sp, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = notes, color = colors.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }

            // ── 5. Sticky Bottom Actions (Edit + #A8C686 Focus Pill) ────────
            if (isReadOnly) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceVariant)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            android.widget.Toast.makeText(context, "Past days are locked to maintain honest momentum.", android.widget.Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (localIsDone) "COMPLETED ON THIS DAY" else "PAST RECORD · READ ONLY",
                        fontWeight = FontWeight.Bold,
                        color = if (localIsDone) colors.readableAccent else colors.textTertiary,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.4.sp
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(0.75.dp, colors.border.copy(alpha = 0.65f), CircleShape)
                            .formaPressEffect(targetScale = 0.95f) {
                                onDismiss()
                                onEdit()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                            Text("Edit", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp)
                            .clip(CircleShape)
                            .background(colors.accent)
                            .formaPressEffect(targetScale = 0.95f) {
                                onDismiss()
                                onStartFocus()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Timer, contentDescription = "Start Focus", tint = colors.onAccent, modifier = Modifier.size(18.dp))
                            Text("Start Focus", fontWeight = FontWeight.Bold, color = colors.onAccent, fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun DetailMiniActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val colors = FormaTheme.colors
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isActive) colors.accentSoft else colors.surfaceVariant.copy(alpha = 0.7f))
            .border(
                0.75.dp,
                if (isActive) colors.accent.copy(alpha = 0.5f) else colors.border.copy(alpha = 0.45f),
                CircleShape
            )
            .formaPressEffect(targetScale = 0.93f) { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) colors.readableAccent else colors.textSecondary,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            color = if (isActive) colors.readableAccent else colors.textSecondary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp
        )
    }
}

private data class HabitTaskDetails(
    val title: String,
    val iconKey: String,
    val subtitle: String,
    val isDone: Boolean,
    val repeatLabel: String,
    val subtasks: List<Subtask>,
    val notes: String,
    val streakCount: Int,
    val isWintering: Boolean = false,
    val canPause: Boolean = false,
    val isHabit: Boolean = false,
    val isSkipped: Boolean = false,
    val isNegative: Boolean = false,
    val cleanDays: Int = 0,
    val cleanHours: Int = 0,
    val urgesDeflected: Int = 0
)

private fun formatDetailTiming(startTimeStr: String?, endTimeStr: String?): String {
    if (startTimeStr == null) return "Anytime today"

    val formatter12h = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    val startParsed = try { LocalTime.parse(startTimeStr) } catch (_: Exception) { null }
    val endParsed = try { endTimeStr?.let { LocalTime.parse(it) } } catch (_: Exception) { null }

    val formattedStart = startParsed?.format(formatter12h) ?: startTimeStr

    if (endParsed != null && startParsed != null) {
        val formattedEnd = endParsed.format(formatter12h)
        val minutes = ChronoUnit.MINUTES.between(startParsed, endParsed)
        return "$formattedStart - $formattedEnd ($minutes min)"
    }

    return formattedStart
}
