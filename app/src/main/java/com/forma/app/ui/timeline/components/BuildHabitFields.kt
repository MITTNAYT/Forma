package com.forma.app.ui.timeline.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.domain.model.EnergyLevel
import com.forma.app.domain.model.Subtask
import com.forma.app.domain.model.TimeOfDay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildHabitFields(
    accentColor: Color,
    timeOfDay: TimeOfDay,
    onTimeOfDayChange: (TimeOfDay) -> Unit,
    energyLevel: EnergyLevel,
    onEnergyLevelChange: (EnergyLevel) -> Unit,
    repeatDays: Set<Int>,
    onToggleRepeatDay: (Int) -> Unit,
    onRecurrenceTypeChange: (String) -> Unit,
    hasReminder: Boolean,
    onHasReminderChange: (Boolean) -> Unit,
    reminderHour: Int,
    reminderMinute: Int,
    onReminderTimeChange: (Int, Int) -> Unit,
    stackedCueText: String,
    onStackedCueTextChange: (String) -> Unit,
    isWintering: Boolean,
    onWinteringChange: (Boolean) -> Unit,
    subtasks: List<Subtask>,
    onAddSubtask: (String) -> Unit,
    onToggleSubtask: (String) -> Unit,
    onRemoveSubtask: (String) -> Unit
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val labelTint = remember(accentColor, colors.isDark) {
        if (!colors.isDark && accentColor.luminance() > 0.42f) Color(0xFF527038) else accentColor
    }

    var showTimePicker by remember { mutableStateOf(false) }
    var newSubtaskText by remember { mutableStateOf("") }

    // 1. Time of Day & Energy Profile Card
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "TIME OF DAY",
                style = FormaTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = labelTint,
                letterSpacing = 1.2.sp,
                fontSize = 10.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple(TimeOfDay.MORNING, "Morning", Icons.Rounded.WbSunny),
                    Triple(TimeOfDay.AFTERNOON, "Afternoon", Icons.Rounded.WbTwilight),
                    Triple(TimeOfDay.EVENING, "Evening", Icons.Rounded.NightsStay),
                    Triple(TimeOfDay.ANYTIME, "Anytime", Icons.Rounded.Spa)
                ).forEach { (tod, label, icon) ->
                    val isSelected = timeOfDay == tod
                    val todBg by animateColorAsState(
                        targetValue = if (isSelected) accentColor.copy(alpha = 0.15f) else colors.surfaceVariant,
                        label = "tod_bg"
                    )
                    val todBorder = if (isSelected) accentColor else Color.Transparent

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(todBg)
                            .border(1.dp, todBorder, RoundedCornerShape(12.dp))
                            .formaPressEffect(targetScale = 0.93f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTimeOfDayChange(tod)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) labelTint else colors.textTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = label,
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) labelTint else colors.textSecondary,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Energy Level Selector
            Text(
                text = "ENERGY PROFILE",
                style = FormaTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = labelTint,
                letterSpacing = 1.2.sp,
                fontSize = 10.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(EnergyLevel.HIGH, "High Focus", Icons.Rounded.Bolt),
                    Triple(EnergyLevel.MEDIUM, "Balanced", Icons.Rounded.SelfImprovement),
                    Triple(EnergyLevel.LOW, "Restorative", Icons.Rounded.Spa)
                ).forEach { (energy, label, icon) ->
                    val isSelected = energyLevel == energy
                    val energyBg by animateColorAsState(
                        targetValue = if (isSelected) accentColor.copy(alpha = 0.15f) else colors.surfaceVariant,
                        label = "energy_bg"
                    )
                    val energyBorder = if (isSelected) accentColor else Color.Transparent

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(energyBg)
                            .border(1.dp, energyBorder, RoundedCornerShape(12.dp))
                            .formaPressEffect(targetScale = 0.93f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onEnergyLevelChange(energy)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) labelTint else colors.textTertiary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = label,
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) labelTint else colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 2. Frequency & Repeat Days Card
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REPEAT DAYS",
                    style = FormaTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = labelTint,
                    letterSpacing = 1.2.sp,
                    fontSize = 10.5.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Every Day",
                        style = FormaTheme.typography.labelSmall,
                        color = labelTint,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onRecurrenceTypeChange("DAILY")
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Weekdays",
                        style = FormaTheme.typography.labelSmall,
                        color = colors.textTertiary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onRecurrenceTypeChange("WEEKDAYS")
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..7).forEach { dayNum ->
                    val isSelected = repeatDays.contains(dayNum)
                    val dayBg by animateColorAsState(
                        targetValue = if (isSelected) accentColor else colors.surfaceVariant,
                        label = "day_bg"
                    )
                    val dayTextColor = if (isSelected) {
                        if (accentColor.luminance() > 0.42f) Color(0xFF1A2416) else Color.White
                    } else colors.textPrimary

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(dayBg)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.Transparent else colors.border,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .formaPressEffect(targetScale = 0.90f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleRepeatDay(dayNum)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dayLetters[dayNum - 1],
                            style = FormaTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = dayTextColor,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 3. Reminder Card
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RITUAL REMINDER",
                        style = FormaTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = labelTint,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Daily chime to enter your habit flow.",
                        style = FormaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }

                Switch(
                    checked = hasReminder,
                    onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onHasReminderChange(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.surface,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = colors.textTertiary,
                        uncheckedTrackColor = colors.surfaceVariant
                    )
                )
            }

            if (hasReminder) {
                Spacer(modifier = Modifier.height(12.dp))
                val timeStr = String.format(Locale.getDefault(), "%02d:%02d", reminderHour, reminderMinute)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceVariant.copy(alpha = 0.55f))
                        .border(1.dp, accentColor.copy(alpha = 0.38f), RoundedCornerShape(16.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showTimePicker = true
                        }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = "Time",
                            tint = labelTint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = timeStr,
                            style = FormaTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "· Tap to change",
                            style = FormaTheme.typography.labelSmall,
                            color = labelTint,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 4. Redesigned Micro-Steps Flow Sequence Card
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        val onAccentInk = if (accentColor.luminance() > 0.5f) Color(0xFF1A2416) else Color.White
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MICRO-STEPS FLOW",
                    style = FormaTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = labelTint,
                    letterSpacing = 1.2.sp,
                    fontSize = 10.5.sp
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (subtasks.isEmpty()) "Optional" else "${subtasks.size} steps",
                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = labelTint,
                        fontSize = 10.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sequence frictionless starter actions along a step track.",
                style = FormaTheme.typography.bodySmall,
                color = colors.textSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (subtasks.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    subtasks.forEachIndexed { idx, subtask ->
                        val isLast = idx == subtasks.lastIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Orbital Step Node + Rail
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(26.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (subtask.completed) accentColor else accentColor.copy(alpha = 0.14f))
                                        .border(
                                            1.dp,
                                            if (subtask.completed) accentColor else accentColor.copy(alpha = 0.45f),
                                            CircleShape
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleSubtask(subtask.id)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (subtask.completed) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Completed",
                                            tint = onAccentInk,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    } else {
                                        Text(
                                            text = String.format(Locale.getDefault(), "%02d", idx + 1),
                                            style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = labelTint,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                                if (!isLast) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.5.dp)
                                            .height(12.dp)
                                            .background(accentColor.copy(alpha = 0.35f))
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surfaceVariant.copy(alpha = 0.48f))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleSubtask(subtask.id)
                                    }
                                    .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = subtask.title,
                                    style = FormaTheme.typography.bodyMedium,
                                    color = if (subtask.completed) colors.textTertiary else colors.textPrimary,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onRemoveSubtask(subtask.id)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove",
                                        tint = colors.textTertiary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Sleek Pill Step Composer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceVariant.copy(alpha = 0.55f))
                    .border(0.85.dp, colors.border.copy(alpha = 0.45f), CircleShape)
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (newSubtaskText.isEmpty()) {
                        Text(
                            text = "Add next micro-step...",
                            style = FormaTheme.typography.bodySmall,
                            color = colors.textTertiary,
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = newSubtaskText,
                        onValueChange = { newSubtaskText = it },
                        singleLine = true,
                        cursorBrush = SolidColor(accentColor),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (newSubtaskText.isNotBlank()) {
                                    onAddSubtask(newSubtaskText)
                                    newSubtaskText = ""
                                    focusManager.clearFocus()
                                }
                            }
                        ),
                        textStyle = FormaTheme.typography.bodySmall.copy(
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (newSubtaskText.isNotBlank()) accentColor else colors.border.copy(alpha = 0.45f))
                        .clickable(enabled = newSubtaskText.isNotBlank()) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAddSubtask(newSubtaskText)
                            newSubtaskText = ""
                            focusManager.clearFocus()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add step",
                        tint = if (newSubtaskText.isNotBlank()) onAccentInk else colors.textTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    // Centered Unique Architectural Time Picker Dialog
    if (showTimePicker) {
        FormaTimePickerDialog(
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            accentColor = accentColor,
            title = "Ritual Time",
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                onReminderTimeChange(h, m)
                showTimePicker = false
            }
        )
    }
}

